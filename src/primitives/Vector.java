package primitives;

import static primitives.Util.isZero;

/**
 * Immutable class representing a vector in 3D Cartesian coordinates.
 */
public class Vector extends Point {

    /** Unit vector along z-axis */
    public static final Vector AXIS_Z = new Vector(0, 0, 1);

    /**
     * Constructor from three coordinate values.
     *
     * @param x x coordinate
     * @param y y coordinate
     * @param z z coordinate
     * @throws IllegalArgumentException if this is the zero vector
     */
    public Vector(double x, double y, double z) {
        this(new Double3(x, y, z));
    }

    /**
     * Constructor from Double3.
     *
     * @param xyz coordinate triad
     * @throws IllegalArgumentException if this is the zero vector
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (xyz.equals(Double3.ZERO))
            throw new IllegalArgumentException("Zero vector is not allowed");
    }

    /**
     * Adds another vector to this vector.
     *
     * @param other the other vector
     * @return new vector which is the sum
     */
    public Vector add(Vector other) {
        return new Vector(_xyz.add(other._xyz));
    }

    /**
     * Scales this vector by a scalar.
     *
     * @param scalar scaling factor
     * @return new scaled vector
     */
    public Vector scale(double scalar) {
        return new Vector(_xyz.scale(scalar));
    }

    /**
     * Calculates the dot product of this vector with another vector.
     *
     * @param other the other vector
     * @return dot product value
     */
    public double dotProduct(Vector other) {
        return _xyz._d1() * other._xyz._d1()
                + _xyz._d2() * other._xyz._d2()
                + _xyz._d3() * other._xyz._d3();
    }

    /**
     * Calculates the cross product of this vector with another vector.
     *
     * @param other the other vector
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
     * Calculates the squared length of the vector.
     *
     * @return squared length
     */
    public double lengthSquared() {
        return dotProduct(this);
    }

    /**
     * Calculates the length of the vector.
     *
     * @return vector length
     */
    public double length() {
        return Math.sqrt(lengthSquared());
    }

    /**
     * Returns a normalized copy of this vector.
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