package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import renderer.sampling.SamplePoint;
import renderer.sampling.SamplingGrid;
import renderer.sampling.SamplingSettings;

/**
 * Unit tests for grid sampling infrastructure.
 */
class SamplingGridTests {

    /** Default constructor to satisfy documentation tools. */
    SamplingGridTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Verifies a rectangular 2x3 grid of sample offsets.
     */
    @Test
    void testGridSampleCountAndOffsets() {
        SamplingSettings settings = new SamplingSettings(2, 3);

        List<SamplePoint> samples = SamplingGrid.generate(settings, 6, 4);

        assertEquals(6, samples.size(), "A 2x3 grid should create six samples");
        assertEquals(new SamplePoint(-2, 1), samples.get(0), "First sample offset is wrong");
        assertEquals(new SamplePoint(0, 1), samples.get(1), "Second sample offset is wrong");
        assertEquals(new SamplePoint(2, 1), samples.get(2), "Third sample offset is wrong");
        assertEquals(new SamplePoint(-2, -1), samples.get(3), "Fourth sample offset is wrong");
        assertEquals(new SamplePoint(0, -1), samples.get(4), "Fifth sample offset is wrong");
        assertEquals(new SamplePoint(2, -1), samples.get(5), "Sixth sample offset is wrong");
    }

    /**
     * Verifies that disabled sampling produces only the center offset.
     */
    @Test
    void testDisabledSamplingReturnsCenterOffset() {
        assertEquals(List.of(new SamplePoint(0, 0)),
                SamplingGrid.generate(new SamplingSettings(1, 1), 6, 4),
                "1x1 sampling should return only the center");
        assertEquals(List.of(new SamplePoint(0, 0)),
                SamplingGrid.generate(new SamplingSettings(2, 2).setAreaScale(0), 6, 4),
                "Zero sampling area should return only the center");
    }
}
