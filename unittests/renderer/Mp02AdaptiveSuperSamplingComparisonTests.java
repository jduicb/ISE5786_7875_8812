package renderer;

import static java.lang.System.nanoTime;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Vector;
import scene.Scene;

/**
 * Manual MP02 benchmark for comparing regular MP1 anti-aliasing with adaptive super sampling.
 * <p>
 * Uses only the same main full-frame scene and camera composition as {@link Mp01AntiAliasingTests},
 * without the MP1 zoom/crop variant.
 * Enable manually to regenerate comparison images and print timing/ray-count measurements.
 * </p>
 */
@Disabled("Long-running MP02 benchmark; enable manually for ASS measurements.")
class Mp02AdaptiveSuperSamplingComparisonTests {

    /** MP1 final image width. */
    private static final int RESOLUTION_X = 700;

    /** MP1 final image height. */
    private static final int RESOLUTION_Y = 400;

    /** Regular AA grid size used as the MP1 baseline. */
    private static final int AA_GRID_SIZE = 9;

    /** ASS depth matching the potential 9x9 lattice. */
    private static final int ASS_DEPTH = 4;

    /** ASS color tolerance used for the comparison run. */
    private static final double ASS_TOLERANCE = 10.0;

    /** Default constructor to satisfy documentation tools. */
    Mp02AdaptiveSuperSamplingComparisonTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Renders the MP1 main full-frame image in all required comparison modes.
     */
    @Test
    void compareMp1MainImageRegularAaVsAdaptiveSuperSampling() {
        System.out.println();
        System.out.println("MP02 ASS comparison on the MP1 main full-frame image, no crop");
        System.out.println("mode                         | mt | ass | time sec | traced rays");
        System.out.println("-----------------------------+----+-----+----------+------------");

        measure("regular-aa-no-mt", 0, false);
        measure("regular-aa-mt", -2, false);
        measure("ass-no-mt", 0, true);
        measure("ass-mt", -2, true);
    }

    /**
     * Renders one benchmark mode and prints elapsed time plus actual traced ray count.
     * @param modeName output image suffix and printed mode name
     * @param threads threading mode
     * @param adaptive whether ASS is enabled
     */
    private static void measure(String modeName, int threads, boolean adaptive) {
        Camera.Builder builder = mp1FullFrameCameraBuilder()
                .setSampling(AA_GRID_SIZE, AA_GRID_SIZE)
                .setSamplingAreaScale(1.0)
                .setMultithreading(threads);

        if (adaptive) {
            builder.setAdaptiveSuperSampling(ASS_DEPTH, ASS_TOLERANCE);
        } else {
            builder.disableAdaptiveSuperSampling();
        }

        Camera camera = builder.build();
        long start = nanoTime();

        camera.renderImage()
                .writeToImage("mp02_ass_main_image_" + modeName);

        double seconds = (nanoTime() - start) / 1_000_000_000.0;
        System.out.printf("%-28s | %2d | %-3s | %8.3f | %,11d%n",
                modeName, threads, adaptive ? "yes" : "no", seconds, camera.getTracedRayCount());
    }

    /**
     * Builds the same main full-frame camera setup used by the MP1 final comparison.
     * @return initialized camera builder
     */
    private static Camera.Builder mp1FullFrameCameraBuilder() {
        return Camera.getBuilder()
                .setLocation(new Point(0, 80, 760))
                .setDirection(new Point(0, -38, -245), Vector.AXIS_Y)
                .setVpDistance(780)
                .setVpSize(620, 354)
                .setResolution(RESOLUTION_X, RESOLUTION_Y)
                .setRayTracer(createMp1Scene(), RayTracerType.SIMPLE);
    }

    /**
     * Creates the same rich scene used by the MP1 anti-aliasing image.
     * @return configured scene
     */
    private static Scene createMp1Scene() {
        return BonusStage8Tests.createShowcaseScene();
    }
}
