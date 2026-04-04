package primitives;

import static primitives.Util.isZero;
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
     * Returns the point head + t·direction on the ray.
     * Works for any real t; returns the head if t is zero or on arithmetic error.
     *
     * @param t distance parameter along the ray
     * @return the point at parameter t
     */
    public Point getPoint(double t) {
        try {
            return isZero(t) ? _head : _head.add(_direction.scale(t));
        } catch (Exception e) {
            return _head;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(_head, _direction);
    }
}