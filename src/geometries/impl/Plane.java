package geometries.impl;

import geometries.api.Intersectable;
import geometries.api.Intersectable.Intersection;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;
import java.util.List;
import geometries.api.Geometry;
import primitives.Point;
import primitives.Ray;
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

    /**
     * Returns the single intersection record where the ray hits the plane,
     * or null if the ray is parallel to the plane or the intersection is behind the ray origin.
     *
     * @param ray the ray to intersect with
     * @return a one-element list with the intersection record, or null
     */
    @Override
    protected List<Intersectable.Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        double nv = _normal.dotProduct(ray.direction());
        if (isZero(nv)) return null; // ray parallel to plane

        // check ray origin is not the reference point to avoid zero vector
        Vector qMinusHead;
        try {
            qMinusHead = _q.subtract(ray.head());
        } catch (IllegalArgumentException e) {
            return null; // ray starts exactly at _q → t = 0
        }

        double t = alignZero(_normal.dotProduct(qMinusHead) / nv);
        if (t <= 0) return null;
        return alignZero(t - maxDistance) <= 0 ? List.of(new Intersectable.Intersection(this, ray.getPoint(t))) : null;
    }
}
