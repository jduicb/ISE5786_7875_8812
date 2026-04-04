package geometries.impl;

import static primitives.Util.alignZero;
import java.util.List;
import primitives.Point;
import primitives.Ray;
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
     * Returns the intersection point of the ray with the triangle, or null if
     * the ray misses the plane, hits an edge or vertex, or lands outside the triangle.
     *
     * @param ray the ray to intersect with
     * @return a one-element list with the intersection point, or null
     */
    @Override
    public List<Point> findIntersections(Ray ray) {
        // check plane intersection first
        List<Point> planeHit = _plane.findIntersections(ray);
        if (planeHit == null) return null;

        Point p = planeHit.get(0);
        Point p0 = ray.head();

        // three edge normals test (cross each edge with edge→hit vector, compare sign with normal)
        Vector v1 = _vertices.get(0).subtract(p0);
        Vector v2 = _vertices.get(1).subtract(p0);
        Vector v3 = _vertices.get(2).subtract(p0);

        Vector d = ray.direction();
        double s1 = alignZero(d.dotProduct(v1.crossProduct(v2)));
        if (s1 == 0) return null; // on edge or extension

        double s2 = alignZero(d.dotProduct(v2.crossProduct(v3)));
        if (s2 == 0) return null;

        double s3 = alignZero(d.dotProduct(v3.crossProduct(v1)));
        if (s3 == 0) return null;

        // all three must have the same sign
        return (s1 > 0 && s2 > 0 && s3 > 0) || (s1 < 0 && s2 < 0 && s3 < 0)
                ? List.of(p)
                : null;
    }
}