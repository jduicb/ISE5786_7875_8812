package renderer;

import java.util.List;

import org.junit.jupiter.api.Test;

import geometries.impl.Cylinder;
import geometries.impl.Plane;
import geometries.impl.Polygon;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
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
 * Bonus Stage 8 render scenes: one rich scene, rendered from several camera angles.
 */
@SuppressWarnings("java:S109")
class BonusStage8Tests {

    /** Default constructor to satisfy JavaDoc generator */
    BonusStage8Tests() { /* to satisfy JavaDoc generator */ }

    /** Common square image resolution for the bonus renders. */
    private static final int RESOLUTION = 500;

    /** Render the complex scene from the front. */
    @Test
    void bonusComplexSceneFrontView() {
        renderBonusScene("bonusStage8Front",
                new Point(0, 20, 650),
                new Point(0, -35, -190),
                340,
                720,
                0);
    }

    /** Render the same complex scene from the side. */
    @Test
    void bonusComplexSceneSideView() {
        renderBonusScene("bonusStage8Side",
                new Point(360, 15, 410),
                new Point(0, -45, -190),
                380,
                720,
                0);
    }

    /** Render the same complex scene from a higher viewpoint. */
    @Test
    void bonusComplexSceneHighView() {
        renderBonusScene("bonusStage8High",
                new Point(0, 260, 520),
                new Point(0, -95, -205),
                420,
                760,
                0);
    }

    /** Render the same complex scene with a rotated camera. */
    @Test
    void bonusComplexSceneRotatedView() {
        renderBonusScene("bonusStage8Rotated",
                new Point(0, 20, 650),
                new Point(0, -35, -190),
                340,
                720,
                25);
    }

    /**
     * Builds the shared rich scene used by all bonus camera angles.
     * @return the configured bonus scene
     */
    private static Scene createBonusScene() {
        Scene scene = new Scene("Stage 8 bonus complex scene")
                .setBackground(new Color(8, 10, 18))
                .setAmbientLight(new AmbientLight(new Color(22, 22, 28)));

        Material matteWall = new Material().setKD(0.65).setKS(0.12).setShininess(35);
        Material glossyFloor = new Material().setKD(0.45).setKS(0.35).setKR(0.18).setShininess(80);
        Material glass = new Material().setKD(0.18).setKS(0.65).setKT(0.45).setShininess(160);
        Material mirror = new Material().setKD(0.12).setKS(0.75).setKR(0.55).setShininess(220);
        Material coloredMatte = new Material().setKD(0.55).setKS(0.35).setShininess(70);
        Material semiReflective = new Material()
                .setKD(new Double3(0.35, 0.25, 0.45))
                .setKS(0.55)
                .setKR(new Double3(0.25, 0.15, 0.35))
                .setShininess(140);

        scene.geometries.add(
                new Plane(new Point(0, -120, 0), Vector.AXIS_Y)
                        .setEmission(new Color(28, 30, 36))
                        .setMaterial(glossyFloor),
                new Plane(new Point(0, 0, -360), Vector.AXIS_Z)
                        .setEmission(new Color(32, 35, 48))
                        .setMaterial(matteWall),
                new Plane(new Point(-230, 0, 0), Vector.AXIS_X)
                        .setEmission(new Color(24, 32, 42))
                        .setMaterial(matteWall),
                new Triangle(
                        new Point(-175, -118, -115),
                        new Point(175, -118, -115),
                        new Point(0, -118, -320))
                        .setEmission(new Color(90, 38, 42))
                        .setMaterial(coloredMatte),
                new Triangle(
                        new Point(-165, 95, -305),
                        new Point(0, -70, -255),
                        new Point(165, 95, -305))
                        .setEmission(new Color(18, 18, 22))
                        .setMaterial(mirror),
                new Polygon(
                        new Point(-125, -35, -235),
                        new Point(-30, -35, -245),
                        new Point(-30, 82, -245),
                        new Point(-125, 82, -235))
                        .setEmission(new Color(30, 78, 70))
                        .setMaterial(semiReflective),
                new Sphere(new Point(-78, -58, -145), 45)
                        .setEmission(new Color(35, 80, 180))
                        .setMaterial(glass),
                new Sphere(new Point(72, -62, -175), 48)
                        .setEmission(new Color(115, 45, 32))
                        .setMaterial(mirror),
                new Sphere(new Point(0, 18, -218), 28)
                        .setEmission(new Color(190, 145, 40))
                        .setMaterial(coloredMatte),
                new Cylinder(18, new Ray(new Point(-150, -120, -235), Vector.AXIS_Y), 160)
                        .setEmission(new Color(45, 95, 115))
                        .setMaterial(new Material().setKD(0.45).setKS(0.45).setKR(0.18).setShininess(120)),
                new Cylinder(14, new Ray(new Point(150, -120, -250), Vector.AXIS_Y), 125)
                        .setEmission(new Color(105, 82, 45))
                        .setMaterial(new Material().setKD(0.5).setKS(0.4).setKT(0.12).setShininess(90))
        );

        scene.lights.addAll(List.of(
                new DirectionalLight(new Color(130, 120, 105), new Vector(-0.4, -0.8, -1)),
                new PointLight(new Color(520, 320, 210), new Point(95, 105, 95))
                        .setKl(0.00035)
                        .setKq(0.0000018),
                new SpotLight(new Color(760, 520, 380), new Point(-135, 130, 145), new Vector(1, -1.1, -2.2))
                        .setKl(0.0002)
                        .setKq(0.0000012)
                        .setNarrowBeam(9)
        ));

        return scene;
    }

    /**
     * Renders the bonus scene from a single camera setup.
     * @param fileName output image file name without extension
     * @param location camera location
     * @param target point the camera looks at
     * @param vpSize square view-plane size
     * @param vpDistance distance from camera to view plane
     * @param rotationDegrees camera rotation angle in degrees
     */
    private static void renderBonusScene(
            String fileName,
            Point location,
            Point target,
            double vpSize,
            double vpDistance,
            double rotationDegrees) {
        Camera.Builder builder = Camera.getBuilder()
                .setLocation(location)
                .setDirection(target, Vector.AXIS_Y)
                .setVpSize(vpSize, vpSize)
                .setVpDistance(vpDistance)
                .setResolution(RESOLUTION, RESOLUTION)
                .setRayTracer(createBonusScene(), RayTracerType.SIMPLE);

        if (rotationDegrees != 0) {
            builder.rotate(rotationDegrees);
        }

        builder.build()
                .renderImage()
                .writeToImage(fileName);
    }
}
