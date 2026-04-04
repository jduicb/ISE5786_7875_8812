package geometries.api;

import primitives.Point;
import primitives.Vector;

/**
 * Abstract base class for all geometric shapes.
 */
public abstract class Geometry extends Intersectable {

    /**
     * Default constructor.
     */
    protected Geometry() {}

    /**
     * Returns the normal vector to the geometry at a given point.
     * @param point point on the geometry
     * @return normal vector
     */
    public abstract Vector getNormal(Point point);
}