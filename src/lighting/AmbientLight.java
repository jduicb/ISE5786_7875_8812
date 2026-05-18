package lighting;

import primitives.Color;
import primitives.Double3;

/**
 * Represents ambient light — a constant, directionless illumination
 * applied uniformly to all objects in the scene.
 * <p>
 * Immutable.
 */
public class AmbientLight extends Light {

    /** Represents no ambient light. */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK, Double3.ZERO);

    /**
     * Constructs an ambient light with the given color and attenuation factor.
     * @param iA the original illumination color (IA)
     * @param kA the attenuation factor (kA)
     */
    public AmbientLight(Color iA, Double3 kA) {
        super(iA.scale(kA));
    }

    /**
     * Constructs an ambient light directly with a given intensity (Stage 5 compatibility).
     * @param intensity the pre-scaled ambient light color
     */
    public AmbientLight(Color intensity) {
        super(intensity);
    }
}