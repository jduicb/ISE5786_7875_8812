package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;
import java.util.List;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a sphere in 3D Cartesian coordinate system.
 */
public class Sphere extends RadialGeometry {

    /** Center point of the sphere */
    private final Point _center;

    /**
     * Constructor with center point and radius.
     *
     * @param center center point
     * @param radius sphere radius
     */
    public Sphere(Point center, double radius) {
        super(radius);
        _center = center;
    }

    @Override
    public Vector getNormal(Point point) {
        return point.subtract(_center).normalize();
    }

    /**
     * Returns the intersection records of the ray with the sphere.
     * Tangent hits are excluded. Results are sorted closer-first when two points exist.
     *
     * @param ray the ray to intersect with
     * @return list with one or two intersection records, or null if the ray misses
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        Vector u;
        try {
            u = _center.subtract(ray.head());
        } catch (IllegalArgumentException e) {
            // ray starts exactly at center — one intersection at t = radius
            return List.of(new Intersection(this, ray.getPoint(_radius)));
        }

        double tm = alignZero(u.dotProduct(ray.direction()));
        double d2 = alignZero(u.lengthSquared() - tm * tm);
        double th2 = alignZero(_radiusSquared - d2);

        if (th2 <= 0) return null; // miss or tangent (excluded)

        double th = Math.sqrt(th2);
        double t2 = alignZero(tm + th);
        if (t2 <= 0) return null; // both intersections behind ray

        double t1 = alignZero(tm - th);
        return t1 <= 0
                ? List.of(new Intersection(this, ray.getPoint(t2)))
                : List.of(new Intersection(this, ray.getPoint(t1)),
                          new Intersection(this, ray.getPoint(t2)));
    }
}
