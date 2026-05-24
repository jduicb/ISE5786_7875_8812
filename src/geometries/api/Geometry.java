package geometries.api;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import java.util.List;

/**
 * Abstract base class for all geometric shapes.
 */
public abstract class Geometry extends Intersectable {

    /** Emission color of this geometry (default: black = no emission). */
    private Color _emission = Color.BLACK;
    /** Material coefficients of this geometry. */
    private Material _material = new Material();

    /**
     * Default constructor for geometric shapes.
     */
    protected Geometry() {}

    /**
     * Returns the emission color of this geometry.
     * @return emission color
     */
    public Color getEmission() {
        return _emission;
    }

    /**
     * Sets the emission color of this geometry.
     * @param emission the emission color
     * @return this geometry (fluent API)
     */
    public Geometry setEmission(Color emission) {
        _emission = emission;
        return this;
    }

    /**
     * Returns the material of this geometry.
     * @return geometry material
     */
    public Material getMaterial() {
        return _material;
    }

    /**
     * Sets the material of this geometry.
     * @param material material to assign
     * @return this geometry
     */
    public Geometry setMaterial(Material material) {
        if (material == null) throw new IllegalArgumentException("Material cannot be null");
        _material = material;
        return this;
    }

    /**
     * Returns the normal vector to the geometry at a given point.
     * @param point point on the geometry
     * @return normal vector
     */
    public abstract Vector getNormal(Point point);

    /**
     * Default (no-op) intersection helper for geometries that don't implement
     * explicit intersection logic. Subclasses that support intersections should
     * override this method.
     * @param ray the ray to intersect with
     * @param maxDistance maximum distance to consider
     * @return list of intersections or {@code null}
     */
    @Override
    protected List<Intersectable.Intersection> calcIntersectionsHelper(primitives.Ray ray, double maxDistance) {
        return null;
    }
}
