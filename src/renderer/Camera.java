package renderer;

import java.util.MissingResourceException;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Util;

/**
 * Represents a pinhole camera in a 3D scene.
 * <p>
 * The camera is positioned at {@code p0} and oriented by three orthogonal unit
 * vectors: {@code vTo} (forward into the scene), {@code vUp} (up), and
 * {@code vRight} (right, derived as {@code vTo × vUp}). A rectangular view plane
 * sits at distance {@code d} in front of the camera and is divided into
 * {@code nX × nY} pixels.
 * </p>
 * <p>
 * The only rendering operation is {@link #constructRay(int, int)}, which builds
 * a ray from the camera eye through the centre of a given pixel.
 * </p>
 * <p>
 * Immutable: all fields are final. Use {@link #getBuilder()} to construct instances.
 * </p>
 */
public final class Camera {
    /** Eye position of the camera. */
    private final Point p0;
    /** Unit forward direction (into the scene). */
    private final Vector vTo;
    /** Unit up direction. */
    private final Vector vUp;
    /** Unit right direction; derived as {@code vTo × vUp} during construction. */
    private final Vector vRight;
    /** Physical width and height of the view plane. */
    private final double width, height;
    /** Distance from the eye to the view plane along {@code vTo}. */
    private final double distance;
    /** Horizontal and vertical pixel counts (image resolution). */
    private final int nX, nY;
    /** Pre-computed centre of the view plane: {@code p0 + vTo * distance}. */
    private final Point pCenter;
    /** Pre-computed pixel dimensions: {@code width/nX} and {@code height/nY}. */
    private final double pW, pH;

    /**
     * Private constructor. Use {@link #getBuilder()} instead.
     * <p>
     * Receives resolved (already-validated, default-applied) nX and nY directly
     * so that the Builder's sentinel fields are never mutated. All derived values
     * ({@code pCenter}, {@code pW}, {@code pH}) are computed here from the final
     * field values, keeping the Builder reusable after {@code build()} returns.
     * </p>
     *
     * @param builder    validated builder carrying the raw parameters
     * @param resolvedNX horizontal resolution after default applied
     * @param resolvedNY vertical resolution after default applied
     */
    private Camera(Builder builder, int resolvedNX, int resolvedNY) {
        this.p0       = builder.p0;
        this.vTo      = builder.vTo;
        this.vUp      = builder.vUp;
        this.vRight   = builder.vRight;
        this.width    = builder.width;
        this.height   = builder.height;
        this.distance = builder.distance;
        this.nX       = resolvedNX;
        this.nY       = resolvedNY;
        this.pCenter  = p0.add(vTo.scale(distance));
        this.pW       = width  / nX;
        this.pH       = height / nY;
    }

    /**
     * Returns a new camera builder.
     *
     * @return a fresh {@link Builder} instance
     */
    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray from the camera eye through the centre of pixel (column, row).
     * <p>
     * Pixel offsets from the view-plane centre are computed as:
     * <pre>
     *   xJ = (column - (nX-1)/2.0) * pixelWidth     // positive → right
     *   yI = ((nY-1)/2.0 - row)    * pixelHeight    // positive → up
     * </pre>
     * The zero-check before {@code scale()} is required because {@link Vector}
     * forbids zero-length vectors; scaling by 0 would throw.
     * </p>
     *
     * @param column zero-based pixel column (left = 0)
     * @param row    zero-based pixel row (top = 0)
     * @return ray from {@code p0} through the pixel centre; direction is not normalized
     *         (Ray normalizes it internally)
     */
    public Ray constructRay(int column, int row) {
        double xJ = (column - (nX - 1) / 2.0) * pW;
        double yI = ((nY - 1) / 2.0 - row) * pH;

        Point pPixel = pCenter;
        if (!Util.isZero(xJ)) {
            pPixel = pPixel.add(vRight.scale(xJ));
        }
        if (!Util.isZero(yI)) {
            pPixel = pPixel.add(vUp.scale(yI));
        }

        return new Ray(p0, pPixel.subtract(p0));
    }

    /**
     * Mutable builder for constructing immutable {@link Camera} instances.
     * <p>
     * Required before calling {@link #build()}: location, direction, view-plane
     * size, and view-plane distance. Resolution is optional; it defaults to 1×1
     * if not set (useful for tests that verify only build validity, not ray
     * construction).
     * </p>
     * <p>
     * All geometric validation and derivation ({@code vRight}, {@code pCenter},
     * pixel sizes) happen in {@link #build()} so that partial state is never
     * observable.
     * </p>
     */
    public static class Builder {
        /** Eye position; null until {@link #setLocation} is called. */
        private Point p0;
        /** Normalized forward, up, and right vectors; null until direction is set. */
        private Vector vTo, vUp, vRight;
        /** View-plane dimensions; -1 signals "not set". */
        private double width = -1, height = -1;
        /** View-plane distance; -1 signals "not set". */
        private double distance = -1;
        /** Resolution; {@code Integer.MIN_VALUE} signals "not set" (distinguishable from
         *  any legal value including -1, 0, or positive integers). */
        private int nX = Integer.MIN_VALUE, nY = Integer.MIN_VALUE;
        // No derived-value fields here — they are computed inside the Camera constructor
        // so that this Builder can be reused after build() returns.

        /**
         * Sets the camera location.
         *
         * @param p0 the camera location point
         * @return this builder for method chaining
         */
        public Builder setLocation(Point p0) {
            this.p0 = p0;
            return this;
        }

        /**
         * Sets the camera orientation from a forward vector and a general up hint.
         * <p>
         * {@code vUp} does <em>not</em> need to be orthogonal to {@code vTo}; it is
         * used only to define the desired "up" side of the image. The three final
         * unit vectors are derived via Gram-Schmidt:
         * <ol>
         *   <li>{@code vRight = normalize(vTo × vUp)} — perpendicular to both</li>
         *   <li>{@code vUp    = normalize(vRight × vTo)} — true up, orthogonal to vTo</li>
         * </ol>
         * Both input vectors must be non-zero and non-parallel (otherwise the cross
         * product would be zero and {@link Vector} would throw).
         * </p>
         *
         * @param vTo forward direction (need not be unit length)
         * @param vUp general up hint (need not be orthogonal to vTo)
         * @return this builder for method chaining
         */
        public Builder setDirection(Vector vTo, Vector vUp) {
            this.vTo    = vTo.normalize();
            this.vRight = this.vTo.crossProduct(vUp).normalize();
            this.vUp    = this.vRight.crossProduct(this.vTo).normalize();
            return this;
        }

        /**
         * Points the camera at {@code target}; uses world-up (0,1,0) as the up
         * direction. Requires {@link #setLocation} to have been called first so
         * that {@code vTo = target − p0} can be computed.
         *
         * @param target the point to look at
         * @return this builder for method chaining
         */
        public Builder setDirection(Point target) {
            return setDirection(target.subtract(p0), new Vector(0, 1, 0));
        }

        /**
         * Points the camera at {@code target} with an explicit up direction.
         * Requires {@link #setLocation} to have been called first.
         *
         * @param target the point to look at
         * @param vUp    desired up direction (need not be unit length)
         * @return this builder for method chaining
         */
        public Builder setDirection(Point target, Vector vUp) {
            return setDirection(target.subtract(p0), vUp);
        }

        /**
         * Sets the view-plane dimensions.
         *
         * @param width  the view-plane width
         * @param height the view-plane height
         * @return this builder for method chaining
         */
        public Builder setVpSize(double width, double height) {
            this.width = width;
            this.height = height;
            return this;
        }

        /**
         * Sets the distance from the camera to the view plane.
         *
         * @param distance the view-plane distance
         * @return this builder for method chaining
         */
        public Builder setVpDistance(double distance) {
            this.distance = distance;
            return this;
        }

        /**
         * Sets the view-plane resolution (image dimensions).
         *
         * @param nX the number of pixels horizontally
         * @param nY the number of pixels vertically
         * @return this builder for method chaining
         */
        public Builder setResolution(int nX, int nY) {
            this.nX = nX;
            this.nY = nY;
            return this;
        }

        /**
         * Rotates the camera around its own forward axis ({@code vTo}) by the given
         * angle <em>clockwise</em> as viewed on the screen (i.e., looking in the
         * {@code vTo} direction).
         * <p>
         * Uses Rodrigues' rotation formula. Because {@code vTo · vUp = 0} and
         * {@code vTo · vRight = 0}, the formula reduces to:
         * <pre>
         *   vRight = vTo × vUp   →   vTo × vUp   =  vRight
         *                             vTo × vRight = −vUp
         *
         *   vUp_new    =  vUp    · cos(θ)  +  vRight · sin(θ)
         *   vRight_new =  vRight · cos(θ)  −  vUp    · sin(θ)
         * </pre>
         * Zero-guards prevent passing a near-zero scalar to
         * {@link Vector#scale(double)}, which would produce an illegal zero vector.
         * </p>
         *
         * @param angleDegrees clockwise rotation angle in degrees
         * @return this builder for method chaining
         */
        public Builder rotate(double angleDegrees) {
            double cosA = Math.cos(Math.toRadians(angleDegrees));
            double sinA = Math.sin(Math.toRadians(angleDegrees));

            // vUp_new = vUp * cos + vRight * sin
            Vector newVUp;
            if (Util.isZero(cosA)) {
                newVUp = vRight.scale(sinA);
            } else if (Util.isZero(sinA)) {
                newVUp = vUp.scale(cosA);
            } else {
                newVUp = vUp.scale(cosA).add(vRight.scale(sinA));
            }

            // vRight_new = vRight * cos - vUp * sin
            Vector newVRight;
            if (Util.isZero(cosA)) {
                newVRight = vUp.scale(-sinA);
            } else if (Util.isZero(sinA)) {
                newVRight = vRight.scale(cosA);
            } else {
                newVRight = vRight.scale(cosA).add(vUp.scale(-sinA));
            }

            this.vUp    = newVUp.normalize();
            this.vRight = newVRight.normalize();
            return this;
        }

        /**
         * Validates all parameters and returns an immutable {@link Camera}.
         * <p>
         * Validation rules:
         * <ul>
         *   <li>{@code p0} and direction ({@code vTo/vUp/vRight}) must be set →
         *       {@link MissingResourceException}</li>
         *   <li>Width, height, and distance must be positive →
         *       {@link IllegalArgumentException}</li>
         *   <li>Resolution, if set, must be positive; if not set, defaults to 1×1
         *       so that build-only tests succeed without specifying resolution →
         *       {@link IllegalArgumentException}</li>
         * </ul>
         * Derived values computed here (never recomputed during rendering):
         * {@code pCenter = p0 + vTo*distance}, {@code pW = width/nX},
         * {@code pH = height/nY}.
         * </p>
         *
         * @return new immutable {@link Camera}
         * @throws MissingResourceException if location or direction was not set
         * @throws IllegalArgumentException if any numeric parameter is non-positive
         */
        public Camera build() {
            if (p0 == null) {
                throw new MissingResourceException("p0", "Camera", "location");
            }
            if (vTo == null || vUp == null || vRight == null) {
                throw new MissingResourceException("direction", "Camera", "vTo/vUp");
            }
            if (Util.isZero(width) || width < 0) {
                throw new IllegalArgumentException("View-plane width must be positive");
            }
            if (Util.isZero(height) || height < 0) {
                throw new IllegalArgumentException("View-plane height must be positive");
            }
            if (Util.isZero(distance) || distance < 0) {
                throw new IllegalArgumentException("View-plane distance must be positive");
            }
            // Integer.MIN_VALUE means setResolution was never called; any other non-positive is illegal
            if (nX != Integer.MIN_VALUE && nX <= 0) {
                throw new IllegalArgumentException("Horizontal resolution must be positive");
            }
            if (nY != Integer.MIN_VALUE && nY <= 0) {
                throw new IllegalArgumentException("Vertical resolution must be positive");
            }
            // Resolve defaults locally — never write back to builder fields,
            // so this builder remains reusable for subsequent build() calls.
            int resolvedNX = (nX == Integer.MIN_VALUE) ? 1 : nX;
            int resolvedNY = (nY == Integer.MIN_VALUE) ? 1 : nY;

            return new Camera(this, resolvedNX, resolvedNY);
        }
    }
}
