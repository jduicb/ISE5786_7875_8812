package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Point light — an omnidirectional light at a fixed position with quadratic attenuation.
 */
public class PointLight extends Light implements LightSource {

    /** Position of the light source in the scene. */
    private final Point _position;

    /** Constant attenuation coefficient (default 1). */
    private double _kC = 1;

    /** Linear attenuation coefficient (default 0). */
    private double _kL = 0;

    /** Quadratic attenuation coefficient (default 0). */
    private double _kQ = 0;

    /**
     * Constructs a point light at the given position.
     * @param intensity base light intensity
     * @param position light source position
     */
    public PointLight(Color intensity, Point position) {
        super(intensity);
        _position = position;
    }

    /**
     * Validates that an attenuation coefficient is non-negative.
     * @param value coefficient value
     * @param name coefficient name
     */
    private static void validateNonNegative(double value, String name) {
        if (value < 0) throw new IllegalArgumentException(name + " must be non-negative");
    }

    /**
     * Sets the constant attenuation coefficient.
     * @param kC constant attenuation coefficient
     * @return this light
     */
    public PointLight setKc(double kC) {
        validateNonNegative(kC, "kC");
        this._kC = kC;
        return this;
    }

    /**
     * Sets the linear attenuation coefficient.
     * @param kL linear attenuation coefficient
     * @return this light
     */
    public PointLight setKl(double kL) {
        validateNonNegative(kL, "kL");
        this._kL = kL;
        return this;
    }

    /**
     * Sets the quadratic attenuation coefficient.
     * @param kQ quadratic attenuation coefficient
     * @return this light
     */
    public PointLight setKq(double kQ) {
        validateNonNegative(kQ, "kQ");
        this._kQ = kQ;
        return this;
    }

    @Override
    public Color getIntensity(Point p) {
        double d = _position.distance(p);
        return getIntensity().scale(1.0 / (_kC + _kL * d + _kQ * d * d));
    }

    @Override
    public Vector getL(Point p) {
        return p.subtract(_position).normalize();
    }

    @Override
    public double getDistance(Point p) {
        return _position.distance(p);
    }
}
