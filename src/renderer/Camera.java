package renderer;
import java.util.List;
import java.util.MissingResourceException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Util;
import renderer.sampling.RayBeamFactory;
import renderer.sampling.SamplePoint;
import renderer.sampling.SamplingArea;
import renderer.sampling.SamplingGrid;
import renderer.sampling.SamplingPattern;
import renderer.sampling.SamplingSettings;
import renderer.sampling.SamplingShape;
import scene.Scene;
/**
 * Represents a pinhole camera in a 3D scene.
 * <p>
 * This class uses a specific Builder pattern where the Camera fields are mutable
 * during construction, and the {@code build()} method returns a clone of the built object.
 * </p>
 */
public class Camera implements Cloneable {

    // ============ Camera Fields (Not final per instructions) ============
    /** Camera location point in 3D space */
    private Point _p0;
    /** Forward direction vector (normalized) */
    private Vector _vTo;
    /** Up direction vector (normalized, orthogonal to vTo and vRight) */
    private Vector _vUp;
    /** Right direction vector (normalized, orthogonal to vTo and vUp) */
    private Vector _vRight;
    /** View plane width */
    private double _width;
    /** View plane height */
    private double _height;
    /** Distance from camera to view plane */
    private double _distance;
    /** Number of horizontal pixels in the image */
    private int _nX = 1;
    /** Number of vertical pixels in the image */
    private int _nY = 1;
    // --- Helper Fields ---
    /** Center point of the view plane */
    private Point _pCenter;
    /** Width of a single pixel on the view plane */
    private double _pW;
    /** Height of a single pixel on the view plane */
    private double _pH;
    // --- Rendering Fields ---
    /** Image writer for pixel output */
    private ImageWriter _imageWriter;
    /** Ray tracer for computing pixel colors */
    private RayTracerBase _rayTracer;
    /** Number of worker threads to use for rendering. */
    private int threadsCount = 0;
    /** Number of logical cores to leave free when automatic threading is used. */
    private static final int SPARE_THREADS = 2;
    /** Progress printing interval; zero disables progress printing. */
    private double printInterval = 0;
    /** Pixel manager used by threaded and debug renders. */
    private PixelManager pixelManager;
    /** Counts ray color evaluations during the most recent render. */
    private AtomicLong tracedRayCount = new AtomicLong();
    /** Sampling settings for constructing ray beams through pixels. */
    private SamplingSettings samplingSettings = SamplingSettings.DEFAULT;
    /** Cached sample offsets for one pixel. */
    private List<SamplePoint> samplePoints = List.of(new SamplePoint(0, 0));
    /**
     * Private default constructor.
     * Prevents instantiation from outside the class.
     */
    private Camera() {}
    /**
     * Returns a new camera builder.
     *
     * @return a fresh {@link Builder} instance
     */
    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray from the camera eye through the centre of pixel (xIndex, yIndex).
     *
     * @param xIndex zero-based pixel column (left = 0)
     * @param yIndex zero-based pixel row (top = 0)
     * @return ray from {@code p0} through the pixel centre
     */
    public Ray constructRay(int xIndex, int yIndex) {
        Point pPixel = constructPixelPoint(xIndex, yIndex, 0, 0);
        return new Ray(_p0, pPixel.subtract(_p0));
    }

    /**
     * Constructs a beam of rays from the camera eye through sampled points in a pixel.
     *
     * @param xIndex zero-based pixel column (left = 0)
     * @param yIndex zero-based pixel row (top = 0)
     * @return rays from {@code p0} through the sampled pixel area
     */
    public List<Ray> constructRayBeam(int xIndex, int yIndex) {
        if (samplingSettings.isSingleSample()) return List.of(constructRay(xIndex, yIndex));

        Point pixelCenter = constructPixelCenter(xIndex, yIndex);
        return RayBeamFactory.constructBeam(_p0, pixelCenter, _vRight, _vUp, samplePoints);
    }

    /**
     * Calculates the center point of a pixel on the view plane.
     * @param xIndex zero-based pixel column
     * @param yIndex zero-based pixel row
     * @return pixel center point
     */
    private Point constructPixelCenter(int xIndex, int yIndex) {
        return constructPixelPoint(xIndex, yIndex, 0, 0);
    }

    /**
     * Calculates a point inside a pixel on the view plane.
     * @param xIndex zero-based pixel column
     * @param yIndex zero-based pixel row
     * @param offsetX horizontal offset in the pixel, from -0.5 to 0.5
     * @param offsetY vertical offset in the pixel, from -0.5 to 0.5
     * @return requested point inside the pixel
     */
    private Point constructPixelPoint(int xIndex, int yIndex, double offsetX, double offsetY) {
        double xJ = (xIndex - (_nX - 1) / 2.0 + offsetX) * _pW;
        double yI = ((_nY - 1) / 2.0 - yIndex + offsetY) * _pH;
        Point pPixel = _pCenter;
        if (!Util.isZero(xJ)) {
            pPixel = pPixel.add(_vRight.scale(xJ));
        }
        if (!Util.isZero(yI)) {
            pPixel = pPixel.add(_vUp.scale(yI));
        }
        return pPixel;
    }

    /**
     * Constructs a ray through a specific offset inside a pixel.
     * @param xIndex zero-based pixel column
     * @param yIndex zero-based pixel row
     * @param offsetX horizontal offset in the pixel, from -0.5 to 0.5
     * @param offsetY vertical offset in the pixel, from -0.5 to 0.5
     * @return ray from {@code p0} through the requested pixel sample
     */
    private Ray constructRay(int xIndex, int yIndex, double offsetX, double offsetY) {
        Point pPixel = constructPixelPoint(xIndex, yIndex, offsetX, offsetY);
        return new Ray(_p0, pPixel.subtract(_p0));
    }

    /**
     * Renders the entire image by casting a ray through every pixel.
     * @return this camera
     */
    public Camera renderImage() {
        tracedRayCount = new AtomicLong();
        pixelManager = new PixelManager(_nY, _nX, printInterval);
        return switch (threadsCount) {
            case 0 -> renderImageNoThreads();
            case -1 -> renderImageStream();
            default -> renderImageRawThreads();
        };
    }

    /**
     * Renders the image using the current thread only.
     * @return this camera
     */
    private Camera renderImageNoThreads() {
        for (int i = 0; i < _nY; i++)
            for (int j = 0; j < _nX; j++)
                castRay(j, i);
        return this;
    }
    /**
     * Renders the image using a parallel stream over a flat pixel range.
     * @return this camera
     */
    private Camera renderImageStream() {
        IntStream.range(0, _nY * _nX).parallel().forEach(index -> {
            int row = index / _nX;
            int col = index % _nX;
            castRay(col, row);
        });
        return this;
    }
    /**
     * Renders the image using raw worker threads coordinated by {@link PixelManager}.
     * @return this camera
     */
    private Camera renderImageRawThreads() {
        int count = threadsCount;
        Thread[] threads = new Thread[count];
        AtomicReference<RuntimeException> error = new AtomicReference<>();
        for (int i = 0; i < count; i++) {
            threads[i] = new Thread(() -> {
                try {
                    PixelManager.Pixel pixel;
                    while (error.get() == null && (pixel = pixelManager.nextPixel()) != null) {
                        castRay(pixel.col(), pixel.row());
                    }
                } catch (RuntimeException e) {
                    error.compareAndSet(null, e);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Rendering thread was interrupted", e);
            }
        }

        if (error.get() != null) throw error.get();
        return this;
    }

    /**
     * Overlays a grid on the current image at the given pixel interval.
     * @param interval pixel spacing between grid lines
     * @param color    grid line color
     * @return this camera
     */
    public Camera printGrid(int interval, Color color) {
        for (int i = 0; i < _nY; i++)
            for (int j = 0; j < _nX; j++)
                if (i % interval == 0 || j % interval == 0)
                    _imageWriter.writePixel(j, i, color);
        return this;
    }
    /**
     * Writes the rendered image to a PNG file.
     * @param fileName output file name (without extension)
     * @return this camera
     */
    public Camera writeToImage(String fileName) {
        _imageWriter.writeToImage(fileName);
        return this;
    }

    /**
     * Returns the number of ray color evaluations performed during the latest render.
     * @return traced ray count
     */
    public long getTracedRayCount() {
        return tracedRayCount.get();
    }

    /**
     * Casts a ray through pixel (xIndex, yIndex), traces it, and writes the color.
     * @param xIndex pixel column
     * @param yIndex pixel row
     */
    private void castRay(int xIndex, int yIndex) {
        try {
            Color color = samplingSettings.isAdaptiveEnabled()
                    ? castAdaptiveSuperSamplingRay(xIndex, yIndex)
                    : castRegularSamplingRay(xIndex, yIndex);
            _imageWriter.writePixel(xIndex, yIndex, color);
        } finally {
            pixelManager.pixelDone();
        }
    }

    /**
     * Casts the regular sampling ray beam through one pixel.
     * @param xIndex pixel column
     * @param yIndex pixel row
     * @return averaged color
     */
    private Color castRegularSamplingRay(int xIndex, int yIndex) {
        List<Ray> rays = constructRayBeam(xIndex, yIndex);
        tracedRayCount.addAndGet(rays.size());
        return _rayTracer.traceRays(rays);
    }

    /**
     * Casts an adaptively sampled ray beam through one pixel.
     * @param xIndex pixel column
     * @param yIndex pixel row
     * @return adaptive averaged color
     */
    private Color castAdaptiveSuperSamplingRay(int xIndex, int yIndex) {
        SamplingArea area = SamplingArea.fromPixel(samplingSettings, _pW, _pH);
        AdaptiveSuperSampler sampler = new AdaptiveSuperSampler(area,
                sample -> {
                    tracedRayCount.incrementAndGet();
                    return _rayTracer.traceRay(constructRay(xIndex, yIndex, sample.dx(), sample.dy()));
                });

        return sampler.samplePixel();
    }
    // ================== BUILDER CLASS ==================

    /**
     * Builder pattern for constructing immutable Camera instances.
     * <p>
     * The Builder holds a mutable Camera and collects direction inputs (vTo or target + vUp).
     * The {@code build()} method validates all parameters, computes derived fields, and returns
     * a cloned immutable Camera instance. The same Builder can call {@code build()} multiple times.
     * </p>
     */
    public static class Builder {

        /** The mutable camera object being built */
        private final Camera _camera = new Camera();
        // --- Builder Helper Fields ---
        /** Forward direction vector (provided via setDirection) */
        private Vector _bVTo;
        /** Target point (provided via setDirection) */
        private Point _bTarget;
        /** Up direction hint for Gram-Schmidt orthonormalization */
        private Vector _bVUp;
        /** Rotation angle in degrees to apply during build */
        private double _bAngleDegrees = 0;
        /** Initializes a new Camera builder with default values */
        public Builder() {}
        /**
         * Sets the camera location.
         * @param p0 the camera location point
         * @return this builder
         */
        public Builder setLocation(Point p0) {
            _camera._p0 = p0;
            return this;
        }
        /**
         * Sets the camera orientation.
         * @param vTo forward direction
         * @param vUp general up hint
         * @return this builder
         */
        public Builder setDirection(Vector vTo, Vector vUp) {
            this._bVTo = vTo;
            this._bVUp = vUp;
            return this;
        }
        /**
         * Points the camera at a target point.
         * @param target the point to look at
         * @param vUp desired up direction
         * @return this builder
         */
        public Builder setDirection(Point target, Vector vUp) {
            this._bTarget = target;
            this._bVUp = vUp;
            return this;
        }
        /**
         * Points the camera at a target point using the default Y-axis as UP.
         * @param target the point to look at
         * @return this builder
         */
        public Builder setDirection(Point target) {
            this._bTarget = target;
            // Use the positive Y axis as the default up direction.
            this._bVUp = new Vector(0, 1, 0);
            return this;
        }
        /**
         * Sets the view-plane dimensions.
         * @param width  the view-plane width
         * @param height the view-plane height
         * @return this builder
         */
        public Builder setVpSize(double width, double height) {
            _camera._width = width;
            _camera._height = height;
            return this;
        }
        /**
         * Sets the distance from the camera to the view plane.
         * @param distance the view-plane distance
         * @return this builder
         */
        public Builder setVpDistance(double distance) {
            _camera._distance = distance;
            return this;
        }
        /**
         * Sets the view-plane resolution.
         * @param nX the number of pixels horizontally
         * @param nY the number of pixels vertically
         * @return this builder
         */
        public Builder setResolution(int nX, int nY) {
            _camera._nX = nX;
            _camera._nY = nY;
            return this;
        }
        /**
         * Bonus: Saves the rotation angle to be applied during the build phase.
         * @param angleDegrees clockwise rotation angle in degrees
         * @return this builder
         */
        public Builder rotate(double angleDegrees) {
            this._bAngleDegrees = angleDegrees;
            return this;
        }
        /**
         * Sets the pixel sampling grid dimensions.
         * @param rows number of sample rows
         * @param columns number of sample columns
         * @return this builder
         */
        public Builder setSampling(int rows, int columns) {
            _camera.samplingSettings = _camera.samplingSettings.setGrid(rows, columns);
            return this;
        }
        /**
         * Sets the sampled fraction of each pixel area.
         * @param areaScale sampling area scale
         * @return this builder
         */
        public Builder setSamplingAreaScale(double areaScale) {
            _camera.samplingSettings = _camera.samplingSettings.setAreaScale(areaScale);
            return this;
        }
        /**
         * Sets the sampling pattern used for pixel ray beams.
         * @param pattern sampling pattern
         * @return this builder
         */
        public Builder setSamplingPattern(SamplingPattern pattern) {
            _camera.samplingSettings = _camera.samplingSettings.setPattern(pattern);
            return this;
        }
        /**
         * Sets the sampling area shape used for pixel ray beams.
         * @param shape sampling shape
         * @return this builder
         */
        public Builder setSamplingShape(SamplingShape shape) {
            _camera.samplingSettings = _camera.samplingSettings.setShape(shape);
            return this;
        }
        /**
         * Sets all sampling settings at once.
         * @param settings sampling settings
         * @return this builder
         */
        public Builder setSamplingSettings(SamplingSettings settings) {
            if (settings == null) throw new IllegalArgumentException("Sampling settings cannot be null");
            _camera.samplingSettings = settings;
            return this;
        }
        /**
         * Enables or disables adaptive super sampling.
         * @param enabled whether adaptive super sampling should be enabled
         * @return this builder
         */
        public Builder setAdaptiveEnabled(boolean enabled) {
            _camera.samplingSettings = _camera.samplingSettings.setAdaptiveEnabled(enabled);
            return this;
        }
        /**
         * Sets adaptive super sampling recursion depth.
         * @param depth recursion depth; zero disables adaptive sampling at render time
         * @return this builder
         */
        public Builder setAdaptiveDepth(int depth) {
            _camera.samplingSettings = _camera.samplingSettings.setAdaptiveDepth(depth);
            return this;
        }
        /**
         * Sets adaptive super sampling color tolerance.
         * @param tolerance max color difference for considering samples similar
         * @return this builder
         */
        public Builder setAdaptiveColorTolerance(double tolerance) {
            _camera.samplingSettings = _camera.samplingSettings.setAdaptiveColorTolerance(tolerance);
            return this;
        }
        /**
         * Enables adaptive super sampling.
         * @param depth recursion depth; 0 disables adaptive super sampling
         * @param colorThreshold max color difference for considering samples similar
         * @return this builder
         */
        public Builder setAdaptiveSuperSampling(int depth, double colorThreshold) {
            _camera.samplingSettings = _camera.samplingSettings
                    .setAdaptiveDepth(depth)
                    .setAdaptiveColorTolerance(colorThreshold)
                    .setAdaptiveEnabled(depth > 0);
            return this;
        }
        /**
         * Disables adaptive super sampling.
         * @return this builder
         */
        public Builder disableAdaptiveSuperSampling() {
            _camera.samplingSettings = _camera.samplingSettings
                    .setAdaptiveEnabled(false)
                    .setAdaptiveDepth(0);
            return this;
        }
        /**
         * Sets the multi-threading mode for image rendering.
         * @param threads 0 for no threading, -1 for parallel stream, -2 for automatic raw threads,
         *                or a positive explicit raw thread count
         * @return this builder
         */
        public Builder setMultithreading(int threads) {
            if (threads < -2)
                throw new IllegalArgumentException("Multithreading parameter must be -2 or higher");

            if (threads == -2) {
                int cores = Runtime.getRuntime().availableProcessors() - SPARE_THREADS;
                _camera.threadsCount = cores <= 2 ? 1 : cores;
            } else {
                _camera.threadsCount = threads;
            }
            return this;
        }
        /**
         * Sets progress print interval for rendering.
         * @param interval progress interval; zero disables printing
         * @return this builder
         */
        public Builder setDebugPrint(double interval) {
            if (interval < 0) throw new IllegalArgumentException("Debug print interval cannot be negative");
            _camera.printInterval = interval;
            return this;
        }
        /**
         * Validates all parameters, calculates helper fields, and returns a cloned Camera.
         * Must follow the exact sequence defined in the project instructions.
         *
         * @return a completed Camera clone
         */
        public Camera build() {
            checkResolution();
            checkLocationAndDirection();
            checkViewPlane();
            if (_camera._rayTracer == null) {
                setRayTracer(new Scene("default"), RayTracerType.SIMPLE);
            }
            try {
                return (Camera) _camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }
        // ================== VALIDATION METHODS ==================
        /**
         * Sets the ray tracer strategy on the camera.
         * @param scene the scene to trace
         * @param type  the ray tracer type to use
         * @return this builder
         */
        public Builder setRayTracer(Scene scene, RayTracerType type) {
            _camera._rayTracer = switch (type) {
                case SIMPLE -> new SimpleRayTracer(scene);
                default -> throw new IllegalArgumentException("Unknown ray tracer type: " + type);
            };
            return this;
        }
        /** Checks that resolution values are strictly positive, then creates the ImageWriter. */
        private void checkResolution() {
            if (_camera._nX <= 0 || _camera._nY <= 0) {
                throw new IllegalArgumentException("Resolution values must be strictly positive.");
            }
            _camera._imageWriter = new ImageWriter(_camera._nX, _camera._nY);
        }
        /** Validates location, processes direction vectors, normalizes, and applies rotation. */
        private void checkLocationAndDirection() {
            // Check Location
            if (_camera._p0 == null) {
                throw new MissingResourceException("Missing camera location", "Camera", "p0");
            }
            // Check Direction existence
            if (_bVTo == null && _bTarget == null) {
                throw new MissingResourceException("Missing camera direction", "Camera", "vTo or target");
            }
            // Assign Default Up if missing
            if (_bVUp == null) {
                _bVUp = new Vector(0, 1, 0);
            }

            // Calculate vTo
            if (_bVTo != null) {
                _camera._vTo = _bVTo.normalize();
            } else {
                _camera._vTo = _bTarget.subtract(_camera._p0).normalize();
            }

            // Calculate vRight (Throws specific error if parallel)
            try {
                _camera._vRight = _camera._vTo.crossProduct(_bVUp).normalize();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Camera vTo and vUp vectors cannot be parallel.", e);
            }

            // Calculate true orthogonal vUp
            _camera._vUp = _camera._vRight.crossProduct(_camera._vTo).normalize();

            // Apply Bonus Rotation if requested
            if (!Util.isZero(_bAngleDegrees)) {
                double cosA = Math.cos(Math.toRadians(_bAngleDegrees));
                double sinA = Math.sin(Math.toRadians(_bAngleDegrees));

                Vector newVUp;
                if (Util.isZero(cosA)) newVUp = _camera._vRight.scale(sinA);
                else if (Util.isZero(sinA)) newVUp = _camera._vUp.scale(cosA);
                else newVUp = _camera._vUp.scale(cosA).add(_camera._vRight.scale(sinA));

                Vector newVRight;
                if (Util.isZero(cosA)) newVRight = _camera._vUp.scale(-sinA);
                else if (Util.isZero(sinA)) newVRight = _camera._vRight.scale(cosA);
                else newVRight = _camera._vRight.scale(cosA).add(_camera._vUp.scale(-sinA));

                _camera._vUp = newVUp.normalize();
                _camera._vRight = newVRight.normalize();
            }
        }

        /** Validates view plane physical sizes and computes helper fields (center point, pixel sizes). */
        private void checkViewPlane() {
            if (Util.isZero(_camera._width) || _camera._width < 0) {
                throw new IllegalArgumentException("View plane width must be positive.");
            }
            if (Util.isZero(_camera._height) || _camera._height < 0) {
                throw new IllegalArgumentException("View plane height must be positive.");
            }
            if (Util.isZero(_camera._distance) || _camera._distance < 0) {
                throw new IllegalArgumentException("View plane distance must be positive.");
            }

            // Calculate helper fields
            _camera._pCenter = _camera._p0.add(_camera._vTo.scale(_camera._distance));
            _camera._pW = _camera._width / _camera._nX;
            _camera._pH = _camera._height / _camera._nY;
            _camera.samplePoints = SamplingGrid.generate(_camera.samplingSettings, _camera._pW, _camera._pH);
        }
    }
}
