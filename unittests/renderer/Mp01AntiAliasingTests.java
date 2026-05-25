package renderer;

import static java.lang.System.nanoTime;

import geometries.impl.Plane;
import geometries.impl.Polygon;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import scene.Scene;

/**
 * Extreme visual test for MP01 Anti-Aliasing.
 * <p>
 * This scene intentionally contains very thin high-contrast diagonal strips.
 * Without sampling, the strips should show strong stair-step jagged edges.
 * With 9x9 sampling, the same edges should become visibly smoother.
 * </p>
 */
@SuppressWarnings("java:S109")
class Mp01AntiAliasingTests {

    /** Image width for the extreme AA comparison. */
    private static final int WIDTH = 500;

    /** Image height for the extreme AA comparison. */
    private static final int HEIGHT = 300;

    /** Default constructor to satisfy documentation tools. */
    Mp01AntiAliasingTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Renders the same extreme aliasing scene without sampling and with 9x9 anti-aliasing.
     */
    @Test
    void renderExtremeAntiAliasingComparison() {
        renderFull("aa_extreme_without_sampling", 1, 1, 0);
        renderFull("aa_extreme_with_sampling", 9, 9, -1);
        renderZoom("aa_extreme_without_sampling_zoom", 1, 1, 0);
        renderZoom("aa_extreme_with_sampling_zoom", 9, 9, -1);
    }

    /**
     * Renders a minimal black/white strip scene whose only purpose is to prove AA.
     */
    @Test
    void renderCleanAntiAliasingComparison() {
        renderClean("aa_clean_without_sampling", 1, 1, false);
        renderClean("aa_clean_with_sampling", 9, 9, false);
        renderClean("aa_clean_without_sampling_zoom", 1, 1, true);
        renderClean("aa_clean_with_sampling_zoom", 9, 9, true);
    }

    /**
     * Renders one full-frame version of the extreme scene and prints render time.
     * @param imageName output image name
     * @param sampleRows sample grid rows
     * @param sampleCols sample grid columns
     * @param threads threading mode
     */
    private static void renderFull(String imageName, int sampleRows, int sampleCols, int threads) {
        long start = nanoTime();

        buildExtremeCamera(createExtremeAaScene(), sampleRows, sampleCols, threads)
                .renderImage()
                .writeToImage(imageName);

        printRenderTime(imageName, sampleRows, sampleCols, threads, start);
    }

    /**
     * Renders a cropped view focused only on diagonal stripe edges.
     * @param imageName output image name
     * @param sampleRows sample grid rows
     * @param sampleCols sample grid columns
     * @param threads threading mode
     */
    private static void renderZoom(String imageName, int sampleRows, int sampleCols, int threads) {
        long start = nanoTime();

        Camera.getBuilder()
                .setLocation(new Point(0, 0, 80))
                .setDirection(new Point(5, 23, -208), Vector.AXIS_Y)
                .setVpDistance(100)
                .setVpSize(56, 34)
                .setResolution(WIDTH, HEIGHT)
                .setRayTracer(createExtremeAaScene(), RayTracerType.SIMPLE)
                .setSampling(sampleRows, sampleCols)
                .setSamplingAreaScale(1.0)
                .setMultithreading(threads)
                .build()
                .renderImage()
                .writeToImage(imageName);

        printRenderTime(imageName, sampleRows, sampleCols, threads, start);
    }

    /**
     * Renders the minimal clean AA comparison scene.
     * @param imageName output image name
     * @param sampleRows sample grid rows
     * @param sampleCols sample grid columns
     * @param zoom true for a close-up crop of the diagonal edges
     */
    private static void renderClean(String imageName, int sampleRows, int sampleCols, boolean zoom) {
        long start = nanoTime();

        Camera.Builder builder = Camera.getBuilder()
                .setLocation(new Point(0, 0, 80))
                .setDirection(zoom ? new Point(8, 2, -210) : new Vector(0, 0, -1), Vector.AXIS_Y)
                .setVpDistance(100)
                .setVpSize(zoom ? 46 : 180, zoom ? 27.6 : 108)
                .setResolution(WIDTH, HEIGHT)
                .setRayTracer(createCleanAaScene(), RayTracerType.SIMPLE)
                .setSampling(sampleRows, sampleCols)
                .setSamplingAreaScale(1.0)
                .setMultithreading(sampleRows == 1 ? 0 : -1);

        builder.build()
                .renderImage()
                .writeToImage(imageName);

        printRenderTime(imageName, sampleRows, sampleCols, sampleRows == 1 ? 0 : -1, start);
    }

    /**
     * Builds the camera for the full-frame extreme comparison.
     * @param scene scene to render
     * @param sampleRows sample grid rows
     * @param sampleCols sample grid columns
     * @param threads threading mode
     * @return configured camera
     */
    private static Camera buildExtremeCamera(Scene scene, int sampleRows, int sampleCols, int threads) {
        return Camera.getBuilder()
                .setLocation(new Point(0, 0, 80))
                .setDirection(new Vector(0, 0, -1), Vector.AXIS_Y)
                .setVpDistance(100)
                .setVpSize(180, 108)
                .setResolution(WIDTH, HEIGHT)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setSampling(sampleRows, sampleCols)
                .setSamplingAreaScale(1.0)
                .setMultithreading(threads)
                .build();
    }

    /**
     * Creates a scene designed specifically to make aliasing visible.
     * @return extreme anti-aliasing demo scene
     */
    private static Scene createExtremeAaScene() {
        Scene scene = new Scene("MP01 Extreme Anti-Aliasing Demo")
                .setBackground(new Color(28, 30, 38))
                .setAmbientLight(new AmbientLight(new Color(35, 35, 35), new Double3(0.25)));

        Material flat = new Material().setKD(0.85).setKS(0.05).setShininess(12);
        Material stripeMaterial = new Material().setKD(0.92).setKS(0.04).setShininess(8);

        scene.geometries.add(
                new Plane(new Point(0, -58, 0), Vector.AXIS_Y)
                        .setEmission(new Color(44, 45, 50))
                        .setMaterial(flat),
                new Polygon(
                        new Point(-175, -52, -210),
                        new Point(0, -52, -210),
                        new Point(0, 104, -210),
                        new Point(-175, 104, -210))
                        .setEmission(new Color(15, 17, 24))
                        .setMaterial(flat),
                new Polygon(
                        new Point(0, -52, -210),
                        new Point(175, -52, -210),
                        new Point(175, 104, -210),
                        new Point(0, 104, -210))
                        .setEmission(new Color(224, 224, 216))
                        .setMaterial(flat)
        );

        addDiagonalStripes(scene, stripeMaterial);

        scene.lights.add(new DirectionalLight(new Color(85, 85, 90), new Vector(-1, -1, -2)));
        scene.lights.add(new PointLight(new Color(180, 160, 150), new Point(-120, 95, 20))
                .setKl(0.0008)
                .setKq(0.00008));
        scene.lights.add(new SpotLight(new Color(160, 180, 210), new Point(125, 92, 30), new Vector(-1, -1, -2))
                .setKl(0.0008)
                .setKq(0.00006));

        return scene;
    }

    /**
     * Creates a minimal high-contrast scene with only white diagonal strips on
     * a dark background.
     * @return clean anti-aliasing proof scene
     */
    private static Scene createCleanAaScene() {
        Scene scene = new Scene("MP01 Clean Anti-Aliasing Proof")
                .setBackground(new Color(3, 3, 5))
                .setAmbientLight(AmbientLight.NONE);

        Material flatWhite = new Material().setKA(0).setKD(0).setKS(0).setShininess(1);

        scene.geometries.add(
                cleanStripe(-540, 3.0, 650, flatWhite),
                cleanStripe(-450, 3.0, 650, flatWhite),
                cleanStripe(-360, 3.0, 650, flatWhite),
                cleanStripe(-270, 3.0, 650, flatWhite),
                cleanStripe(-180, 3.0, 650, flatWhite),
                cleanStripe(-90, 3.0, 650, flatWhite)
        );

        return scene;
    }

    /**
     * Adds many thin high-contrast diagonal strips.
     * @param scene target scene
     * @param material stripe material
     */
    private static void addDiagonalStripes(Scene scene, Material material) {
        for (int i = 0; i < 20; i++) {
            double x = -164 + i * 17;
            double width = i % 3 == 0 ? 1.2 : 1.8;
            double slant = 31 + (i % 4) * 5;
            Color color = x < 0
                    ? (i % 2 == 0 ? new Color(255, 255, 255) : new Color(182, 192, 230))
                    : (i % 2 == 0 ? new Color(0, 0, 0) : new Color(42, 48, 78));
            scene.geometries.add(stripe(x, width, slant, color, material, -207.5));
        }

        for (int i = 0; i < 10; i++) {
            double x = -154 + i * 34;
            double width = 0.9;
            double slant = 47 - (i % 3) * 6;
            Color color = x < 0 ? new Color(250, 246, 232) : new Color(12, 14, 26);
            scene.geometries.add(stripe(x, width, slant, color, material, -206.5));
        }
    }

    /**
     * Creates one very narrow diagonal quadrilateral on the back wall.
     * @param bottomX bottom-left x coordinate
     * @param width stripe width
     * @param slant horizontal top offset
     * @param color stripe emission color
     * @param material stripe material
     * @param z stripe z coordinate
     * @return configured stripe polygon
     */
    private static Polygon stripe(double bottomX, double width, double slant, Color color, Material material, double z) {
        return (Polygon) new Polygon(
                new Point(bottomX, -50, z),
                new Point(bottomX + width, -50, z),
                new Point(bottomX + width + slant, 100, z),
                new Point(bottomX + slant, 100, z))
                .setEmission(color)
                .setMaterial(material);
    }

    /**
     * Creates one white strip for the minimal AA proof scene.
     * @param bottomX bottom-left x coordinate
     * @param width strip width
     * @param slant horizontal top offset
     * @param material strip material
     * @return configured white strip polygon
     */
    private static Polygon cleanStripe(double bottomX, double width, double slant, Material material) {
        return (Polygon) new Polygon(
                new Point(bottomX, -95, -210),
                new Point(bottomX + width, -95, -210),
                new Point(bottomX + width + slant, 120, -210),
                new Point(bottomX + slant, 120, -210))
                .setEmission(new Color(255, 255, 255))
                .setMaterial(material);
    }

    /**
     * Prints render timing for one output image.
     * @param imageName output image name
     * @param sampleRows sample grid rows
     * @param sampleCols sample grid columns
     * @param threads threading mode
     * @param start start time from {@link System#nanoTime()}
     */
    private static void printRenderTime(String imageName, int sampleRows, int sampleCols, int threads, long start) {
        double seconds = (nanoTime() - start) / 1_000_000_000.0;
        System.out.printf("%s | sampling=%dx%d | threads=%d | time=%.3f sec%n",
                imageName, sampleRows, sampleCols, threads, seconds);
    }
}
