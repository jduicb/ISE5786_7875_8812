package geometries.impl;

import static primitives.Util.alignZero;
import java.util.List;
import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

/**
 * Represents a triangle in 3D Cartesian coordinate system.
 */
public class Triangle extends Polygon {

    /**
     * Constructor from three vertices.
     *
     * @param p1 first vertex
     * @param p2 second vertex
     * @param p3 third vertex
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }

    /**
     * Returns the intersection record of the ray with the triangle, or null if
     * the ray misses the plane, hits an edge or vertex, or lands outside the triangle.
     *
     * @param ray the ray to intersect with
     * @return a one-element list with the intersection record, or null
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        // Möller–Trumbore algorithm

        // 1. Change these from Vector to Point
        Point v0 = _vertices.get(0);
        Point v1 = _vertices.get(1);
        Point v2 = _vertices.get(2);

        // 2. Subtracting Points creates Vectors for the edges
        Vector e1 = v1.subtract(v0);
        Vector e2 = v2.subtract(v0);

        // Calculate determinant to see if ray is parallel to the triangle
        Vector p = ray.direction().crossProduct(e2);
        double det = Util.alignZero(e1.dotProduct(p));

        if (Util.isZero(det)) {
            return null; // Ray is parallel to the triangle
        }

        double invDet = 1d / det;

        // CRITICAL FIX: If ray starts exactly at v0, subtracting them creates
        // a ZERO vector (which throws an exception). Return null immediately.
        if (ray.head().equals(v0)) {
            return null;
        }

        // Subtracting the starting Point from the ray's head Point gives the t Vector
        Vector t = ray.head().subtract(v0);

        // Calculate 'u' parameter and check bounds
        double u = Util.alignZero(t.dotProduct(p) * invDet);
        if (u <= 0 || u >= 1) {
            return null; // Hits an edge or is outside
        }

        Vector q = t.crossProduct(e1);

        // Calculate 'v' parameter and check bounds
        double v = Util.alignZero(ray.direction().dotProduct(q) * invDet);
        if (v <= 0 || Util.alignZero(u + v - 1) >= 0) {
            return null; // Hits other edges or is outside
        }

        // Calculate 'tParam' (distance along the ray)
        double tParam = Util.alignZero(e2.dotProduct(q) * invDet);

        // Ensure the intersection is strictly in front of the ray camera
        if (tParam <= 0) {
            return null;
        }

        return List.of(new Intersection(this, ray.getPoint(tParam)));
    }
}
