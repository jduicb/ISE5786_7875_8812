package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Interface for all positional/directional light sources.
 * AmbientLight does NOT implement this because it is not tied to a point or direction.
 */
public interface LightSource {

    /**
     * Returns the effective intensity of this light at the given point,
     * after attenuation and/or direction weighting.
     * @param p the point being illuminated
     * @return the light color at that point
     */
    Color getIntensity(Point p);

    /**
     * Returns the normalized direction vector from this light toward the given point.
     * @param p the point being illuminated
     * @return unit vector from the light source to {@code p}
     */
    Vector getL(Point p);

    /**
     * Returns the distance from this light source to the given point.
     * Used for shadow ray clamping in Stage 8.
     * @param p the point being illuminated
     * @return distance in scene units; {@link Double#POSITIVE_INFINITY} for directional lights
     */
    double getDistance(Point p);
}
