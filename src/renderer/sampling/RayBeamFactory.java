package renderer.sampling;

import java.util.ArrayList;
import java.util.List;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

/**
 * Builds ray beams by mapping two-dimensional samples onto a 3D sampling area.
 */
public final class RayBeamFactory {
    /** Private constructor to prevent instantiation. */
    private RayBeamFactory() {}

    /**
     * Constructs rays from an origin through sampled points on a local plane.
     * @param origin ray origin
     * @param center center point of the sampling area
     * @param right normalized local right vector
     * @param up normalized local up vector
     * @param samples sample offsets
     * @return beam of rays through the sampled points
     * @throws IllegalArgumentException if any argument is {@code null}
     */
    public static List<Ray> constructBeam(Point origin, Point center, Vector right, Vector up, List<SamplePoint> samples) {
        if (origin == null || center == null || right == null || up == null || samples == null)
            throw new IllegalArgumentException("Beam construction arguments cannot be null");

        List<Ray> rays = new ArrayList<>(samples.size());
        for (SamplePoint sample : samples) {
            Point target = center;
            if (!Util.isZero(sample.dx())) target = target.add(right.scale(sample.dx()));
            if (!Util.isZero(sample.dy())) target = target.add(up.scale(sample.dy()));
            rays.add(new Ray(origin, target.subtract(origin)));
        }
        return rays;
    }
}
