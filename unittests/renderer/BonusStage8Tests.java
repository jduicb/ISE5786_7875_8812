package renderer;

import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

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
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Bonus Stage 8 showcase renders: one rich three-dimensional scene rendered
 * from several camera angles.
 */
@SuppressWarnings("java:S109")
@Disabled("Long-running bonus render tests; enable manually when regenerating showcase images.")
class BonusStage8Tests {

    /** Default constructor to satisfy JavaDoc generator. */
    BonusStage8Tests() { /* to satisfy JavaDoc generator */ }

    /** Cinematic horizontal image resolution. */
    private static final int RESOLUTION_X = 900;

    /** Cinematic vertical image resolution. */
    private static final int RESOLUTION_Y = 520;

    /** Render the showcase scene from the front. */
    @Test
    void bonusComplexSceneFrontView() {
        renderShowcaseScene("bonusStage8Front",
                new Point(0, 80, 760),
                new Point(0, -38, -245),
                620,
                360,
                780,
                0);
    }

    /** Render the same showcase scene from the side. */
    @Test
    void bonusComplexSceneSideView() {
        renderShowcaseScene("bonusStage8Side",
                new Point(460, 55, 520),
                new Point(0, -42, -250),
                660,
                385,
                820,
                0);
    }

    /** Render the same showcase scene from a higher viewpoint. */
    @Test
    void bonusComplexSceneHighView() {
        renderShowcaseScene("bonusStage8High",
                new Point(40, 330, 650),
                new Point(0, -95, -260),
                700,
                405,
                850,
                0);
    }

    /** Render the same showcase scene with a rotated camera. */
    @Test
    void bonusComplexSceneRotatedView() {
        renderShowcaseScene("bonusStage8Rotated",
                new Point(0, 80, 760),
                new Point(0, -38, -245),
                620,
                360,
                780,
                18);
    }

    /**
     * Builds the shared Stage 8 bonus showcase scene.
     * <p>
     * The scene deliberately uses only existing geometry classes. It is designed
     * as a reflective showroom with volumetric objects at different depths,
     * heights and materials, so the result is not a flat collection of shapes.
     * </p>
     * @return the configured bonus scene
     */
    private static Scene createShowcaseScene() {
        Scene scene = new Scene("Stage 8 chrome and glass showcase")
                .setBackground(new Color(5, 6, 10))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 13)));

        Material darkWall = new Material().setKD(0.72).setKS(0.16).setKR(0.03).setShininess(45);
        Material mirrorFloor = new Material().setKD(0.28).setKS(0.58).setKR(0.32).setShininess(190);
        Material chrome = new Material().setKD(0.08).setKS(0.88).setKR(0.72).setShininess(260);
        Material blackChrome = new Material().setKD(0.10).setKS(0.82).setKR(new Double3(0.50, 0.54, 0.62)).setShininess(240);
        Material glass = new Material().setKD(0.08).setKS(0.82).setKT(new Double3(0.62, 0.66, 0.70)).setKR(0.08).setShininess(260);
        Material coloredGlass = new Material().setKD(0.18).setKS(0.62).setKT(0.28).setKR(0.18).setShininess(190);
        Material gold = new Material().setKD(new Double3(0.34, 0.25, 0.08)).setKS(0.72).setKR(new Double3(0.42, 0.31, 0.10)).setShininess(230);
        Material redGlass = new Material().setKD(new Double3(0.28, 0.05, 0.04)).setKS(0.70).setKT(new Double3(0.18, 0.03, 0.02)).setKR(0.28).setShininess(210);
        Material greenGlass = new Material().setKD(new Double3(0.05, 0.24, 0.08)).setKS(0.68).setKT(new Double3(0.06, 0.28, 0.08)).setKR(0.22).setShininess(205);
        Material blueGlass = new Material().setKD(new Double3(0.05, 0.10, 0.30)).setKS(0.72).setKT(new Double3(0.04, 0.10, 0.35)).setKR(0.23).setShininess(210);
        Material marble = new Material().setKD(0.48).setKS(0.35).setKR(0.16).setShininess(115);
        Material stone = new Material().setKD(0.68).setKS(0.24).setKR(0.06).setShininess(70);
        Material darkStone = new Material().setKD(0.45).setKS(0.38).setKR(0.22).setShininess(150);

        scene.geometries.add(
                // Reflective room shell
                new Plane(new Point(0, -120, 0), Vector.AXIS_Y)
                        .setEmission(new Color(20, 20, 24))
                        .setMaterial(mirrorFloor),
                new Plane(new Point(0, 0, -455), Vector.AXIS_Z)
                        .setEmission(new Color(14, 15, 22))
                        .setMaterial(darkWall),
                new Plane(new Point(-330, 0, 0), Vector.AXIS_X)
                        .setEmission(new Color(13, 17, 24))
                        .setMaterial(darkWall),

                // Low volumetric platforms, intentionally cylinders rather than flat planes
                new Cylinder(120, new Ray(new Point(-115, -120, -268), Vector.AXIS_Y), 18)
                        .setEmission(new Color(26, 24, 27))
                        .setMaterial(darkStone),
                new Cylinder(132, new Ray(new Point(158, -120, -250), Vector.AXIS_Y), 20)
                        .setEmission(new Color(63, 55, 45))
                        .setMaterial(marble),
                new Cylinder(86, new Ray(new Point(256, -120, -335), Vector.AXIS_Y), 16)
                        .setEmission(new Color(74, 61, 38))
                        .setMaterial(gold),

                // Tall and tilted cylinders for strong 3D volume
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

                // Infinite tube used as a thin background rail/pipe, not a new geometry type
                new Tube(5.5, new Ray(new Point(-320, 54, -404), new Vector(1, 0.06, 0.02)))
                        .setEmission(new Color(22, 28, 54))
                        .setMaterial(chrome),

                // Spheres in several depths, colors and optical behaviors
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

                // Stage-like flat geometry is kept secondary, mostly for all-geometry coverage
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
                        .setMaterial(new Material().setKD(0.18).setKS(0.78).setKT(0.30).setKR(0.16).setShininess(210)),

                // Visible glowing markers at light positions, using regular spheres only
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
     * Renders the showcase scene from a single camera setup.
     * @param fileName output image file name without extension
     * @param location camera location
     * @param target point the camera looks at
     * @param vpWidth view-plane width
     * @param vpHeight view-plane height
     * @param vpDistance distance from camera to view plane
     * @param rotationDegrees camera rotation angle in degrees
     */
    private static void renderShowcaseScene(
            String fileName,
            Point location,
            Point target,
            double vpWidth,
            double vpHeight,
            double vpDistance,
            double rotationDegrees) {
        Camera.Builder builder = Camera.getBuilder()
                .setLocation(location)
                .setDirection(target, Vector.AXIS_Y)
                .setVpSize(vpWidth, vpHeight)
                .setVpDistance(vpDistance)
                .setResolution(RESOLUTION_X, RESOLUTION_Y)
                .setRayTracer(createShowcaseScene(), RayTracerType.SIMPLE);

        if (rotationDegrees != 0) {
            builder.rotate(rotationDegrees);
        }

        builder.build()
                .renderImage()
                .writeToImage(fileName);
    }
}
