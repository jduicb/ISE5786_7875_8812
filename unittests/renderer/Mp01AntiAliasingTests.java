package renderer;

import static java.lang.System.nanoTime;

import java.util.List;

import geometries.impl.Cylinder;
import geometries.impl.Plane;
import geometries.impl.Polygon;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import geometries.impl.Tube;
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
     * Builds a rich MP01 scene based on the Stage 8 showcase, with extra
     * high-frequency geometry that makes anti-aliasing easy to see.
     * @return configured MP01 anti-aliasing showcase scene
     */
    private static Scene createRichAaScene() {
        Scene scene = new Scene("MP01 rich anti-aliasing showcase")
                .setBackground(new Color(5, 6, 10))
                .setAmbientLight(new AmbientLight(new Color(12, 12, 15)));

        Material darkWall = new Material().setKD(0.74).setKS(0.16).setKR(0.02).setShininess(45);
        Material mirrorFloor = new Material().setKD(0.34).setKS(0.48).setKR(0.18).setShininess(150);
        Material chrome = new Material().setKD(0.12).setKS(0.74).setKR(0.34).setShininess(220);
        Material blackChrome = new Material().setKD(0.14).setKS(0.70).setKR(new Double3(0.22, 0.24, 0.28)).setShininess(210);
        Material glass = new Material().setKD(0.12).setKS(0.64).setKT(new Double3(0.18, 0.20, 0.22)).setKR(0.04).setShininess(190);
        Material coloredGlass = new Material().setKD(0.22).setKS(0.56).setKT(0.12).setKR(0.08).setShininess(160);
        Material gold = new Material().setKD(new Double3(0.36, 0.27, 0.09)).setKS(0.66).setKR(new Double3(0.22, 0.16, 0.06)).setShininess(200);
        Material redGlass = new Material().setKD(new Double3(0.30, 0.06, 0.04)).setKS(0.62).setKT(new Double3(0.08, 0.02, 0.01)).setKR(0.10).setShininess(170);
        Material greenGlass = new Material().setKD(new Double3(0.06, 0.26, 0.09)).setKS(0.60).setKT(new Double3(0.03, 0.12, 0.04)).setKR(0.09).setShininess(165);
        Material blueGlass = new Material().setKD(new Double3(0.05, 0.10, 0.32)).setKS(0.62).setKT(new Double3(0.02, 0.06, 0.16)).setKR(0.10).setShininess(170);
        Material marble = new Material().setKD(0.52).setKS(0.32).setKR(0.08).setShininess(105);
        Material stone = new Material().setKD(0.70).setKS(0.20).setKR(0.03).setShininess(70);
        Material darkStone = new Material().setKD(0.48).setKS(0.34).setKR(0.12).setShininess(140);
        Material stripeMaterial = new Material().setKD(0.88).setKS(0.04).setShininess(8);
        Material panelMaterial = new Material().setKD(0.58).setKS(0.28).setKR(0.05).setShininess(90);

        scene.geometries.add(
                new Plane(new Point(0, -120, 0), Vector.AXIS_Y)
                        .setEmission(new Color(20, 20, 24))
                        .setMaterial(mirrorFloor),
                new Plane(new Point(0, 0, -455), Vector.AXIS_Z)
                        .setEmission(new Color(14, 15, 22))
                        .setMaterial(darkWall),
                new Plane(new Point(-330, 0, 0), Vector.AXIS_X)
                        .setEmission(new Color(13, 17, 24))
                        .setMaterial(darkWall),
                new Plane(new Point(330, 0, 0), Vector.AXIS_X)
                        .setEmission(new Color(16, 14, 21))
                        .setMaterial(darkWall),

                new Cylinder(120, new Ray(new Point(-115, -120, -268), Vector.AXIS_Y), 18)
                        .setEmission(new Color(26, 24, 27))
                        .setMaterial(darkStone),
                new Cylinder(132, new Ray(new Point(158, -120, -250), Vector.AXIS_Y), 20)
                        .setEmission(new Color(63, 55, 45))
                        .setMaterial(marble),
                new Cylinder(86, new Ray(new Point(256, -120, -335), Vector.AXIS_Y), 16)
                        .setEmission(new Color(74, 61, 38))
                        .setMaterial(gold),

                new Cylinder(43, new Ray(new Point(-42, -102, -280), Vector.AXIS_Y), 235)
                        .setEmission(new Color(38, 39, 44))
                        .setMaterial(chrome),
                new Cylinder(36, new Ray(new Point(-205, -118, -300), Vector.AXIS_Y), 215)
                        .setEmission(new Color(92, 82, 78))
                        .setMaterial(stone),
                new Cylinder(39, new Ray(new Point(113, -103, -245), new Vector(0.55, 1.0, -0.22)), 165)
                        .setEmission(new Color(20, 32, 58))
                        .setMaterial(blackChrome),
                new Cylinder(28, new Ray(new Point(-282, -118, -220), new Vector(-0.16, 1.0, -0.03)), 120)
                        .setEmission(new Color(75, 50, 42))
                        .setMaterial(chrome),

                new Tube(5.5, new Ray(new Point(-320, 54, -404), new Vector(1, 0.06, 0.02)))
                        .setEmission(new Color(22, 28, 54))
                        .setMaterial(chrome),
                new Tube(3.4, new Ray(new Point(-310, 86, -408), new Vector(1, -0.18, 0.02)))
                        .setEmission(new Color(205, 210, 232))
                        .setMaterial(chrome),

                new Sphere(new Point(-35, -72, -118), 66)
                        .setEmission(new Color(92, 86, 78))
                        .setMaterial(chrome),
                new Sphere(new Point(18, -86, -58), 54)
                        .setEmission(new Color(145, 125, 95))
                        .setMaterial(glass),
                new Sphere(new Point(-158, -76, -132), 50)
                        .setEmission(new Color(18, 118, 45))
                        .setMaterial(greenGlass),
                new Sphere(new Point(276, -87, -112), 39)
                        .setEmission(new Color(160, 20, 12))
                        .setMaterial(redGlass),
                new Sphere(new Point(92, -69, -295), 39)
                        .setEmission(new Color(190, 136, 18))
                        .setMaterial(gold),
                new Sphere(new Point(222, -50, -344), 57)
                        .setEmission(new Color(190, 135, 45))
                        .setMaterial(gold),
                new Sphere(new Point(132, -42, -314), 30)
                        .setEmission(new Color(135, 125, 108))
                        .setMaterial(glass),
                new Sphere(new Point(-84, -47, -215), 27)
                        .setEmission(new Color(25, 27, 34))
                        .setMaterial(blackChrome),
                new Sphere(new Point(-235, -72, -208), 25)
                        .setEmission(new Color(160, 155, 145))
                        .setMaterial(chrome),
                new Sphere(new Point(15, -25, -378), 26)
                        .setEmission(new Color(20, 42, 150))
                        .setMaterial(blueGlass),

                new Triangle(
                        new Point(-245, -116, -350),
                        new Point(-165, -116, -350),
                        new Point(-205, 96, -350))
                        .setEmission(new Color(73, 66, 46))
                        .setMaterial(stone),
                new Triangle(
                        new Point(170, -116, -355),
                        new Point(252, -116, -355),
                        new Point(211, -22, -320))
                        .setEmission(new Color(10, 10, 13))
                        .setMaterial(blackChrome),
                new Polygon(
                        new Point(205, -12, -382),
                        new Point(292, 2, -382),
                        new Point(278, 82, -382),
                        new Point(190, 68, -382))
                        .setEmission(new Color(76, 58, 116))
                        .setMaterial(coloredGlass),

                new Sphere(new Point(-245, 142, -170), 11)
                        .setEmission(new Color(255, 245, 230))
                        .setMaterial(new Material().setKD(0.10).setKS(0.45).setShininess(90)),
                new Sphere(new Point(76, 132, -395), 10)
                        .setEmission(new Color(70, 70, 255))
                        .setMaterial(new Material().setKD(0.08).setKS(0.50).setShininess(90)),
                new Sphere(new Point(287, 120, -225), 11)
                        .setEmission(new Color(255, 204, 72))
                        .setMaterial(new Material().setKD(0.10).setKS(0.45).setShininess(90)),
                new Sphere(new Point(304, -64, -125), 7)
                        .setEmission(new Color(255, 38, 20))
                        .setMaterial(new Material().setKD(0.10).setKS(0.35).setShininess(70))
        );

        addBackgroundGrid(scene, stripeMaterial);
        addDiagonalPanels(scene, panelMaterial);
        addFloorAliasingPattern(scene, stripeMaterial);

        scene.lights.addAll(List.of(
                new DirectionalLight(new Color(55, 50, 62), new Vector(-0.25, -0.72, -1)),
                new PointLight(new Color(850, 760, 650), new Point(-245, 142, -170))
                        .setKl(0.00028)
                        .setKq(0.0000011),
                new PointLight(new Color(130, 150, 980), new Point(76, 132, -395))
                        .setKl(0.00022)
                        .setKq(0.0000010),
                new PointLight(new Color(980, 650, 210), new Point(287, 120, -225))
                        .setKl(0.00024)
                        .setKq(0.0000010),
                new SpotLight(new Color(720, 70, 38), new Point(304, -64, -125), new Vector(-0.55, -0.30, -1.2))
                        .setKl(0.00018)
                        .setKq(0.0000009)
                        .setNarrowBeam(7),
                new SpotLight(new Color(480, 640, 980), new Point(-190, 60, 70), new Vector(1.1, -0.8, -2.4))
                        .setKl(0.00020)
                        .setKq(0.0000011)
                        .setNarrowBeam(10)
        ));

        return scene;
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
