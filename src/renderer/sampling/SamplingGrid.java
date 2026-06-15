package renderer.sampling;

import java.util.ArrayList;
import java.util.List;

/**
 * Blackboard-like utility for generating two-dimensional sample offsets
 * inside a configurable sampling area.
 * <p>
 * The generated offsets are reusable by beam-based effects such as
 * anti-aliasing, depth of field, soft shadows, glossy reflection and
 * diffuse transparency.
 * </p>
 */
public final class SamplingGrid {
    /** Private constructor to prevent instantiation. */
    private SamplingGrid() {}

    /**
     * Generates sample offsets for the requested sampling area.
     * @param settings sampling settings
     * @param width full width of the sampling area
     * @param height full height of the sampling area
     * @return sample offsets centered around (0,0)
     * @throws IllegalArgumentException if settings are {@code null} or use an
     *                                  unsupported sampling pattern
     */
    public static List<SamplePoint> generate(SamplingSettings settings, double width, double height) {
        if (settings == null) throw new IllegalArgumentException("Sampling settings cannot be null");
        if (settings.isSingleSample()) return List.of(new SamplePoint(0, 0));
        if (settings.pattern() != SamplingPattern.GRID)
            throw new IllegalArgumentException("Unsupported sampling pattern: " + settings.pattern());

        double scaledWidth = width * settings.areaScale();
        double scaledHeight = height * settings.areaScale();
        if (settings.shape() == SamplingShape.SQUARE) {
            double size = Math.min(scaledWidth, scaledHeight);
            scaledWidth = size;
            scaledHeight = size;
        }

        List<SamplePoint> samples = new ArrayList<>(settings.sampleCount());
        double cellWidth = scaledWidth / settings.columns();
        double cellHeight = scaledHeight / settings.rows();
        double left = -scaledWidth / 2d;
        double top = scaledHeight / 2d;

        for (int row = 0; row < settings.rows(); row++) {
            double dy = top - (row + 0.5d) * cellHeight;
            for (int col = 0; col < settings.columns(); col++) {
                double dx = left + (col + 0.5d) * cellWidth;
                samples.add(new SamplePoint(dx, dy));
            }
        }

        return samples;
    }
}
