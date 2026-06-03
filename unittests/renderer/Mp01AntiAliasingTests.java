package renderer;

import static java.lang.System.nanoTime;

import java.util.List;

import geometries.impl.Cylinder;
import geometries.impl.Plane;
import geometries.impl.Polygon;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import geometries.impl.Tube;
import geometries.impl.OrbitalRing;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Final visual test for MP01 Anti-Aliasing.
 * <p>
 * The same rich scene is rendered with and without super-sampling, including a
 * close-up focused on curved silhouettes and diagonal high-contrast lines.
 * </p>
 */
@SuppressWarnings("java:S109")

@Disabled //
class Mp01AntiAliasingTests {

    /** Final image width. */
    private static final int RESOLUTION_X = 700;

    /** Final image height. */
    private static final int RESOLUTION_Y = 400;

    /** Default constructor to satisfy documentation tools. */
    Mp01AntiAliasingTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Renders the final MP01 comparison: full frame and zoom, with and without sampling.
     */
    @Test
    void renderMp01FinalComparison() {
        renderFinal("mp01_final_without_sampling", 1, 1, -2, false);
        renderFinal("mp01_final_with_sampling", 17, 17, -2, false);

        renderFinal("mp01_final_without_sampling_zoom", 1, 1, -2, true);
        renderFinal("mp01_final_with_sampling_zoom", 17, 17, -2, true);
    }

    /**
     * Renders one final comparison image and prints render time.
     * @param imageName output image name
     * @param sampleRows sample grid rows
     * @param sampleCols sample grid columns
     * @param threads threading mode
     * @param zoom true for a close-up crop
     */
    private static void renderFinal(String imageName, int sampleRows, int sampleCols, int threads, boolean zoom) {
        long start = nanoTime();

        Camera.getBuilder()
                .setLocation(zoom ? new Point(8, -12, 265) : new Point(0, 80, 760))
                .setDirection(zoom ? new Point(-42, -74, -122) : new Point(0, -38, -245), Vector.AXIS_Y)
                .setVpDistance(zoom ? 215 : 780)
                .setVpSize(zoom ? 78 : 620, zoom ? 44.6 : 354)
                .setResolution(RESOLUTION_X, RESOLUTION_Y)
                .setRayTracer(createRichAaScene(), RayTracerType.SIMPLE)
                .setSampling(sampleRows, sampleCols)
                .setSamplingAreaScale(1.0)
                .setMultithreading(threads)
                .build()
                .renderImage()
                .writeToImage(imageName);

        printRenderTime(imageName, sampleRows, sampleCols, threads, start);
    }

    /**
     * Use the Bonus Stage 8 showcase scene for MP01 anti-aliasing renders.
     * The shared scene is provided by `BonusStage8Tests.createShowcaseScene()`.
     * @return configured scene to render for MP01
     */
    private static Scene createRichAaScene() {
        return BonusStage8Tests.createShowcaseScene();
    }

    /**
     * Adds thin wall lines behind the objects for visible stair-step edges.
     * @param scene target scene
     * @param material line material
     */
    private static void addBackgroundGrid(Scene scene, Material material) {
        for (int i = 0; i < 13; i++) {
            double x = -282 + i * 47;
            Color color = i % 2 == 0 ? new Color(236, 238, 232) : new Color(56, 70, 132);
            scene.geometries.add(wallStripe(x, -112, 1.6, 238, 0, color, material));
        }

        for (int i = 0; i < 7; i++) {
            double y = -96 + i * 34;
            scene.geometries.add(wallStripe(-300, y, 600, 1.4, 0,
                    i % 2 == 0 ? new Color(35, 42, 74) : new Color(200, 206, 224), material));
        }

        for (int i = 0; i < 11; i++) {
            double x = -286 + i * 56;
            double slant = i % 2 == 0 ? 44 : -38;
            Color color = i % 2 == 0 ? new Color(252, 250, 232) : new Color(20, 23, 38);
            scene.geometries.add(wallStripe(x, -112, 2.2, 210, slant, color, material));
        }
    }

    /**
     * Adds diagonal panels with hard, sloped edges.
     * @param scene target scene
     * @param material panel material
     */
    private static void addDiagonalPanels(Scene scene, Material material) {
        scene.geometries.add(
                new Triangle(
                        new Point(-308, -108, -430),
                        new Point(-236, -108, -430),
                        new Point(-272, 118, -430))
                        .setEmission(new Color(145, 40, 72))
                        .setMaterial(material),
                new Triangle(
                        new Point(232, -110, -428),
                        new Point(306, -110, -428),
                        new Point(270, 116, -428))
                        .setEmission(new Color(38, 138, 152))
                        .setMaterial(material),
                new Polygon(
                        new Point(-32, -104, -431),
                        new Point(14, -104, -431),
                        new Point(78, 112, -431),
                        new Point(30, 112, -431))
                        .setEmission(new Color(230, 210, 76))
                        .setMaterial(material)
        );
    }

    /**
     * Adds a checker-like floor and diagonal floor strokes near the camera.
     * @param scene target scene
     * @param material line material
     */
    private static void addFloorAliasingPattern(Scene scene, Material material) {
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 8; col++) {
                double x = -192 + col * 48;
                double z = -84 - row * 48;
                Color color = (row + col) % 2 == 0
                        ? new Color(34, 35, 39)
                        : new Color(172, 166, 146);
                scene.geometries.add(floorTile(x, z, 44, color, material));
            }
        }

        for (int i = 0; i < 12; i++) {
            double x = -286 + i * 48;
            Color color = i % 2 == 0 ? new Color(240, 238, 216) : new Color(18, 22, 34);
            scene.geometries.add(floorStripe(x, -66, 2.1, 330, 72, color, material));
        }
    }

    /**
     * Creates one wall stripe on the back wall.
     * @param x lower-left x coordinate
     * @param y lower-left y coordinate
     * @param width stripe width
     * @param height stripe height
     * @param slant top offset in x
     * @param color stripe color
     * @param material stripe material
     * @return configured stripe polygon
     */
    private static Polygon wallStripe(double x, double y, double width, double height, double slant,
                                      Color color, Material material) {
        Polygon polygon = new Polygon(
                new Point(x, y, -452.2),
                new Point(x + width, y, -452.2),
                new Point(x + width + slant, y + height, -452.2),
                new Point(x + slant, y + height, -452.2));
        polygon.setEmission(color).setMaterial(material);
        return polygon;
    }

    /**
     * Creates one floor checker tile.
     * @param x lower-left x coordinate
     * @param z near z coordinate
     * @param size tile size
     * @param color tile color
     * @param material tile material
     * @return configured tile polygon
     */
    private static Polygon floorTile(double x, double z, double size, Color color, Material material) {
        Polygon polygon = new Polygon(
                new Point(x, -119.4, z),
                new Point(x + size, -119.4, z),
                new Point(x + size, -119.4, z - size),
                new Point(x, -119.4, z - size));
        polygon.setEmission(color).setMaterial(material);
        return polygon;
    }

    /**
     * Creates one thin diagonal stripe on the floor.
     * @param x near-left x coordinate
     * @param z near z coordinate
     * @param width stripe width
     * @param length stripe length
     * @param slant far offset in x
     * @param color stripe color
     * @param material stripe material
     * @return configured floor stripe polygon
     */
    private static Polygon floorStripe(double x, double z, double width, double length, double slant,
                                       Color color, Material material) {
        Polygon polygon = new Polygon(
                new Point(x, -119.1, z),
                new Point(x + width, -119.1, z),
                new Point(x + width + slant, -119.1, z - length),
                new Point(x + slant, -119.1, z - length));
        polygon.setEmission(color).setMaterial(material);
        return polygon;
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
