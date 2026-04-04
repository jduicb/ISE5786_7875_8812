package geometries.impl;

import java.util.List;
import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

/**
 * Represents a tube in 3D Cartesian coordinate system.
 */
public class Tube extends RadialGeometry {

    /** Axis ray of the tube */
    protected final Ray _axis;

    /**
     * Constructor with radius and axis ray.
     *
     * @param radius tube radius
     * @param axis axis ray
     */
    public Tube(double radius, Ray axis) {
        super(radius);
        _axis = axis;
    }

    @Override
    public Vector getNormal(Point point) {
        Vector dir = _axis.direction();
        Point head = _axis.head();
        double t = point.subtract(head).dotProduct(dir);
        Point projection = Util.isZero(t) ? head : head.add(dir.scale(t));
        return point.subtract(projection).normalize();
    }

    /**
     * Finds all intersection points between this tube and a given ray.
     *
     * @param ray the ray to intersect with
     * @return list of intersection points, or {@code null} if there are none
     */
    @Override
    public List<Point> findIntersections(Ray ray) {
        return null;
    }
}