package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import renderer.sampling.SamplePoint;
import renderer.sampling.SamplingArea;
import renderer.sampling.SamplingSettings;
import renderer.sampling.SamplingShape;

/**
 * Unit tests for adaptive sampling-area mapping.
 */
class SamplingAreaTests {

    /** Default constructor to satisfy documentation tools. */
    SamplingAreaTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Verifies that a sampling area applies the configured area scale.
     */
    @Test
    void testSampleAtRespectsAreaScale() {
        SamplingArea area = SamplingArea.fromPixel(new SamplingSettings(1, 1).setAreaScale(0.5), 2, 2);

        assertEquals(new SamplePoint(-0.25, 0.25), area.sampleAt(0, 0, 2),
                "Top-left adaptive lattice point should be inside the half-sized area");
        assertEquals(new SamplePoint(0.25, -0.25), area.sampleAt(2, 2, 2),
                "Bottom-right adaptive lattice point should be inside the half-sized area");
    }

    /**
     * Verifies that square sampling uses the smaller physical pixel dimension.
     */
    @Test
    void testSampleAtRespectsSquareShape() {
        SamplingArea area = SamplingArea.fromPixel(new SamplingSettings(1, 1).setShape(SamplingShape.SQUARE), 4, 2);

        assertEquals(new SamplePoint(-0.25, 0.5), area.sampleAt(0, 0, 2),
                "Square area should shrink the wider axis");
        assertEquals(new SamplePoint(0.25, -0.5), area.sampleAt(2, 2, 2),
                "Square area should keep the smaller axis full-sized");
    }
}
