package geometries.api;

/**
 * Abstract base class for all radial geometries.
 */
public abstract class RadialGeometry extends Geometry {

    /** Radius of the geometry */
    protected final double _radius;

    /**
     * Constructor with radius.
     *
     * @param radius radius of the geometry
     */
    public RadialGeometry(double radius) {
        _radius = radius;
    }
}