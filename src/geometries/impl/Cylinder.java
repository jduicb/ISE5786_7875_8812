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
        if (isParallelToAxisOnLateralSurface(ray)) return null;

        List<Intersection> result = null;

        // 1. Get intersections with the infinite Tube (lateral surface)
        List<Intersection> tubeHits = super.calcIntersectionsHelper(ray, maxDistance);
        if (tubeHits != null) {
            for (Intersection hit : tubeHits) {
                Point p = hit.point;
                double projection = Util.alignZero(_axis.direction().dotProduct(p.subtract(_axis.head())));
                if (projection > 0 && projection < _height) {
                    result = addUniqueIntersection(result, p);
                }
            }
        }

        // 2. Check Bottom Cap intersection
        List<Intersection> bottomPoints = _bottomCap.calcIntersections(ray, maxDistance);
        if (bottomPoints != null) {
            Point p = bottomPoints.get(0).point;
            if (isInsideCap(p, _axis.head())) {
                result = addUniqueIntersection(result, p);
            }
        }

        // 3. Check Top Cap intersection
        List<Intersection> topPoints = _topCap.calcIntersections(ray, maxDistance);
        if (topPoints != null) {
            Point p = topPoints.get(0).point;
            if (isInsideCap(p, _axis.getPoint(_height))) {
                result = addUniqueIntersection(result, p);
            }
        }

        if (result == null) return null;

        result.sort((a, b) -> Double.compare(
                ray.head().distanceSquared(a.point),
                ray.head().distanceSquared(b.point)));
        return result;
    }

    /**
     * Checks whether a point on a cap plane is inside the finite circular cap.
     * Rim points are included because cap/lateral connection points are valid
     * intersections unless the ray is tangent.
     * @param point point on the cap plane
     * @param center center of the cap
     * @return true if the point is inside or on the cap rim
     */
    private boolean isInsideCap(Point point, Point center) {
        return Util.alignZero(point.distanceSquared(center) - _radiusSquared) <= 0;
    }

    /**
     * Checks whether a ray lies on the lateral surface and only touches it.
     * @param ray the ray to test
     * @return true if the ray should be treated as tangent to the lateral surface
     */
    private boolean isParallelToAxisOnLateralSurface(Ray ray) {
        double vAxis = ray.direction().dotProduct(_axis.direction());
        if (!Util.isZero(Math.abs(vAxis) - 1)) return false;

        if (ray.head().equals(_axis.head())) return false;

        Vector delta = ray.head().subtract(_axis.head());
        double deltaAxis = delta.dotProduct(_axis.direction());
        double distanceSquared = Util.alignZero(delta.lengthSquared() - deltaAxis * deltaAxis);
        return Util.isZero(distanceSquared - _radiusSquared);
    }

    /**
     * Adds a cylinder intersection while avoiding duplicates at cap/lateral
     * connection points.
     * @param result current accumulator, or null if no points were collected yet
     * @param point the point to add
     * @return the accumulator containing the point exactly once
     */
    private List<Intersection> addUniqueIntersection(List<Intersection> result, Point point) {
        if (result == null) result = new ArrayList<>();
        for (Intersection hit : result) {
            if (hit.point.equals(point)) return result;
        }
        result.add(new Intersection(this, point));
        return result;
    }
}
