package renderer;

import java.util.HashMap;
import java.util.Map;

import primitives.Color;
import renderer.sampling.SamplePoint;
import renderer.sampling.SamplingArea;
import renderer.sampling.SamplingSettings;

/**
 * Performs adaptive super sampling for a single pixel.
 */
class AdaptiveSuperSampler {
    /** Recursion depth. */
    private final int depth;
    /** Number of lattice divisions per axis. */
    private final int divisions;
    /** Maximum color distance that still counts as similar. */
    private final double colorThreshold;
    /** Sampling area mapped by this sampler. */
    private final SamplingArea area;
    /** Evaluates a sample point color. */
    private final SampleEvaluator evaluator;
    /** Per-pixel cache for lattice sample colors. */
    private final Map<SampleKey, Color> cache = new HashMap<>();

    /**
     * Constructs an adaptive sampler.
     * @param area sampling area to evaluate
     * @param evaluator sample color evaluator
     * @throws IllegalArgumentException if the area, evaluator, recursion depth,
     *                                  or color threshold is invalid
     */
    AdaptiveSuperSampler(SamplingArea area, SampleEvaluator evaluator) {
        if (area == null) throw new IllegalArgumentException("Sampling area cannot be null");
        if (evaluator == null) throw new IllegalArgumentException("Sample evaluator cannot be null");

        SamplingSettings samplingSettings = area.settings();
        int depth = samplingSettings.adaptiveDepth();
        double colorThreshold = samplingSettings.adaptiveColorTolerance();
        if (depth <= 0) throw new IllegalArgumentException("Depth must be positive");
        if (colorThreshold < 0) throw new IllegalArgumentException("Color threshold must be non-negative");

        this.depth = depth;
        this.divisions = 1 << (depth - 1);
        this.colorThreshold = colorThreshold;
        this.area = area;
        this.evaluator = evaluator;
    }

    /**
     * Calculates the adaptive color of the full pixel.
     * @return averaged adaptive pixel color
     */
    Color samplePixel() {
        return sampleRegion(0, 0, divisions, divisions, depth);
    }

    /**
     * Recursively samples a rectangular lattice region.
     * @param x0 left lattice index of the region
     * @param y0 top lattice index of the region
     * @param x1 right lattice index of the region
     * @param y1 bottom lattice index of the region
     * @param remainingDepth remaining adaptive recursion depth
     * @return averaged color for the sampled region
     */
    private Color sampleRegion(int x0, int y0, int x1, int y1, int remainingDepth) {
        Color c00 = sample(x0, y0);
        Color c10 = sample(x1, y0);
        Color c01 = sample(x0, y1);
        Color c11 = sample(x1, y1);

        if (remainingDepth <= 1 || (x1 - x0 <= 1 && y1 - y0 <= 1)) {
            return average(c00, c10, c01, c11);
        }

        int midX = (x0 + x1) / 2;
        int midY = (y0 + y1) / 2;
        Color center = sample(midX, midY);

        if (areSimilar(c00, c10, c01, c11, center)) {
            return average(c00, c10, c01, c11, center);
        }

        Color q1 = sampleRegion(x0, y0, midX, midY, remainingDepth - 1);
        Color q2 = sampleRegion(midX, y0, x1, midY, remainingDepth - 1);
        Color q3 = sampleRegion(x0, midY, midX, y1, remainingDepth - 1);
        Color q4 = sampleRegion(midX, midY, x1, y1, remainingDepth - 1);

        return average(q1, q2, q3, q4);
    }

    /**
     * Samples a lattice point, reusing previous work from neighboring regions.
     * @param x sample x index
     * @param y sample y index
     * @return evaluated color at the lattice point
     */
    private Color sample(int x, int y) {
        SampleKey key = new SampleKey(x, y);
        Color cached = cache.get(key);
        if (cached != null) return cached;

        SamplePoint sample = area.sampleAt(x, y, divisions);
        Color color = evaluator.evaluate(sample);
        cache.put(key, color);
        return color;
    }

    /**
     * Checks whether every sampled color pair is within the configured threshold.
     * @param colors colors to compare
     * @return true if all color pairs are within the similarity threshold
     */
    private boolean areSimilar(Color... colors) {
        for (int i = 0; i < colors.length; i++) {
            for (int j = i + 1; j < colors.length; j++) {
                if (colors[i].difference(colors[j]) > colorThreshold) return false;
            }
        }
        return true;
    }

    /**
     * Averages the given colors.
     * @param colors colors to average
     * @return average color
     */
    private Color average(Color... colors) {
        Color sum = Color.BLACK;
        for (Color color : colors) {
            sum = sum.add(color);
        }
        return sum.reduce(colors.length);
    }

    /**
     * Lattice location key inside the current pixel.
     * @param x sample x index
     * @param y sample y index
     */
    private record SampleKey(int x, int y) {
    }
}
