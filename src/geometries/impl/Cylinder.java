package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

/**
 * Represents a cylinder in 3D Cartesian coordinate system.
 */
public final class Cylinder extends Tube {

    /** Height of the cylinder */
    private final double _height;

    /**
     * Constructor with radius, axis ray and height.
     *
     * @param radius cylinder radius
     * @param axis axis ray
     * @param height cylinder height
     */
    public Cylinder(double radius, Ray axis, double height) {
        super(radius, axis);
        _height = height;
    }

    @Override
    public Vector getNormal(Point point) {
        // Scalar projection of (point - head) onto the axis direction.
        // Special case: point is exactly the axis head (bottom cap center);
        // point.subtract(head) would produce a zero vector and throw.
        double t = point.equals(_axis.head()) ? 0
                : point.subtract(_axis.head()).dotProduct(_axis.direction());

        // Convention: rim points belong to the cap, so return cap normal.

        // Bottom cap (t = 0): includes center, interior, and rim.
        if (Util.isZero(t))
            return _axis.direction().scale(-1);

        // Top cap (t = height): includes center, interior, and rim.
        if (Util.isZero(t - _height))
            return _axis.direction();

        // Lateral surface: project onto axis and return outward radial normal.
        return point.subtract(_axis.getPoint(t)).normalize();
    }
}