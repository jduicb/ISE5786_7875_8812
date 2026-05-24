package geometries.api;

import java.util.List;
import java.util.Objects;
import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Common abstract base for all intersectable geometric objects.
 * All geometric shapes that support ray intersection must extend this class.
 * <p>
 * Uses the NVI (Non-Virtual Interface) pattern: public methods delegate to
 * the protected {@link #calcIntersectionsHelper(Ray, double)} which subclasses override.
 * </p>
 */
public abstract class Intersectable {

    /**
     * Bundles a hit geometry with its intersection point.
     */
    public static final class Intersection {
        /** The geometry that was hit. */
        public final Geometry geometry;
        /** The point where the ray hit the geometry. */
        public final Point point;
        /** Cached material of the hit geometry. */
        public final Material material;

        /** Cached surface normal at the intersection point. */
        public Vector normal;
        /** Cached ray direction at the intersection point. */
        public Vector v;
        /** Cached dot product of ray direction and surface normal. */
        public double vNormal;

        /** The light source being evaluated in the current shading pass. */
        public LightSource light;
        /** Cached direction from this light to the intersection point. */
        public Vector l;
        /** Cached dot product of light direction and surface normal. */
        public double lNormal;

        /**
         * Constructs an intersection record.
         * @param geometry the hit geometry
         * @param point    the intersection point
         */
        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point = point;
            this.material = geometry == null ? new Material() : geometry.getMaterial();
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj || obj instanceof Intersection other
                    && geometry == other.geometry
                    && Objects.equals(point, other.point);
        }

        @Override
        public int hashCode() {
            return Objects.hash(System.identityHashCode(geometry), point);
        }

        @Override
        public String toString() {
            String geometryName = geometry == null ? "null" : geometry.getClass().getSimpleName();
            return "Intersection{geometry=" + geometryName + ", point=" + point + ", kA=" + material.kA + "}";
        }
    }

    /**
     * Default constructor.
     */
    protected Intersectable() {}

    /**
     * Finds all intersection points between this geometry and a given ray.
     * Backward-compatibility wrapper over {@link #calcIntersections(Ray)}.
     *
     * @param ray the ray to intersect with
     * @return list of intersection points, or {@code null} if there are none
     */
    public final List<Point> findIntersections(Ray ray) {
        var list = calcIntersections(ray);
        return list == null ? null : list.stream().map(i -> i.point).toList();
    }

    /**
     * Finds all intersections of a ray with the geometries (no distance limit).
     * @param ray the intersecting ray
     * @return a list of intersections
     */
    public final List<Intersection> calcIntersections(Ray ray) {
        return calcIntersections(ray, Double.POSITIVE_INFINITY); // [cite: 595]
    }

    /**
     * Finds all intersections of a ray with the geometries up to a maximum distance.
     * @param ray the intersecting ray
     * @param maxDistance the maximum distance to check for intersections
     * @return a list of intersections
     */
    public final List<Intersection> calcIntersections(Ray ray, double maxDistance) {
        return calcIntersectionsHelper(ray, maxDistance); // [cite: 593]
    }

    /**
     * Helper method to be implemented by specific geometries.
     * @param ray the intersecting ray
     * @param maxDistance the maximum distance to check for intersections
     * @return a list of intersections
     */
    protected abstract List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance); // [cite: 591]
}
