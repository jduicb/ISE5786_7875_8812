package renderer.sampling;

import primitives.Util;

/**
 * Immutable configuration for two-dimensional sample generation.
 */
public final class SamplingSettings {
    /** Default sampling configuration: one center sample. */
    public static final SamplingSettings DEFAULT = new SamplingSettings(1, 1);

    /** Number of sample rows. */
    private final int rows;
    /** Number of sample columns. */
    private final int columns;
    /** Scale applied to the sampled area. */
    private final double areaScale;
    /** Sampling pattern. */
    private final SamplingPattern pattern;
    /** Sampling area shape. */
    private final SamplingShape shape;

    /**
     * Creates rectangular grid sampling settings.
     * @param rows number of sample rows
     * @param columns number of sample columns
     */
    public SamplingSettings(int rows, int columns) {
        this(rows, columns, 1d, SamplingPattern.GRID, SamplingShape.RECTANGLE);
    }

    /**
     * Creates sampling settings.
     * @param rows number of sample rows
     * @param columns number of sample columns
     * @param areaScale scale applied to the sampled area
     * @param pattern sampling pattern
     * @param shape sampling area shape
     */
    public SamplingSettings(int rows, int columns, double areaScale, SamplingPattern pattern, SamplingShape shape) {
        if (rows <= 0 || columns <= 0) throw new IllegalArgumentException("Sampling grid dimensions must be positive");
        if (areaScale < 0) throw new IllegalArgumentException("Sampling area scale cannot be negative");
        if (pattern == null) throw new IllegalArgumentException("Sampling pattern cannot be null");
        if (shape == null) throw new IllegalArgumentException("Sampling shape cannot be null");
        this.rows = rows;
        this.columns = columns;
        this.areaScale = areaScale;
        this.pattern = pattern;
        this.shape = shape;
    }

    /**
     * Returns the number of sample rows.
     * @return sample row count
     */
    public int rows() {
        return rows;
    }

    /**
     * Returns the number of sample columns.
     * @return sample column count
     */
    public int columns() {
        return columns;
    }

    /**
     * Returns the number of samples.
     * @return sample count
     */
    public int sampleCount() {
        return rows * columns;
    }

    /**
     * Returns the sampling area scale.
     * @return area scale
     */
    public double areaScale() {
        return areaScale;
    }

    /**
     * Returns the sampling pattern.
     * @return sampling pattern
     */
    public SamplingPattern pattern() {
        return pattern;
    }

    /**
     * Returns the sampling shape.
     * @return sampling shape
     */
    public SamplingShape shape() {
        return shape;
    }

    /**
     * Indicates whether this setting should produce a single center ray.
     * @return true when sampling is effectively disabled
     */
    public boolean isSingleSample() {
        return sampleCount() == 1 || Util.isZero(areaScale);
    }

    /**
     * Creates a copy with different grid dimensions.
     * @param rows number of sample rows
     * @param columns number of sample columns
     * @return updated sampling settings
     */
    public SamplingSettings setGrid(int rows, int columns) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape);
    }

    /**
     * Creates a copy with a different area scale.
     * @param areaScale scale applied to the sampled area
     * @return updated sampling settings
     */
    public SamplingSettings setAreaScale(double areaScale) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape);
    }

    /**
     * Creates a copy with a different pattern.
     * @param pattern sampling pattern
     * @return updated sampling settings
     */
    public SamplingSettings setPattern(SamplingPattern pattern) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape);
    }

    /**
     * Creates a copy with a different shape.
     * @param shape sampling area shape
     * @return updated sampling settings
     */
    public SamplingSettings setShape(SamplingShape shape) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape);
    }
}
