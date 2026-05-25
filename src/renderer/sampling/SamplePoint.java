package renderer.sampling;

/**
 * Two-dimensional sample offset inside a sampling area.
 * @param dx horizontal offset from the area center
 * @param dy vertical offset from the area center
 */
public record SamplePoint(double dx, double dy) {
}
