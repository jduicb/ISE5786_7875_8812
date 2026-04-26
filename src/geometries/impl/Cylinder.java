package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

import java.util.List;
import java.util.ArrayList;
import java.util.List;
/**
 * Represents a cylinder in 3D Cartesian coordinate system.
 */
public final class Cylinder extends Tube {

    /** Height of the cylinder */
    private final double _height;

    // Pre-calculated planes for the caps to satisfy memory constraints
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
        // Bottom cap plane: centered at axis head, using axis direction as normal
        this._bottomCap = new Plane(axis.head(), axis.direction());

        // Top cap plane: centered at head + height*direction, using axis direction as normal
        this._topCap = new Plane(axis.getPoint(height), axis.direction());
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
    @Override
    public List<Point> findIntersections(Ray ray) {
        List<Point> result = null;

        // 1. Get intersections with the infinite Tube (lateral surface)
        List<Point> tubeIntersections = super.findIntersections(ray);
        if (tubeIntersections != null) {
            for (Point p : tubeIntersections) {
                // Filter: Only keep points strictly between the two caps
                double projection = Util.alignZero(_axis.direction().dotProduct(p.subtract(_axis.head())));
                if (projection > 0 && projection < _height) {
                    if (result == null) result = new java.util.ArrayList<>();
                    result.add(p);
                }
            }
        }

        // 2. Check Bottom Cap intersection
        List<Point> bottomIntersections = _bottomCap.findIntersections(ray);
        if (bottomIntersections != null) {
            Point p = bottomIntersections.getFirst();
            // Verify if the intersection point on the plane is within the circle radius
            if (Util.alignZero(p.distanceSquared(_axis.head()) - _radiusSquared) < 0) {
                if (result == null) result = new java.util.ArrayList<>();
                result.add(p);
            }
        }

        // 3. Check Top Cap intersection
        List<Point> topIntersections = _topCap.findIntersections(ray);
        if (topIntersections != null) {
            Point p = topIntersections.getFirst();
            // Verify if the intersection point on the plane is within the circle radius
            if (Util.alignZero(p.distanceSquared(_axis.getPoint(_height)) - _radiusSquared) < 0) {
                if (result == null) result = new java.util.ArrayList<>();
                result.add(p);
            }
        }

        // Return null if no intersections found
        if (result == null) return null;

        // Sort by distance from ray head
        result.sort((p1, p2) -> Double.compare(ray.head().distanceSquared(p1), ray.head().distanceSquared(p2)));
        return result;
    }
}