package lighting;

import primitives.Color;

/**
 * Represents ambient light — a constant, directionless illumination
 * applied uniformly to all objects in the scene.
 * <p>
 * Immutable.
 */
public class AmbientLight {

    /** Represents no ambient light. */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /** The ambient light color/intensity. */
    private final Color _intensity;

    /**
     * Constructs an ambient light with the given color intensity.
     * @param intensity the ambient light color
     */
    public AmbientLight(Color intensity) {
        this._intensity = intensity;
    }

    /**
     * Returns the ambient light intensity.
     * @return the ambient light color
     */
    public Color getIntensity() {
        return _intensity;
    }
}
