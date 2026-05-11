package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Directional light — a light infinitely far away with a fixed direction and no attenuation.
 * Models sunlight or other parallel-ray light sources.
 */
public class DirectionalLight extends Light implements LightSource {

    /** Fixed normalized direction of the light rays. */
    private final Vector _direction;

    /**
     * Constructs a directional light with the given intensity and direction.
     * @param intensity the light color/intensity
     * @param direction the direction of the light rays (will be normalized)
     */
    public DirectionalLight(Color intensity, Vector direction) {
        super(intensity);
        _direction = direction.normalize();
    }

    /**
     * Returns the intensity unchanged — directional light has no distance attenuation.
     * @param p the point being illuminated (unused)
     * @return the raw intensity
     */
    @Override
    public Color getIntensity(Point p) {
        return getIntensity();
    }

    /**
     * Returns the fixed light direction (same for every point).
     * @param p the point being illuminated (unused)
     * @return the normalized direction vector
     */
    @Override
    public Vector getL(Point p) {
        return _direction;
    }

    /**
     * Directional lights are at infinite distance.
     * @param p the point being illuminated (unused)
     * @return {@link Double#POSITIVE_INFINITY}
     */
    @Override
    public double getDistance(Point p) {
        return Double.POSITIVE_INFINITY;
    }
}
