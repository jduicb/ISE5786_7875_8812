package renderer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import renderer.sampling.SamplingPattern;
import renderer.sampling.SamplingShape;

/**
 * Tests for camera-level sampling and multithreading configuration.
 */
class CameraSamplingTests {

    /** Camera location used by sampling tests. */
    private static final Point LOCATION = Point.ZERO;
    /** Camera forward direction used by sampling tests. */
    private static final Vector V_TO = new Vector(0, 0, -1);
    /** Camera up direction used by sampling tests. */
    private static final Vector V_UP = Vector.AXIS_Y;

    /** Default constructor to satisfy documentation tools. */
    CameraSamplingTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Creates a camera builder with common valid settings.
     * @return initialized camera builder
     */
    private static Camera.Builder baseBuilder() {
        return Camera.getBuilder()
                .setLocation(LOCATION)
                .setDirection(V_TO, V_UP)
                .setVpDistance(10)
                .setVpSize(2, 2)
                .setResolution(1, 1);
    }

    /**
     * Verifies that a 2x2 sampling grid creates four rays through the pixel area.
     */
    @Test
    void testConstructRayBeamUsesGridSamplesInsidePixel() {
        Camera camera = baseBuilder()
                .setSampling(2, 2)
                .build();

        List<Ray> rays = camera.constructRayBeam(0, 0);

        assertEquals(4, rays.size(), "A 2x2 grid should create four rays");
        assertEquals(new Ray(LOCATION, new Vector(-0.5, 0.5, -10)), rays.get(0), "Top-left sample ray is wrong");
        assertEquals(new Ray(LOCATION, new Vector(0.5, 0.5, -10)), rays.get(1), "Top-right sample ray is wrong");
        assertEquals(new Ray(LOCATION, new Vector(-0.5, -0.5, -10)), rays.get(2), "Bottom-left sample ray is wrong");
        assertEquals(new Ray(LOCATION, new Vector(0.5, -0.5, -10)), rays.get(3), "Bottom-right sample ray is wrong");
    }

    /**
     * Verifies that sampling can be disabled by sample count or by area scale.
     */
    @Test
    void testConstructRayBeamFallsBackToCenterRayWhenSamplingIsDisabled() {
        Camera oneSample = baseBuilder()
                .setSampling(1, 1)
                .build();
        Camera zeroArea = baseBuilder()
                .setSampling(2, 2)
                .setSamplingAreaScale(0)
                .build();

        assertEquals(List.of(oneSample.constructRay(0, 0)), oneSample.constructRayBeam(0, 0),
                "1x1 sampling should produce only the center ray");
        assertEquals(List.of(zeroArea.constructRay(0, 0)), zeroArea.constructRayBeam(0, 0),
                "Zero sampling area should produce only the center ray");
    }

    /**
     * Verifies that regular sampling counts the actual traced rays.
     */
    @Test
    void testRegularSamplingRayTraceCount() {
        Camera camera = baseBuilder()
                .setResolution(2, 2)
                .setSampling(2, 2)
                .build();

        camera.renderImage();

        assertEquals(16, camera.getTracedRayCount(),
                "Regular 2x2 sampling should trace 4 rays for each of 4 pixels");
    }

    /**
     * Verifies that adaptive sampling counts only the rays actually evaluated.
     */
    @Test
    void testAdaptiveSamplingRayTraceCount() {
        Camera camera = baseBuilder()
                .setResolution(2, 2)
                .setAdaptiveSuperSampling(4, 10)
                .build();

        camera.renderImage();

        assertEquals(20, camera.getTracedRayCount(),
                "Uniform adaptive sampling should trace 5 rays for each of 4 pixels");
    }

    /**
     * Verifies that each render starts a fresh ray trace count.
     */
    @Test
    void testRayTraceCountResetsOnRender() {
        Camera camera = baseBuilder()
                .setResolution(2, 2)
                .build();

        camera.renderImage();
        camera.renderImage();

        assertEquals(4, camera.getTracedRayCount(),
                "The ray trace count should describe the most recent render only");
    }

    /**
     * Verifies public camera configuration methods used by tests and demos.
     */
    @Test
    void testBuilderAcceptsSamplingAndThreadingConfiguration() {
        assertDoesNotThrow(() -> baseBuilder()
                .setSampling(3, 3)
                .setSamplingAreaScale(0.75)
                .setSamplingPattern(SamplingPattern.GRID)
                .setSamplingShape(SamplingShape.RECTANGLE)
                .setAdaptiveSuperSampling(4, 10)
                .disableAdaptiveSuperSampling()
                .setAdaptiveEnabled(true)
                .setAdaptiveDepth(4)
                .setAdaptiveColorTolerance(10)
                .setMultithreading(0)
                .setMultithreading(-1)
                .setMultithreading(-2)
                .setMultithreading(3)
                .setDebugPrint(1)
                .build(), "Valid sampling and threading configuration should build");
    }

    /**
     * Verifies validation for invalid rendering configuration.
     */
    @Test
    void testBuilderRejectsInvalidSamplingAndThreadingConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setSampling(0, 1),
                "Sampling rows must be positive");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setSamplingAreaScale(-1),
                "Sampling area scale cannot be negative");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setAdaptiveSuperSampling(-1, 10),
                "Adaptive depth cannot be negative");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setAdaptiveSuperSampling(4, -1),
                "Adaptive color threshold cannot be negative");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setAdaptiveDepth(-1),
                "Adaptive depth cannot be negative");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setAdaptiveColorTolerance(-1),
                "Adaptive color tolerance cannot be negative");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setMultithreading(-3),
                "Only -2, -1, 0, and positive thread counts are supported");
        assertThrows(IllegalArgumentException.class, () -> baseBuilder().setDebugPrint(-1),
                "Debug print interval cannot be negative");
    }
}
