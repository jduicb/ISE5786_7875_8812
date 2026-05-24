package geometries.impl;

import geometries.api.Intersectable;
import geometries.api.Intersectable.Intersection;

import static primitives.Util.alignZero;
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
    protected List<Intersectable.Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        Vector u;
        try {
            u = _center.subtract(ray.head());
        } catch (IllegalArgumentException e) {
            // ray starts exactly at center — one intersection at t = radius
            double t = _radius;
            if (alignZero(t - maxDistance) <= 0) {
                return List.of(new Intersectable.Intersection(this, ray.getPoint(t)));
            }
            return null;
        }

        double tm = alignZero(u.dotProduct(ray.direction()));
        double d2 = alignZero(u.lengthSquared() - tm * tm);
        double th2 = alignZero(_radiusSquared - d2);

        if (th2 <= 0) return null; // miss or tangent (excluded)

        double th = Math.sqrt(th2);
        double t2 = alignZero(tm + th);
        if (t2 <= 0) return null; // both intersections behind ray

        double t1 = alignZero(tm - th);

        List<Intersectable.Intersection> hits = new java.util.ArrayList<>(2);
        if (t1 > 0 && alignZero(t1 - maxDistance) <= 0) hits.add(new Intersectable.Intersection(this, ray.getPoint(t1)));
        if (t2 > 0 && alignZero(t2 - maxDistance) <= 0) hits.add(new Intersectable.Intersection(this, ray.getPoint(t2)));
        return hits.isEmpty() ? null : hits;
    }
}
