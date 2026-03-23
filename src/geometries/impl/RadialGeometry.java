package geometries.impl;

import geometries.api.Geometry;

/**
 * Abstract base class for all radial geometries.
 */
public abstract class RadialGeometry extends Geometry {
    /** Squared radius of the radial geometry. */
    protected final double _radiusSquared;

    /** Radius of the geometry */
    protected final double _radius;

    /**
     * Constructor with radius.
     *
     * @param radius radius of the geometry
     */
    public RadialGeometry(double radius) {
        _radius = radius;
        _radiusSquared = radius*radius;
    }
}