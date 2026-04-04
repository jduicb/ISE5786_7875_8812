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
        Vector dir  = _axis.direction();
        Point  head = _axis.head();

        // Scalar projection of (point - head) onto the axis direction.
        // Special case: point is exactly the axis head (bottom cap center);
        // point.subtract(head) would produce a zero vector and throw.
        double t = point.equals(head) ? 0 : point.subtract(head).dotProduct(dir);

        // By convention, points on the rim are treated as part of the cap,
        // so the cap normal is returned rather than the lateral normal.

        // Bottom cap (t = 0): includes center, interior, and rim.
        if (Util.isZero(t))
            return dir.scale(-1);

        // Top cap (t = height): includes center, interior, and rim.
        if (Util.isZero(t - _height))
            return dir;

        // Lateral surface: project onto axis and return outward radial normal.
        Point projection = head.add(dir.scale(t));
        return point.subtract(projection).normalize();
    }
}