package geometries.impl;

import geometries.api.RadialGeometry;
import primitives.Point;
import primitives.Ray;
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
        return null;
    }
}