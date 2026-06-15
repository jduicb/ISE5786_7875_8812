package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

import static primitives.Util.alignZero;

/**
 * Spot light — a {@link PointLight} with a preferred direction.
 * Intensity is multiplied by {@code max(0, direction · L)}, so only points
 * within the cone in front of the light receive illumination.
 */
public class SpotLight extends PointLight {

    /**
     * Normalized direction of the spot cone axis.
     */
    private final Vector _direction;

    /**
     * Spotlight beam exponent. Higher values create a narrower beam.
     */
    private double _narrowBeam = 1;

    /**
     * Constructs a spot light at the given position pointing in the given direction.
     *
     * @param intensity the light color/intensity
     * @param position  the position of the light source
     * @param direction the cone axis direction (will be normalized)
     */
    public SpotLight(Color intensity, Point position, Vector direction) {
        super(intensity, position);
        _direction = direction.normalize();
    }

    /**
     * Sets the constant attenuation coefficient.
     *
     * @param kC the constant term
     * @return this light (fluent)
     */
    @Override
    public SpotLight setKc(double kC) {
        super.setKc(kC);
        return this;
    }

    /**
     * Sets the constant attenuation coefficient.
     *
     * @param kC the constant term
     * @return this light (fluent)
     */
    public SpotLight setKC(double kC) {
        return setKc(kC);
    }

    /**
     * Sets the linear attenuation coefficient.
     *
     * @param kL the linear term
     * @return this light (fluent)
     */
    @Override
    public SpotLight setKl(double kL) {
        super.setKl(kL);
        return this;
    }

    /**
     * Sets the linear attenuation coefficient.
     *
     * @param kL the linear term
     * @return this light (fluent)
     */

    public SpotLight setKL(double kL) {
        return setKl(kL);
    }

    /**
     * Sets the quadratic attenuation coefficient.
     *
     * @param kQ the quadratic term
     * @return this light (fluent)
     */
    public SpotLight setKq(double kQ) {
        super.setKq(kQ);
        return this;
    }

    /**
     * Sets the quadratic attenuation coefficient.
     *
     * @param kQ the quadratic term
     * @return this light (fluent)
     */
    public SpotLight setKQ(double kQ) {
        return setKq(kQ);
    }

    /**
     * Sets the spotlight beam exponent.
     *
     * @param narrowBeam the exponent used to narrow the spotlight beam
     * @return this light (fluent)
     */
    public SpotLight setNarrowBeam(double narrowBeam) {
        if (narrowBeam <= 0) throw new IllegalArgumentException("narrowBeam must be positive");
        _narrowBeam = narrowBeam;
        return this;
    }

    @Override
    public Color getIntensity(Point p) {
        Vector L = getL(p);
        double cos = alignZero(_direction.dotProduct(L));
        if (cos <= 0) return Color.BLACK;

        // ✅ Use _narrowBeam (defaults to 1 = natural spotlight falloff)
        double angularAttenuation = Math.pow(cos, _narrowBeam);

        return super.getIntensity(p).scale(angularAttenuation);
    }
}
