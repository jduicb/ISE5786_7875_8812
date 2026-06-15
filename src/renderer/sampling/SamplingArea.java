package renderer.sampling;

/**
 * Represents a two-dimensional sampling area in normalized pixel offsets.
 * <p>
 * Offsets are normalized so {@code -0.5..0.5} spans the whole pixel on each
 * axis. This keeps the area reusable for camera pixels and other beam-like
 * effects that can map normalized offsets to their own coordinate system.
 * </p>
 */
public final class SamplingArea {
    /** Sampling settings used by this area. */
    private final SamplingSettings settings;
    /** Horizontal normalized span. */
    private final double xScale;
    /** Vertical normalized span. */
    private final double yScale;

    /**
     * Creates a normalized sampling area for one pixel.
     * @param settings sampling configuration
     * @param pixelWidth physical pixel width
     * @param pixelHeight physical pixel height
     * @return sampling area in normalized pixel offsets
     * @throws IllegalArgumentException if settings are {@code null}, pixel
     *                                  dimensions are not positive, or the
     *                                  sampling pattern is unsupported
     */
    public static SamplingArea fromPixel(SamplingSettings settings, double pixelWidth, double pixelHeight) {
        if (settings == null) throw new IllegalArgumentException("Sampling settings cannot be null");
        if (pixelWidth <= 0 || pixelHeight <= 0)
            throw new IllegalArgumentException("Pixel dimensions must be positive");
        if (settings.pattern() != SamplingPattern.GRID)
            throw new IllegalArgumentException("Unsupported sampling pattern: " + settings.pattern());

        double scaledWidth = pixelWidth * settings.areaScale();
        double scaledHeight = pixelHeight * settings.areaScale();
        if (settings.shape() == SamplingShape.SQUARE) {
            double size = Math.min(scaledWidth, scaledHeight);
            scaledWidth = size;
            scaledHeight = size;
        }

        return new SamplingArea(settings, scaledWidth / pixelWidth, scaledHeight / pixelHeight);
    }

    /**
     * Constructs a sampling area.
     * @param settings sampling configuration
     * @param xScale horizontal normalized span
     * @param yScale vertical normalized span
     */
    private SamplingArea(SamplingSettings settings, double xScale, double yScale) {
        this.settings = settings;
        this.xScale = xScale;
        this.yScale = yScale;
    }

    /**
     * Returns the sampling settings backing this area.
     * @return sampling settings
     */
    public SamplingSettings settings() {
        return settings;
    }

    /**
     * Maps an adaptive lattice index to a normalized sample offset.
     * @param x sample x index
     * @param y sample y index
     * @param divisions number of lattice divisions per axis
     * @return normalized sample offset
     * @throws IllegalArgumentException if {@code divisions} is not positive
     */
    public SamplePoint sampleAt(int x, int y, int divisions) {
        if (divisions <= 0) throw new IllegalArgumentException("Divisions must be positive");
        double offsetX = ((double) x / divisions - 0.5) * xScale;
        double offsetY = (0.5 - (double) y / divisions) * yScale;
        return new SamplePoint(offsetX, offsetY);
    }
}
