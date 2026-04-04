package geometries.api;

import java.util.List;
import primitives.Point;
import primitives.Ray;

/**
 * Common abstract base for all intersectable geometric objects.
 * All geometric shapes that support ray intersection must extend this class.
 */
public abstract class Intersectable {

    /**
     * Default constructor.
     */
    protected Intersectable() {}

    /**
     * Finds all intersection points between this geometry and a given ray.
     *
     * @param ray the ray to intersect with
     * @return list of intersection points, or {@code null} if there are none
     */
    public abstract List<Point> findIntersections(Ray ray);
}