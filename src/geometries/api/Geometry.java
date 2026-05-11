package geometries.api;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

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
}
