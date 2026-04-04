package geometries.impl;

import java.util.ArrayList;
import java.util.List;
import geometries.api.Intersectable;
import primitives.Point;
import primitives.Ray;

/**
 * Composite class representing a collection of intersectable geometries.
 * Implements the Composite design pattern over {@link Intersectable}.
 */
public class Geometries extends Intersectable {

    /** Internal list of intersectable geometries in this collection */
    private final List<Intersectable> geometries = new ArrayList<>();

    /**
     * Default constructor — creates an empty collection.
     */
    public Geometries() {}

    /**
     * Constructor that adds one or more geometries to the collection.
     * Delegates internally to {@link #add(Intersectable...)}.
     *
     * @param geometries one or more intersectable geometries to add
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
    }

    /**
     * Adds one or more intersectable geometries to this collection.
     *
     * @param geometries one or more intersectable geometries to add
     */
    public void add(Intersectable... geometries) {
        this.geometries.addAll(List.of(geometries));
    }

    /**
     * Collects all intersection points of the ray with every geometry in the collection.
     * The accumulator list is created only when the first hit is found.
     *
     * @param ray the ray to intersect with
     * @return list of all intersection points from all geometries, or null if none
     */
    @Override
    public List<Point> findIntersections(Ray ray) {
        List<Point> result = null;
        for (Intersectable geometry : geometries) {
            List<Point> hits = geometry.findIntersections(ray);
            if (hits != null) {
                if (result == null) result = new ArrayList<>(hits);
                else result.addAll(hits);
            }
        }
        return result;
    }
}
