package geometries.impl;

import java.util.List;
import primitives.Point;
import primitives.Ray;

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
     * Finds all intersection points between this triangle and a given ray.
     *
     * @param ray the ray to intersect with
     * @return list of intersection points, or {@code null} if there are none
     */
    @Override
    public List<Point> findIntersections(Ray ray) {
        return null;
    }
}