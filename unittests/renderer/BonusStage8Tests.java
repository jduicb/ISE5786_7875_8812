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
// @Disabled("Long-running bonus render tests; enable manually when regenerating showcase images.")
class BonusStage8Tests {

    /** Default constructor to satisfy JavaDoc generator. */
    BonusStage8Tests() { /* to satisfy JavaDoc generator */ }

    /** Cinematic horizontal image resolution. */
    private static final int RESOLUTION_X = 900;

    /** Cinematic vertical image resolution. */
    private static final int RESOLUTION_Y = 520;

    /** Render the showcase scene from the front. */
    @Test
    @Disabled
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

    /** Render the showcase scene from a low diagonal floor-level viewpoint. */
    @Test
    void bonusComplexSceneLowDiagonalView() {
        renderShowcaseScene("bonusStage8LowDiagonal",
                new Point(-220, -85, 480),
                new Point(15, -65, -250),
                620,
                360,
                750,
                -5);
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
        Material gold = new Material().setKD(new Double3(0.34, 0.25, 0.08)).setKS(0.72).setKR(new Double3(0.42, 0.31, 0.10)).setShininess(230);
        Material greenGlass = new Material().setKD(new Double3(0.05, 0.24, 0.08)).setKS(0.68).setKT(new Double3(0.06, 0.28, 0.08)).setKR(0.22).setShininess(205);
        Material blueGlass = new Material().setKD(new Double3(0.05, 0.10, 0.30)).setKS(0.72).setKT(new Double3(0.04, 0.10, 0.35)).setKR(0.23).setShininess(210);
        Material marble = new Material().setKD(0.48).setKS(0.35).setKR(0.16).setShininess(115);
        Material stone = new Material().setKD(0.68).setKS(0.24).setKR(0.06).setShininess(70);
        Material darkStone = new Material().setKD(0.45).setKS(0.38).setKR(0.22).setShininess(150);

        Material redDice = new Material()
                .setKD(new Double3(0.32, 0.04, 0.035))
                .setKS(0.78)
                .setKT(new Double3(0.20, 0.035, 0.03))
                .setKR(0.0)
                .setShininess(230);

        Material pyramidStone = new Material()
                .setKD(new Double3(0.70, 0.48, 0.22))
                .setKS(0.34)
                .setKR(0.04)
                .setShininess(90);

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
                new Sphere(new Point(-158, -76, -132), 50)
                        .setEmission(new Color(18, 118, 45))
                        .setMaterial(greenGlass),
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

        addTiltedDiceCube(scene,
                new Point(30, -72, -25),
                28,
                redDice);

        addStonePyramid(scene,
                new Point(276, -119, -112),
                52,
                96,
                pyramidStone);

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
     * Adds a tilted cube built only from existing polygons.
     * The cube replaces the large foreground white sphere.
     * @param scene scene receiving the cube
     * @param center cube center
     * @param halfSize half edge size of the cube
     * @param cubeMaterial material for the cube faces
     */
    private static void addTiltedDiceCube(
            Scene scene,
            Point center,
            double halfSize,
            Material cubeMaterial) {

        Vector uDirection = new Vector(0.84, 0.18, -0.51).normalize();
        Vector helperUp = new Vector(-0.10, 0.96, 0.24).normalize();
        Vector wDirection = uDirection.crossProduct(helperUp).normalize();
        Vector vDirection = wDirection.crossProduct(uDirection).normalize();

        Vector u = uDirection.scale(halfSize);
        Vector v = vDirection.scale(halfSize);
        Vector w = wDirection.scale(halfSize);

        Point p000 = cubeCorner(center, u, v, w, -1, -1, -1);
        Point p100 = cubeCorner(center, u, v, w,  1, -1, -1);
        Point p110 = cubeCorner(center, u, v, w,  1,  1, -1);
        Point p010 = cubeCorner(center, u, v, w, -1,  1, -1);

        Point p001 = cubeCorner(center, u, v, w, -1, -1,  1);
        Point p101 = cubeCorner(center, u, v, w,  1, -1,  1);
        Point p111 = cubeCorner(center, u, v, w,  1,  1,  1);
        Point p011 = cubeCorner(center, u, v, w, -1,  1,  1);

        scene.geometries.add(
                new Polygon(p000, p100, p110, p010)
                        .setEmission(new Color(150, 18, 15))
                        .setMaterial(cubeMaterial),
                new Polygon(p001, p011, p111, p101)
                        .setEmission(new Color(210, 35, 28))
                        .setMaterial(cubeMaterial),
                new Polygon(p000, p001, p101, p100)
                        .setEmission(new Color(180, 24, 20))
                        .setMaterial(cubeMaterial),
                new Polygon(p010, p110, p111, p011)
                        .setEmission(new Color(225, 45, 35))
                        .setMaterial(cubeMaterial),
                new Polygon(p000, p010, p011, p001)
                        .setEmission(new Color(165, 22, 20))
                        .setMaterial(cubeMaterial),
                new Polygon(p100, p101, p111, p110)
                        .setEmission(new Color(230, 42, 34))
                        .setMaterial(cubeMaterial)
        );
    }

    /**
     * Computes a tilted cube corner from three local cube axes.
     * @param center cube center
     * @param u first local axis
     * @param v second local axis
     * @param w third local axis
     * @param su sign on first axis
     * @param sv sign on second axis
     * @param sw sign on third axis
     * @return computed cube corner
     */
    private static Point cubeCorner(
            Point center,
            Vector u,
            Vector v,
            Vector w,
            double su,
            double sv,
            double sw) {
        return center
                .add(u.scale(su))
                .add(v.scale(sv))
                .add(w.scale(sw));
    }


    /**
     * Adds a pyramid built from triangles and one polygon base.
     * The pyramid replaces the large foreground red sphere.
     * @param scene scene receiving the pyramid
     * @param baseCenter center of the square base
     * @param halfBase half size of the square base
     * @param height pyramid height
     * @param material pyramid material
     */
    private static void addStonePyramid(
            Scene scene,
            Point baseCenter,
            double halfBase,
            double height,
            Material material) {

        Vector xAxis = new Vector(0.88, 0, 0.48).normalize().scale(halfBase);
        Vector zAxis = new Vector(-0.48, 0, 0.88).normalize().scale(halfBase);

        Point p1 = baseCenter.add(xAxis.scale(-1)).add(zAxis.scale(-1));
        Point p2 = baseCenter.add(xAxis).add(zAxis.scale(-1));
        Point p3 = baseCenter.add(xAxis).add(zAxis);
        Point p4 = baseCenter.add(xAxis.scale(-1)).add(zAxis);

        Point apex = baseCenter.add(new Vector(-7, height, -9));

        scene.geometries.add(
                new Triangle(p1, p2, apex)
                        .setEmission(new Color(145, 92, 38))
                        .setMaterial(material),
                new Triangle(p2, p3, apex)
                        .setEmission(new Color(195, 132, 55))
                        .setMaterial(material),
                new Triangle(p3, p4, apex)
                        .setEmission(new Color(115, 74, 36))
                        .setMaterial(material),
                new Triangle(p4, p1, apex)
                        .setEmission(new Color(172, 110, 48))
                        .setMaterial(material),
                new Polygon(p1, p4, p3, p2)
                        .setEmission(new Color(90, 62, 36))
                        .setMaterial(material)
        );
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

    /** Main method to run verification renders from command line. */
    public static void main(String[] args) {
        BonusStage8Tests t = new BonusStage8Tests();
        System.out.println("Running bonusComplexSceneFrontView...");
        t.bonusComplexSceneFrontView();
        System.out.println("Done: images/bonusStage8Front.png");
        System.out.println("Running bonusComplexSceneLowDiagonalView...");
        t.bonusComplexSceneLowDiagonalView();
        System.out.println("Done: images/bonusStage8LowDiagonal.png");
    }
}
