package geometries.impl;

import geometries.api.Geometry;
import primitives.Point;
import primitives.Vector;

/**
 * Represents a plane in 3D Cartesian coordinate system.
 */
public final class Plane extends Geometry {

    /** A point on the plane */
    private final Point _q;

    /** Normal vector to the plane */
    private final Vector _normal;

    /**
     * Constructor from three points.
     *
     * @param p1 first point
     * @param p2 second point
     * @param p3 third point
     */
    public Plane(Point p1, Point p2, Point p3) {
        _q = p1;
        Vector v1 = p2.subtract(p1);
        Vector v2 = p3.subtract(p2);
        _normal = v1.crossProduct(v2).normalize();
    }

    /**
     * Constructor from point and normal vector.
     *
     * @param q point on the plane
     * @param normal normal vector
     */
    public Plane(Point q, Vector normal) {
        _q = q;
        _normal = normal.normalize();
    }

    @Override
    public Vector getNormal(Point point) {
        return _normal;
    }
}