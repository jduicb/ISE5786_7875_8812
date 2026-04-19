package primitives;

import java.util.Objects;

/**
 * Represents a point in 3D Cartesian coordinates.
 * @author adapted from Dan Zilberstein
 */
public class Point {
    /** The zero point (0,0,0) */
    public static final Point ZERO = new Point(0, 0, 0);

    /** Point coordinates */
    protected final Double3 _xyz;

    /**
     * Constructs a point from three coordinate values.
     * @param x x coordinate
     * @param y y coordinate
     * @param z z coordinate
     */
    public Point(double x, double y, double z) {
        _xyz = new Double3(x, y, z);
    }

    /**
     * Constructs a point from a triad of coordinates.
     * @param xyz coordinate triad
     */
    public Point(Double3 xyz) {
        _xyz = xyz;
    }

    /**
     * Subtracts another point from this point.
     * @param point the other point
     * @return vector from the other point to this point
     */
    public Vector subtract(Point point) {
        return new Vector(_xyz.subtract(point._xyz));
    }

    /**
     * Adds a vector to this point.
     * @param vector the vector to add
     * @return a new point translated by the vector
     */
    public Point add(Vector vector) {
        return new Point(_xyz.add(vector._xyz));
    }

    /**
     * Computes the squared distance between this point and another point.
     * @param point the other point
     * @return squared distance
     */
    public double distanceSquared(Point point) {
        Double3 diff = _xyz.subtract(point._xyz);
        return diff._d1() * diff._d1() + diff._d2() * diff._d2() + diff._d3() * diff._d3();
    }

    /**
     * Computes the distance between this point and another point.
     * @param point the other point
     * @return distance
     */
    public double distance(Point point) {
        return Math.sqrt(distanceSquared(point));
    }

    @Override
    public String toString() {
        return _xyz.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return _xyz.equals(((Point) obj)._xyz);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_xyz);
    }
}