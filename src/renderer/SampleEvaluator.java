package renderer;

import primitives.Color;
import renderer.sampling.SamplePoint;

/**
 * Evaluates the color at a two-dimensional sample point.
 */
@FunctionalInterface
interface SampleEvaluator {
    /**
     * Evaluates a sample color.
     * @param sample normalized sample offset
     * @return sampled color
     */
    Color evaluate(SamplePoint sample);
}
