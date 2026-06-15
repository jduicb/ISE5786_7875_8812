package renderer.sampling;

import primitives.Util;

/**
 * Immutable configuration for two-dimensional sample generation.
 * <p>
 * The same settings object configures regular grid sampling and adaptive
 * super-sampling so camera code can switch between both modes without
 * duplicating parameter handling.
 * </p>
 */
public final class SamplingSettings {
    /** Default sampling configuration: one center sample. */
    public static final SamplingSettings DEFAULT = new SamplingSettings(1, 1);
    /** Default color tolerance for adaptive sampling. */
    private static final double DEFAULT_ADAPTIVE_COLOR_TOLERANCE = 10d;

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
    /** Whether adaptive sampling is enabled. */
    private final boolean adaptiveEnabled;
    /** Adaptive sampling recursion depth. */
    private final int adaptiveDepth;
    /** Color tolerance used to stop adaptive recursion. */
    private final double adaptiveColorTolerance;

    /**
     * Creates rectangular grid sampling settings.
     * @param rows number of sample rows
     * @param columns number of sample columns
     * @throws IllegalArgumentException if either dimension is not positive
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
     * @throws IllegalArgumentException if dimensions, area scale, pattern, or
     *                                  shape are invalid
     */
    public SamplingSettings(int rows, int columns, double areaScale, SamplingPattern pattern, SamplingShape shape) {
        this(rows, columns, areaScale, pattern, shape, false, 0, DEFAULT_ADAPTIVE_COLOR_TOLERANCE);
    }

    /**
     * Creates sampling settings.
     * @param rows number of sample rows
     * @param columns number of sample columns
     * @param areaScale scale applied to the sampled area
     * @param pattern sampling pattern
     * @param shape sampling area shape
     * @param adaptiveEnabled whether adaptive sampling is enabled
     * @param adaptiveDepth adaptive recursion depth
     * @param adaptiveColorTolerance color tolerance used to stop adaptive recursion
     */
    private SamplingSettings(
            int rows,
            int columns,
            double areaScale,
            SamplingPattern pattern,
            SamplingShape shape,
            boolean adaptiveEnabled,
            int adaptiveDepth,
            double adaptiveColorTolerance) {
        if (rows <= 0 || columns <= 0) throw new IllegalArgumentException("Sampling grid dimensions must be positive");
        if (areaScale < 0) throw new IllegalArgumentException("Sampling area scale cannot be negative");
        if (pattern == null) throw new IllegalArgumentException("Sampling pattern cannot be null");
        if (shape == null) throw new IllegalArgumentException("Sampling shape cannot be null");
        if (adaptiveDepth < 0) throw new IllegalArgumentException("Adaptive depth cannot be negative");
        if (adaptiveColorTolerance < 0)
            throw new IllegalArgumentException("Adaptive color tolerance cannot be negative");
        this.rows = rows;
        this.columns = columns;
        this.areaScale = areaScale;
        this.pattern = pattern;
        this.shape = shape;
        this.adaptiveDepth = adaptiveDepth;
        this.adaptiveColorTolerance = adaptiveColorTolerance;
        this.adaptiveEnabled = adaptiveEnabled;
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
     * Indicates whether adaptive sampling is enabled.
     * @return true when adaptive sampling should be used
     */
    public boolean isAdaptiveEnabled() {
        return adaptiveEnabled && adaptiveDepth > 0;
    }

    /**
     * Returns adaptive sampling recursion depth.
     * @return adaptive recursion depth
     */
    public int adaptiveDepth() {
        return adaptiveDepth;
    }

    /**
     * Returns adaptive color tolerance.
     * @return color tolerance used to stop adaptive recursion
     */
    public double adaptiveColorTolerance() {
        return adaptiveColorTolerance;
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
     * @throws IllegalArgumentException if either dimension is not positive
     */
    public SamplingSettings setGrid(int rows, int columns) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                adaptiveEnabled, adaptiveDepth, adaptiveColorTolerance);
    }

    /**
     * Creates a copy with a different area scale.
     * @param areaScale scale applied to the sampled area
     * @return updated sampling settings
     * @throws IllegalArgumentException if {@code areaScale} is negative
     */
    public SamplingSettings setAreaScale(double areaScale) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                adaptiveEnabled, adaptiveDepth, adaptiveColorTolerance);
    }

    /**
     * Creates a copy with a different pattern.
     * @param pattern sampling pattern
     * @return updated sampling settings
     * @throws IllegalArgumentException if {@code pattern} is {@code null}
     */
    public SamplingSettings setPattern(SamplingPattern pattern) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                adaptiveEnabled, adaptiveDepth, adaptiveColorTolerance);
    }

    /**
     * Creates a copy with a different shape.
     * @param shape sampling area shape
     * @return updated sampling settings
     * @throws IllegalArgumentException if {@code shape} is {@code null}
     */
    public SamplingSettings setShape(SamplingShape shape) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                adaptiveEnabled, adaptiveDepth, adaptiveColorTolerance);
    }

    /**
     * Creates a copy with adaptive sampling enabled or disabled.
     * @param enabled whether adaptive sampling should be enabled
     * @return updated sampling settings
     */
    public SamplingSettings setAdaptiveEnabled(boolean enabled) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                enabled, adaptiveDepth, adaptiveColorTolerance);
    }

    /**
     * Creates a copy with a different adaptive depth.
     * @param depth adaptive recursion depth; zero disables adaptive sampling
     * @return updated sampling settings
     * @throws IllegalArgumentException if {@code depth} is negative
     */
    public SamplingSettings setAdaptiveDepth(int depth) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                adaptiveEnabled, depth, adaptiveColorTolerance);
    }

    /**
     * Creates a copy with a different adaptive color tolerance.
     * @param tolerance color tolerance used to stop adaptive recursion
     * @return updated sampling settings
     * @throws IllegalArgumentException if {@code tolerance} is negative
     */
    public SamplingSettings setAdaptiveColorTolerance(double tolerance) {
        return new SamplingSettings(rows, columns, areaScale, pattern, shape,
                adaptiveEnabled, adaptiveDepth, tolerance);
    }
}
