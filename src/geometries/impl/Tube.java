package geometries.impl;

import java.util.List;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Util;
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
        double t = point.subtract(_axis.head()).dotProduct(_axis.direction());
        Point projection = _axis.getPoint(t);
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
        Vector v = ray.direction();
        Vector va = _axis.direction();

        // 1. Calculate 'a' coefficient: a = 1 - (v . va)^2
        double vVa = v.dotProduct(va);
        double a = Util.alignZero(1 - vVa * vVa);

        // If 'a' is 0, the ray is exactly parallel to the tube axis.
        // An infinite cylinder does not intersect parallel rays (it either misses, or is inside).
        if (Util.isZero(a)) {
            return null;
        }

        double b = 0;
        double c = -_radiusSquared;

        // 2. Calculate 'b' and 'c' coefficients
        // We MUST check if the ray starts exactly on the axis head to avoid a zero-vector exception in subtract()
        if (!ray.head().equals(_axis.head())) {
            Vector deltaP = ray.head().subtract(_axis.head());
            double deltaPVa = deltaP.dotProduct(va);
            double deltaPV = deltaP.dotProduct(v);

            b = 2 * (deltaPV - vVa * deltaPVa);
            c = Util.alignZero(deltaP.lengthSquared() - deltaPVa * deltaPVa - _radiusSquared);
        }

        // 3. Calculate Discriminant (Delta) = b^2 - 4ac
        double discriminant = Util.alignZero(b * b - 4 * a * c);

        // If discriminant < 0, there are no real solutions (ray misses the tube)
        if (discriminant <= 0) {
            return null;
        }

        // 4. Calculate intersections
        // If discriminant == 0, the ray is exactly tangent to the tube (1 intersection)
        if (Util.isZero(discriminant)) {
            double t = Util.alignZero(-b / (2 * a));
            if (t > 0) {
                return List.of(ray.getPoint(t));
            }
            return null; // Tangent point is behind the ray's head
        }

        // If discriminant > 0, the ray cuts through the tube (2 intersections)
        double sqrtDiscriminant = Math.sqrt(discriminant);
        double t1 = Util.alignZero((-b - sqrtDiscriminant) / (2 * a));
        double t2 = Util.alignZero((-b + sqrtDiscriminant) / (2 * a));

        // Since 'a' is always positive, t1 will ALWAYS be smaller than t2.
        // This automatically handles the assignment's "sort by distance" rule!
        if (t1 > 0 && t2 > 0) {
            return List.of(ray.getPoint(t1), ray.getPoint(t2));
        } else if (t1 > 0) {
            return List.of(ray.getPoint(t1));
        } else if (t2 > 0) {
            return List.of(ray.getPoint(t2));
        }

        return null; // Both points are behind the ray
    }
}