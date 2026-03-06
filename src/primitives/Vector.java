package primitives;

import static primitives.Util.isZero;

/**
 * Immutable class representing a vector in 3D Cartesian coordinates.
 */
public class Vector extends Point {

    /**
     * Constructor with three coordinates
     *
     * @param x x coordinate
     * @param y y coordinate
     * @param z z coordinate
     */
    public Vector(double x, double y, double z) {
        this(new Double3(x, y, z));
    }
    /** Unit vector in the positive Z-axis direction. */

    public static final Vector AXIS_Z = new Vector(0, 0, 1);

    /**
     * Constructor with Double3
     *
     * @param xyz triad of coordinates
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (xyz.equals(Double3.ZERO))
            throw new IllegalArgumentException("Zero vector is not allowed");
    }

    /**
     * Vector addition
     *
     * @param other other vector
     * @return new vector which is the sum
     */
    public Vector add(Vector other) {
        return new Vector(_xyz.add(other._xyz));
    }

    /**
     * Vector subtraction
     *
     * @param other other vector
     * @return new vector which is the difference
     */
    public Vector subtract(Vector other) {
        return new Vector(_xyz.subtract(other._xyz));
    }

    /**
     * Scalar multiplication
     *
     * @param scalar scaling factor
     * @return scaled vector
     */
    public Vector scale(double scalar) {
        return new Vector(_xyz.scale(scalar));
    }

    /**
     * Dot product
     *
     * @param other other vector
     * @return dot product result
     */
    public double dotProduct(Vector other) {
        return _xyz._d1() * other._xyz._d1()
                + _xyz._d2() * other._xyz._d2()
                + _xyz._d3() * other._xyz._d3();
    }

    /**
     * Cross product
     *
     * @param other other vector
     * @return cross product vector
     */
    public Vector crossProduct(Vector other) {
        return new Vector(
                _xyz._d2() * other._xyz._d3() - _xyz._d3() * other._xyz._d2(),
                _xyz._d3() * other._xyz._d1() - _xyz._d1() * other._xyz._d3(),
                _xyz._d1() * other._xyz._d2() - _xyz._d2() * other._xyz._d1()
        );
    }

    /**
     * Length squared of the vector
     *
     * @return squared length
     */
    public double lengthSquared() {
        return dotProduct(this);
    }

    /**
     * Length of the vector
     *
     * @return vector length
     */
    public double length() {
        return Math.sqrt(lengthSquared());
    }

    /**
     * Normalized vector
     *
     * @return normalized vector
     */
    public Vector normalize() {
        double len = length();
        if (isZero(len - 1)) return this;
        return new Vector(_xyz.divide(len));
    }

    @Override
    public String toString() {
        return "->" + super.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return super.equals(obj);
    }
}