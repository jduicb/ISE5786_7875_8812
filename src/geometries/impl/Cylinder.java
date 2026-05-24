package geometries.impl;

import geometries.api.Intersectable;
import geometries.api.Intersectable.Intersection;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a cylinder in 3D Cartesian coordinate system.
 */
public final class Cylinder extends Tube {

    /** Height of the cylinder */
    private final double _height;

    /** Plane representing the bottom cap at the axis head */
    private final Plane _bottomCap;
    /** Plane representing the top cap at the axis head + height direction */
    private final Plane _topCap;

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
        this._bottomCap = new Plane(axis.head(), axis.direction());
        this._topCap = new Plane(axis.getPoint(height), axis.direction());
    }

    @Override
    public Vector getNormal(Point point) {
        double t = point.equals(_axis.head()) ? 0
                : point.subtract(_axis.head()).dotProduct(_axis.direction());

        if (Util.isZero(t))
            return _axis.direction().scale(-1);

        if (Util.isZero(t - _height))
            return _axis.direction();

        return point.subtract(_axis.getPoint(t)).normalize();
    }

    @Override
    protected List<Intersectable.Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        List<Intersectable.Intersection> result = null;

        // 1. Get intersections with the infinite Tube (lateral surface)
        List<Intersectable.Intersection> tubeHits = super.calcIntersectionsHelper(ray, maxDistance);
        if (tubeHits != null) {
            for (Intersectable.Intersection hit : tubeHits) {
                Point p = hit.point;
                double projection = Util.alignZero(_axis.direction().dotProduct(p.subtract(_axis.head())));
                if (projection > 0 && projection < _height) {
                    if (result == null) result = new ArrayList<>();
                    result.add(new Intersectable.Intersection(this, p));
                }
            }
        }

        // 2. Check Bottom Cap intersection
        List<Intersectable.Intersection> bottomPoints = _bottomCap.calcIntersections(ray, maxDistance);
        if (bottomPoints != null) {
            Point p = bottomPoints.get(0).point;
            if (Util.alignZero(p.distanceSquared(_axis.head()) - _radiusSquared) < 0) {
                if (result == null) result = new ArrayList<>();
                result.add(new Intersectable.Intersection(this, p));
            }
        }

        // 3. Check Top Cap intersection
        List<Intersectable.Intersection> topPoints = _topCap.calcIntersections(ray, maxDistance);
        if (topPoints != null) {
            Point p = topPoints.get(0).point;
            if (Util.alignZero(p.distanceSquared(_axis.getPoint(_height)) - _radiusSquared) < 0) {
                if (result == null) result = new ArrayList<>();
                result.add(new Intersectable.Intersection(this, p));
            }
        }

        if (result == null) return null;

        result.sort((a, b) -> Double.compare(
                ray.head().distanceSquared(a.point),
                ray.head().distanceSquared(b.point)));
        return result;
    }
}
