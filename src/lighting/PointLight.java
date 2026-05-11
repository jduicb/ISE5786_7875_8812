package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Point light — an omnidirectional light at a fixed position with quadratic attenuation.
 * Intensity at distance d: {@code I / (kC + kL*d + kQ*d²)}.
 */
public class PointLight extends Light implements LightSource {

    /** Position of the light source in the scene. */
    protected final Point _position;

    /** Constant attenuation coefficient (default 1 — no attenuation at distance 0). */
    protected double kC = 1;

    /** Linear attenuation coefficient (default 0). */
    protected double kL = 0;

    /** Quadratic attenuation coefficient (default 0). */
    protected double kQ = 0;

    /**
     * Constructs a point light at the given position with the given intensity.
     * @param intensity the light color/intensity
     * @param position the position of the light source
     */
    public PointLight(Color intensity, Point position) {
        super(intensity);
        _position = position;
    }

    /**
     * Sets the constant attenuation coefficient.
     * @param kC the constant term
     * @return this light (fluent)
     */
    public PointLight setKc(double kC) {
        this.kC = kC;
        return this;
    }

    /**
     * Sets the constant attenuation coefficient.
     * @param kC the constant term
     * @return this light (fluent)
     */
    public PointLight setKC(double kC) {
        return setKc(kC);
    }

    /**
     * Sets the linear attenuation coefficient.
     * @param kL the linear term
     * @return this light (fluent)
     */
    public PointLight setKl(double kL) {
        this.kL = kL;
        return this;
    }

    /**
     * Sets the linear attenuation coefficient.
     * @param kL the linear term
     * @return this light (fluent)
     */
    public PointLight setKL(double kL) {
        return setKl(kL);
    }

    /**
     * Sets the quadratic attenuation coefficient.
     * @param kQ the quadratic term
     * @return this light (fluent)
     */
    public PointLight setKq(double kQ) {
        this.kQ = kQ;
        return this;
    }

    /**
     * Sets the quadratic attenuation coefficient.
     * @param kQ the quadratic term
     * @return this light (fluent)
     */
    public PointLight setKQ(double kQ) {
        return setKq(kQ);
    }

    /**
     * Returns the intensity at point {@code p} after quadratic attenuation.
     * @param p the point being illuminated
     * @return attenuated color
     */
    @Override
    public Color getIntensity(Point p) {
        double d = _position.distance(p);
        return getIntensity().scale(1.0 / (kC + kL * d + kQ * d * d));
    }

    /**
     * Returns the normalized direction from this light to the given point.
     * @param p the point being illuminated
     * @return unit vector from the light position to {@code p}
     */
    @Override
    public Vector getL(Point p) {
        return p.subtract(_position).normalize();
    }

    /**
     * Returns the Euclidean distance from this light to the given point.
     * @param p the point being illuminated
     * @return distance in scene units
     */
    @Override
    public double getDistance(Point p) {
        return _position.distance(p);
    }
}
