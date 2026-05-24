package geometries.impl;

import static primitives.Util.isZero;

import java.util.List;

import geometries.api.Geometry;
import geometries.api.Intersectable;
import geometries.api.Intersectable.Intersection;
import primitives.*;
import primitives.Ray;

/**
 * Represents a convex polygon in a 3D Cartesian coordinate system.
 * <p>
 * The polygon is defined by an ordered sequence of vertices.
 * All vertices must lie in the same plane and be arranged along the
 * polygon edge path.
 * </p>
 * <p>
 * The polygon must be convex.
 * </p>
 * @author Dan Zilberstein
 */
public class Polygon extends Geometry {
    /** Ordered list of polygon vertices */
    protected final List<Point> _vertices;
    /** Plane containing the polygon */
    protected final Plane  _plane;
    /** Number of vertices */
    private final int  _size;

    /**
     * Constructs a convex polygon from ordered vertices.
     * <p>
     * The vertices must:
     * </p>
     * <ul>
     * <li>Contain at least three points</li>
     * <li>Be ordered along the polygon edge path</li>
     * <li>Lie in the same plane</li>
     * <li>Form a convex polygon</li>
     * </ul>
     * @param  vertices                 polygon vertices in edge order
     * @throws IllegalArgumentException if the vertices do not form a valid convex
     *                                  polygon
     */
    public Polygon(Point... vertices) {
        if (vertices.length < 3)
            throw new IllegalArgumentException("A polygon can't have less than 3 vertices");
        _vertices = List.of(vertices);
        _size     = vertices.length;

        // Create the supporting plane using the first three vertices.
        // The plane stores the constant normal of the polygon.
        _plane    = new Plane(vertices[0], vertices[1], vertices[2]);
        if (_size == 3) return; // no need for more tests for a Triangle

        Vector  n        = _plane.getNormal(vertices[0]);
        // Subtracting identical vertices would create a zero vector (illegal)
        Vector  edge1    = vertices[_size - 1].subtract(vertices[_size - 2]);
        Vector  edge2    = vertices[0].subtract(vertices[_size - 1]);

        // Cross product of consecutive edges determines orientation.
        // All edge pairs must produce the same sign relative to the normal,
        // otherwise the polygon is concave or vertices are unordered.
        double orientation = Util.alignZero(edge1.crossProduct(edge2).dotProduct(n));
        if (Util.isZero(orientation))
            throw new IllegalArgumentException("All vertices must be ordered and the polygon must be convex");

        boolean positive = orientation > 0;
        for (var i = 1; i < _size; ++i) {
            // Test that the point is in the same plane as calculated originally
            if (!isZero(vertices[i].subtract(vertices[0]).dotProduct(n)))
                throw new IllegalArgumentException("All vertices of a polygon must lay in the same plane");
            // Same sign against the normal for every edge pair => ordered, convex polygon.
            edge1 = edge2;
            edge2 = vertices[i].subtract(vertices[i - 1]);
            orientation = Util.alignZero(edge1.crossProduct(edge2).dotProduct(n));
            if (Util.isZero(orientation) || positive != (orientation > 0))
                throw new IllegalArgumentException("All vertices must be ordered and the polygon must be convex");
        }
    }

    @Override
    public Vector getNormal(Point point) { return _plane.getNormal(point); }

    /**
     * Finds all intersection records between this polygon and a given ray.
     *
     * @param ray the ray to intersect with
     * @return list of intersection records, or {@code null} if there are none
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        // 1. Check if the ray intersects the plane the polygon sits on within maxDistance.
        List<Intersection> planeIntersections = _plane.calcIntersections(ray, maxDistance);
        if (planeIntersections == null) {
            return null; // Ray misses the plane entirely or beyond maxDistance
        }

        // Use the first plane intersection point
        Point p = planeIntersections.get(0).point;

        // 2. The ray hit the plane. Now check if the point is inside the polygon.
        Point p0 = ray.head();
        Vector v = ray.direction();
        int size = _vertices.size();

        // Calculate the first edge's vectors
        Vector v1 = _vertices.get(size - 1).subtract(p0);
        Vector v2 = _vertices.get(0).subtract(p0);
        double sign;

        try {
            Vector n = v1.crossProduct(v2);
            sign = Util.alignZero(v.dotProduct(n));
        } catch (IllegalArgumentException e) {
            // Vectors are parallel (cross product is zero vector) -> hit an edge/vertex
            return null;
        }

        if (Util.isZero(sign)) {
            return null; // Hit an edge/vertex exactly
        }

        boolean isPositive = sign > 0;

        // 3. Loop through all the remaining edges
        for (int i = 0; i < size - 1; i++) {
            v1 = v2;
            v2 = _vertices.get(i + 1).subtract(p0);

            try {
                Vector n = v1.crossProduct(v2);
                sign = Util.alignZero(v.dotProduct(n));
            } catch (IllegalArgumentException e) {
                return null;
            }

            if (Util.isZero(sign)) {
                return null;
            }

            // If the sign changes, the point is outside the polygon!
            if ((sign > 0) != isPositive) {
                return null;
            }
        }

        // 4. Point is strictly inside — return this polygon as the hit geometry
        return List.of(new Intersection(this, p));
    }
}
