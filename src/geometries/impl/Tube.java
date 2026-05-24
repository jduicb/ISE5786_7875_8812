package geometries.impl;

import java.util.List;
import java.util.ArrayList;
import geometries.api.Intersectable;
import geometries.api.Intersectable.Intersection;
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
     * Finds all intersection records between this tube and a given ray.
     *
     * @param ray the ray to intersect with
     * @return list of intersection records, or {@code null} if there are none
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        Vector v = ray.direction();
        Vector va = _axis.direction();

        // 1. Calculate 'a' coefficient: a = 1 - (v . va)^2
        double vVa = v.dotProduct(va);
        double a = Util.alignZero(1 - vVa * vVa);

        // If 'a' is 0, the ray is exactly parallel to the tube axis.
        if (Util.isZero(a)) {
            return null;
        }

        double b = 0;
        double c = -_radiusSquared;

        // 2. Calculate 'b' and 'c' coefficients
        if (!ray.head().equals(_axis.head())) {
            Vector deltaP = ray.head().subtract(_axis.head());
            double deltaPVa = deltaP.dotProduct(va);
            double deltaPV = deltaP.dotProduct(v);

            b = 2 * (deltaPV - vVa * deltaPVa);
            c = Util.alignZero(deltaP.lengthSquared() - deltaPVa * deltaPVa - _radiusSquared);
        }

        // 3. Calculate Discriminant (Delta) = b^2 - 4ac
        double discriminant = Util.alignZero(b * b - 4 * a * c);

        if (discriminant < 0 || Util.isZero(discriminant)) {
            return null;
        }

        double sqrtDiscriminant = Math.sqrt(discriminant);
        double t1 = Util.alignZero((-b - sqrtDiscriminant) / (2 * a));
        double t2 = Util.alignZero((-b + sqrtDiscriminant) / (2 * a));

        List<Intersection> hits = new ArrayList<>(2);
        if (t1 > 0 && Util.alignZero(t1 - maxDistance) <= 0) hits.add(new Intersection(this, ray.getPoint(t1)));
        if (t2 > 0 && Util.alignZero(t2 - maxDistance) <= 0) hits.add(new Intersection(this, ray.getPoint(t2)));
        return hits.isEmpty() ? null : hits;
    }
}
