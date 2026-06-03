package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import renderer.sampling.SamplingSettings;

/**
 * Unit tests for {@link SamplingSettings}.
 */
class SamplingSettingsTests {

    /** Default constructor to satisfy documentation tools. */
    SamplingSettingsTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Verifies that adaptive sampling configuration is part of SamplingSettings.
     */
    @Test
    void testAdaptiveConfigurationIsStoredInSamplingSettings() {
        SamplingSettings settings = new SamplingSettings(3, 3)
                .setAdaptiveEnabled(true)
                .setAdaptiveDepth(4)
                .setAdaptiveColorTolerance(8);

        assertTrue(settings.isAdaptiveEnabled(), "Adaptive sampling should be enabled by settings");
        assertEquals(4, settings.adaptiveDepth(), "Adaptive depth should be configurable");
        assertEquals(8, settings.adaptiveColorTolerance(), 1e-10,
                "Adaptive color tolerance should be configurable");
    }

    /**
     * Verifies boundary values for adaptive configuration.
     */
    @Test
    void testAdaptiveConfigurationValidation() {
        assertFalse(new SamplingSettings(1, 1).setAdaptiveDepth(0).isAdaptiveEnabled(),
                "Depth zero should keep adaptive sampling disabled");
        assertThrows(IllegalArgumentException.class, () -> new SamplingSettings(1, 1).setAdaptiveDepth(-1),
                "Adaptive depth cannot be negative");
        assertThrows(IllegalArgumentException.class, () -> new SamplingSettings(1, 1).setAdaptiveColorTolerance(-1),
                "Adaptive color tolerance cannot be negative");
    }
}
