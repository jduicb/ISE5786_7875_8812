package primitives;

import static primitives.Util.isZero;
import java.util.List;
import java.util.Objects;
import geometries.api.Intersectable;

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
     * The direction vector is normalized before being stored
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
     * getter for the direction vector of the ray.
     *
     * @return Returns the normalized direction vector of the ray
     * */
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
     * this method returns the point on the ray at distance t from the head in the direction of the ray.
     *  the purpose of this method is to calculate the point on the ray that is at a certain distance from the head,
     *  which is useful for finding intersections with geometries and for other calculations in ray tracing.
     *
     * @param t represents the distance from the head along the ray direction. It can be positive (in the direction of the ray) or negative (opposite to the ray direction).
     * @return returns the point on the ray at distance t from the head. If t is zero, it returns the head of the ray.
     * If t is positive, it returns a point in the direction of the ray.
     * If t is negative, it returns a point in the opposite direction of the ray.
     */
    public Point getPoint(double t) {
        try {
            return isZero(t) ? _head : _head.add(_direction.scale(t));
        } catch (Exception e) {
            // this catch block is a safety net for any unexpected exceptions that might occur during the point calculation.
            // for intance if t is a very large value that causes an overflow in the scaling operation,
            // or if the head point is at an extreme coordinate that leads to numerical instability.
            return _head;
        }
    }

    /**
     * Finds the point in the list closest to the ray head.
     *
     * @param points list of candidate points; {@code null} is permitted
     * @return the point from the list nearest to the ray head, or {@code null} if the list is {@code null}
     */
    public Point findClosestPoint(List<Point> points) {
        if (points == null || points.isEmpty()) return null;

        var intersections = points.stream()
                .map(point -> new Intersectable.Intersection(null, point))
                .toList();

        return findClosestIntersection(intersections).point;
    }

    /**
     * Finds the intersection in the list whose point is closest to the ray head.
     *
     * @param intersections list of candidate intersections; {@code null} is permitted
     * @return the intersection nearest to the ray head, or {@code null} if the list is {@code null}
     */
    public Intersectable.Intersection findClosestIntersection(
            List<Intersectable.Intersection> intersections) {
        if (intersections == null || intersections.isEmpty()) return null;

        Intersectable.Intersection closest = null;
        double minDistSq = Double.POSITIVE_INFINITY;

        for (var hit : intersections) {
            double distSq = _head.distanceSquared(hit.point);
            if (distSq < minDistSq) {
                minDistSq = distSq;
                closest = hit;
            }
        }
        return closest;
    }

    @Override
    public int hashCode() {
        return Objects.hash(_head, _direction);
    }
}
