package renderer;

import java.util.MissingResourceException;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Util;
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
        // Calculate offset from the center
        double xJ = (xIndex - (_nX - 1) / 2.0) * _pW;
        double yI = ((_nY - 1) / 2.0 - yIndex) * _pH;

        Point pPixel = _pCenter;
        if (!Util.isZero(xJ)) {
            pPixel = pPixel.add(_vRight.scale(xJ));
        }
        if (!Util.isZero(yI)) {
            pPixel = pPixel.add(_vUp.scale(yI));
        }

        return new Ray(_p0, pPixel.subtract(_p0));
    }

    /**
     * Renders the entire image by casting a ray through every pixel.
     * @return this camera
     */
    public Camera renderImage() {
        for (int i = 0; i < _nY; i++)
            for (int j = 0; j < _nX; j++)
                castRay(j, i);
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
     * Casts a ray through pixel (xIndex, yIndex), traces it, and writes the color.
     * @param xIndex pixel column
     * @param yIndex pixel row
     */
    private void castRay(int xIndex, int yIndex) {
        Ray ray = constructRay(xIndex, yIndex);
        Color color = _rayTracer.traceRay(ray);
        _imageWriter.writePixel(xIndex, yIndex, color);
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
            // The instructions say: אם אין – יש לאתחל ל-Vector.AXIS_Y
            // Assuming you have Vector.AXIS_Y, otherwise fallback to standard (0,1,0)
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
        }
    }
}