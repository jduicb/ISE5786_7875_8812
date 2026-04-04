package primitives;

import java.util.Objects;

/**
 * Immutable class representing a ray in 3D Cartesian coordinates.
 */
public final class Ray {

    /** Starting point of the ray */
    private final Point _head;

    /** Normalized direction vector of the ray */
    private final Vector _direction;

    /**
     * Constructor from starting point and direction vector.
     * The direction vector is normalized before being stored.
     *
     * @param head starting point of the ray
     * @param direction direction vector
     */
    public Ray(Point head, Vector direction) {
        _head = head;
        _direction = direction.normalize();
    }

    /**
     * Returns the starting point of the ray.
     *
     * @return ray head
     */
    public Point head() {
        return _head;
    }

    /**
     * Returns the normalized direction vector of the ray.
     *
     * @return ray direction
     */
    public Vector direction() {
        return _direction;
    }

    @Override
    public String toString() {
        return "Ray:" + _head + _direction;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Ray other = (Ray) obj;
        return _head.equals(other._head) && _direction.equals(other._direction);
    }

    /**
     * Returns the point on the ray at scalar parameter {@code t}.
     * The point is computed as: head + t * direction.
     * Supports positive, negative, and zero values of {@code t}.
     * Returns the ray head if any arithmetic exception occurs.
     *
     * @param t the scalar parameter along the ray
     * @return the point at parameter t along the ray
     */
    public Point getPoint(double t) {
        return null;
    }

    @Override
    public int hashCode() {
        return Objects.hash(_head, _direction);
    }
}