package lighting;

import primitives.Color;

/**
 * Abstract base class for all non-ambient light sources.
 * Holds the raw intensity color and exposes it to subclasses.
 */
abstract class Light {

    /** Raw intensity of the light before any attenuation or direction weighting. */
    private final Color _intensity;

    /**
     * Constructs a light with the given intensity.
     * @param intensity the light color/intensity
     */
    protected Light(Color intensity) {
        _intensity = intensity;
    }

    /**
     * Returns the raw intensity of this light.
     * @return the light color
     */
    public Color getIntensity() {
        return _intensity;
    }
}
