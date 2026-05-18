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

    public PointLight(Color intensity, Point position) {
        super(intensity);
        _position = position;
    }

    public PointLight setKc(double kC) {
        this._kC = kC;
        return this;
    }

    public PointLight setKl(double kL) {
        this._kL = kL;
        return this;
    }

    public PointLight setKq(double kQ) {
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