package renderer.sampling;

/**
 * Shape of the two-dimensional sampling area.
 */
public enum SamplingShape {
    /** Rectangular sampling area, matching rectangular pixels. */
    RECTANGLE,
    /** Square sampling area, using the smaller of width and height. */
    SQUARE
}
