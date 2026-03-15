package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a cylinder in 3D Cartesian coordinate system.
 */
public final class Cylinder extends Tube {

    /** Height of the cylinder */
    private final double _height;

    /**
     * Constructor with radius, axis ray and height.
     *
     * @param radius cylinder radius
     * @param axis axis ray
     * @param height cylinder height
     */
    public Cylinder(double radius, Ray axis, double height) {
        super(radius, axis);
        _height = height;
    }

    @Override
    public Vector getNormal(Point point) {
        return null;
    }
}