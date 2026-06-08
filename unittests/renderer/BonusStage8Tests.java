package renderer;

import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import geometries.impl.Cylinder;
import geometries.impl.OrbitalRing;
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
    @Disabled
    void bonusComplexSceneFrontView() {
        renderShowcaseScene("bonusStage8Front",
                new Point(0, 80, 760),
                new Point(0, -35, -230),
                1400,
                809,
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

    /** Low diagonal room-like view from the right side toward the left. */
    @Test
    void bonusStage8RightLowDiagonalView() {
        renderShowcaseScene("bonusStage8RightLowDiagonal",
                new Point(520, -92, 760),
                new Point(-260, -76, -350),
                1500,
                867,
                880,
                0);
    }

    /** Render the portal variant from a low diagonal floor-level viewpoint. */
    @Test
    void bonusPortalShowcaseLowDiagonalView() {
        renderPortalShowcaseScene("bonusStage8PortalLowDiagonal",
                new Point(-245, -96, 505),
                new Point(45, -66, -330),
                650,
                380,
                780,
                -4);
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
    public static Scene createShowcaseScene() {
        Scene scene = new Scene("Stage 8 chrome and glass showcase")
                .setBackground(new Color(7, 8, 13))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 14)));

        Material mirrorFloor = new Material().setKD(0.24).setKS(0.62).setKR(0.39).setShininess(210);
        Material darkWall = new Material().setKD(0.64).setKS(0.22).setKR(0.04).setShininess(65);
        Material chrome = new Material().setKD(0.07).setKS(0.90).setKR(0.76).setShininess(280);
        Material blackChrome = new Material().setKD(0.08).setKS(0.86).setKR(new Double3(0.52, 0.56, 0.66)).setShininess(260);
        Material glass = new Material().setKD(0.14).setKS(0.70).setKT(new Double3(0.20, 0.22, 0.24)).setKR(0.16).setShininess(220);
        Material greenGlass = new Material().setKD(new Double3(0.07, 0.30, 0.10)).setKS(0.64).setKT(new Double3(0.02, 0.10, 0.04)).setKR(0.22).setShininess(200);
        Material redGlass = new Material().setKD(new Double3(0.36, 0.05, 0.04)).setKS(0.74).setKT(new Double3(0.06, 0.01, 0.01)).setKR(0.28).setShininess(220);
        Material blueGlass = new Material().setKD(new Double3(0.05, 0.10, 0.32)).setKS(0.76).setKT(new Double3(0.02, 0.04, 0.14)).setKR(0.25).setShininess(220);
        Material gold = new Material().setKD(new Double3(0.36, 0.26, 0.08)).setKS(0.76).setKR(new Double3(0.44, 0.31, 0.10)).setShininess(245);
        Material marble = new Material().setKD(0.48).setKS(0.36).setKR(0.17).setShininess(120);
        Material stone = new Material().setKD(0.62).setKS(0.28).setKR(0.07).setShininess(75);
        Material darkStone = new Material().setKD(0.40).setKS(0.42).setKR(0.24).setShininess(155);
        Material crystal = new Material().setKD(0.10).setKS(0.82).setKT(new Double3(0.40, 0.35, 0.52)).setKR(0.16).setShininess(235);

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
                        .setEmission(new Color(34, 28, 34))
                        .setMaterial(mirrorFloor),
                new Plane(new Point(0, 0, -455), Vector.AXIS_Z)
                        .setEmission(new Color(48, 36, 48))
                        .setMaterial(darkWall),
                new Plane(new Point(-560, 0, 0), Vector.AXIS_X)
                        .setEmission(new Color(30, 27, 40))
                        .setMaterial(darkWall),

                // Low volumetric platforms, intentionally cylinders rather than flat planes
                new Cylinder(124, new Ray(new Point(-320, -120, -292), Vector.AXIS_Y), 20)
                        .setEmission(new Color(28, 26, 30))
                        .setMaterial(darkStone),
                new Cylinder(136, new Ray(new Point(105, -120, -170), Vector.AXIS_Y), 22)
                        .setEmission(new Color(64, 56, 46))
                        .setMaterial(marble),
                new Cylinder(90, new Ray(new Point(505, -120, -152), Vector.AXIS_Y), 18)
                        .setEmission(new Color(78, 64, 38))
                        .setMaterial(gold),

                // Tall and tilted cylinders for strong 3D volume
                new Cylinder(44, new Ray(new Point(-220, -102, -300), new Vector(-0.48, 1.0, 0.05)), 236)
                        .setEmission(new Color(38, 39, 45))
                        .setMaterial(chrome),
                new Cylinder(37, new Ray(new Point(-430, -118, -320), new Vector(0.48, 1.0, -0.05)), 216)
                        .setEmission(new Color(94, 84, 79))
                        .setMaterial(stone),
                new Cylinder(40, new Ray(new Point(330, -104, -58), new Vector(0.55, 1.0, -0.22)), 168)
                        .setEmission(new Color(20, 33, 60))
                        .setMaterial(blackChrome),
                new Cylinder(28, new Ray(new Point(-505, -118, -204), new Vector(-0.16, 1.0, -0.03)), 120)
                        .setEmission(new Color(74, 50, 42))
                        .setMaterial(chrome),

                new OrbitalRing(new Point(365, 16, -250), 88, 18, 32,
                        new Color(128, 94, 44), gold),

                // Spheres in several depths, colors and optical behaviors
                new Sphere(new Point(-170, -72, -145), 66)
                        .setEmission(new Color(92, 86, 78))
                        .setMaterial(chrome),
                new Sphere(new Point(10, -86, 30), 54)
                        .setEmission(new Color(86, 78, 68))
                        .setMaterial(glass),
                new Sphere(new Point(-420, -76, -118), 50)
                        .setEmission(new Color(12, 84, 36))
                        .setMaterial(greenGlass),
                new Sphere(new Point(575, -87, -18), 39)
                        .setEmission(new Color(160, 20, 12))
                        .setMaterial(redGlass),
                new Sphere(new Point(190, -69, -76), 39)
                        .setEmission(new Color(190, 136, 18))
                        .setMaterial(gold),
                new Sphere(new Point(455, -50, -108), 57)
                        .setEmission(new Color(190, 135, 45))
                        .setMaterial(gold),
                new Sphere(new Point(285, -42, -105), 30)
                        .setEmission(new Color(135, 125, 108))
                        .setMaterial(glass),
                new Sphere(new Point(-255, -47, -220), 27)
                        .setEmission(new Color(25, 27, 34))
                        .setMaterial(blackChrome),
                new Sphere(new Point(-470, -72, -192), 25)
                        .setEmission(new Color(160, 155, 145))
                        .setMaterial(chrome),
                new Sphere(new Point(-20, -25, -350), 26)
                        .setEmission(new Color(20, 42, 150))
                        .setMaterial(blueGlass),

                // Stage-like flat geometry is kept secondary, mostly for all-geometry coverage
                new Triangle(
                        new Point(-500, -116, -360),
                        new Point(-370, -116, -360),
                        new Point(-435, 96, -360))
                        .setEmission(new Color(73, 66, 46))
                        .setMaterial(stone),
                new Triangle(
                        new Point(340, -116, -168),
                        new Point(480, -116, -168),
                        new Point(410, -22, -132))
                        .setEmission(new Color(10, 10, 13))
                        .setMaterial(blackChrome),
                new Polygon(
                        new Point(400, -12, -220),
                        new Point(535, 2, -220),
                        new Point(515, 82, -220),
                        new Point(382, 68, -220))
                        .setEmission(new Color(78, 58, 118))
                        .setMaterial(crystal),

                // Visible glowing markers at light positions, using regular spheres only
                new Sphere(new Point(-510, 142, -180), 11)
                        .setEmission(new Color(255, 245, 230))
                        .setMaterial(new Material().setKD(0.10).setKS(0.45).setShininess(90)),
                new Sphere(new Point(88, 132, -395), 10)
                        .setEmission(new Color(70, 70, 255))
                        .setMaterial(new Material().setKD(0.08).setKS(0.50).setShininess(90)),
                new Sphere(new Point(540, 120, -78), 11)
                        .setEmission(new Color(255, 204, 72))
                        .setMaterial(new Material().setKD(0.10).setKS(0.45).setShininess(90)),
                new Sphere(new Point(600, -64, -18), 7)
                        .setEmission(new Color(255, 38, 20))
                        .setMaterial(new Material().setKD(0.10).setKS(0.35).setShininess(70))
        );

        addTiltedDiceCube(scene,
                new Point(260, -72, 120),
                30,
                redDice);

        addStonePyramid(scene,
                new Point(545, -119, 70),
                54,
                102,
                pyramidStone);

        addPortalRing(scene, new Point(35, 15, -338), 126, 18, 13);
        addPortalCrownSpikes(scene, new Point(35, 15, -344), 126, 18);
        addCrystalShardCurtain(scene);
        addControlledGlowParticles(scene);

        addCrazyShowcaseStyleLights(scene);
        addPortalAccentLights(scene);

        return scene;
    }

    /**
     * Adds a tuned version of the Stage8CrazyShowcaseTests lighting setup.
     * @param scene scene receiving the lights
     */
    private static void addCrazyShowcaseStyleLights(Scene scene) {
        scene.lights.clear();
        scene.lights.add(new PointLight(new Color(190, 170, 145), new Point(-260, 135, 110))
                .setKl(0.00032)
                .setKq(0.0000012));
        scene.lights.add(new SpotLight(new Color(150, 190, 500), new Point(135, 120, -40), new Vector(-0.4, -0.55, -1.0))
                .setKl(0.00018)
                .setKq(0.0000010)
                .setNarrowBeam(10));
        scene.lights.add(new SpotLight(new Color(315, 205, 95), new Point(270, 88, 40), new Vector(-0.9, -0.45, -1.6))
                .setKl(0.00025)
                .setKq(0.0000011)
                .setNarrowBeam(7));
        scene.lights.add(new PointLight(new Color(145, 20, 12), new Point(242, -86, -46))
                .setKl(0.00055)
                .setKq(0.0000030));
        scene.lights.add(new DirectionalLight(new Color(14, 16, 22), new Vector(-0.25, -0.45, -1.0)));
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
     * Adds a portal ring built only from small spheres.
     * @param scene scene receiving the portal
     * @param center center of the ring
     * @param radius ring radius
     * @param count number of portal beads
     * @param beadRadius radius of each bead
     */
    private static void addPortalRing(
            Scene scene,
            Point center,
            double radius,
            int count,
            double beadRadius) {

        Material portalGlass = new Material()
                .setKD(new Double3(0.04, 0.06, 0.18))
                .setKS(0.86)
                .setKT(new Double3(0.22, 0.28, 0.58))
                .setKR(new Double3(0.12, 0.16, 0.28))
                .setShininess(260);

        Material innerGlow = new Material()
                .setKD(0.05)
                .setKS(0.95)
                .setKT(0.55)
                .setKR(0.10)
                .setShininess(300);

        for (int i = 0; i < count; i++) {
            double angle = 2.0 * Math.PI * i / count;

            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);

            Point beadCenter = center.add(new Vector(x, y, 0));

            Color beadColor;
            if (i % 6 == 0) {
                beadColor = new Color(230, 120, 35);
            } else if (i % 3 == 0) {
                beadColor = new Color(90, 60, 210);
            } else {
                beadColor = new Color(35, 85, 230);
            }

            scene.geometries.add(
                    new Sphere(beadCenter, beadRadius)
                            .setEmission(beadColor)
                            .setMaterial(portalGlass)
            );

            if (i % 2 == 0) {
                Point innerBead = center.add(new Vector(
                        radius * 0.68 * Math.cos(angle),
                        radius * 0.68 * Math.sin(angle),
                        7));

                scene.geometries.add(
                        new Sphere(innerBead, beadRadius * 0.43)
                                .setEmission(new Color(55, 155, 255))
                                .setMaterial(innerGlow)
                );
            }
        }

        scene.geometries.add(
                new Sphere(center.add(new Vector(0, 0, 9)), 34)
                        .setEmission(new Color(18, 48, 95))
                        .setMaterial(new Material()
                                .setKD(0.04)
                                .setKS(0.80)
                                .setKT(0.68)
                                .setKR(0.14)
                        .setShininess(260))
        );
    }

    /**
     * Adds transparent triangular portal spikes behind the ring.
     * @param scene scene receiving the spikes
     * @param center portal center
     * @param radius portal radius
     * @param count number of ring divisions
     */
    private static void addPortalCrownSpikes(
            Scene scene,
            Point center,
            double radius,
            int count) {

        Material spikeMaterial = new Material()
                .setKD(0.05)
                .setKS(0.75)
                .setKT(0.36)
                .setKR(0.08)
                .setShininess(220);

        for (int i = 0; i < count; i += 2) {
            double a1 = 2.0 * Math.PI * i / count;
            double a2 = 2.0 * Math.PI * (i + 1) / count;
            double mid = (a1 + a2) / 2.0;

            Point p1 = center.add(new Vector(
                    radius * 0.88 * Math.cos(a1),
                    radius * 0.88 * Math.sin(a1),
                    -8));

            Point p2 = center.add(new Vector(
                    radius * 0.88 * Math.cos(a2),
                    radius * 0.88 * Math.sin(a2),
                    -8));

            Point tip = center.add(new Vector(
                    radius * 1.16 * Math.cos(mid),
                    radius * 1.16 * Math.sin(mid),
                    -16));

            Color color = i % 4 == 0
                    ? new Color(80, 160, 255)
                    : new Color(120, 65, 210);

            scene.geometries.add(
                    new Triangle(p1, p2, tip)
                            .setEmission(color)
                            .setMaterial(spikeMaterial)
            );
        }
    }

    /**
     * Adds a few transparent crystal shards near the portal.
     * @param scene scene that receives the crystal shards
     */
    private static void addCrystalShardCurtain(Scene scene) {
        Material crystal = new Material()
                .setKD(0.05)
                .setKS(0.90)
                .setKT(0.52)
                .setKR(0.13)
                .setShininess(240);

        scene.geometries.add(
                new Triangle(
                        new Point(-460, -96, -372),
                        new Point(-390, -82, -390),
                        new Point(-425, 42, -365))
                        .setEmission(new Color(45, 95, 170))
                        .setMaterial(crystal),

                new Triangle(
                        new Point(-330, -108, -386),
                        new Point(-250, -88, -360),
                        new Point(-290, 62, -374))
                        .setEmission(new Color(75, 60, 190))
                        .setMaterial(crystal),

                new Triangle(
                        new Point(230, -104, -382),
                        new Point(320, -92, -364),
                        new Point(280, 50, -374))
                        .setEmission(new Color(36, 130, 210))
                        .setMaterial(crystal),

                new Triangle(
                        new Point(430, -112, -386),
                        new Point(520, -88, -368),
                        new Point(475, 38, -398))
                        .setEmission(new Color(150, 75, 205))
                        .setMaterial(crystal),

                new Triangle(
                        new Point(545, -104, -356),
                        new Point(610, -88, -380),
                        new Point(585, 28, -368))
                        .setEmission(new Color(205, 112, 42))
                        .setMaterial(crystal)
        );
    }

    /**
     * Adds deterministic glowing particles around the portal.
     * @param scene scene that receives the glow particles
     */
    private static void addControlledGlowParticles(Scene scene) {
        Material sparkMaterial = new Material()
                .setKD(0.02)
                .setKS(0.95)
                .setKR(0.05)
                .setShininess(300);

        for (int i = 0; i < 24; i++) {
            double x = -190 + (i * 37) % 380;
            double y = -92 + (i * 53) % 184;
            double z = -235 - (i * 29) % 145;

            double radius = 1.4 + (i % 4) * 0.45;

            Color color = i % 5 == 0
                    ? new Color(255, 170, 70)
                    : new Color(90, 165, 255);

            scene.geometries.add(
                    new Sphere(new Point(x, y, z), radius)
                            .setEmission(color)
                            .setMaterial(sparkMaterial)
            );
        }
    }

    /**
     * Adds controlled colored lights around the portal.
     * @param scene scene that receives the accent lights
     */
    private static void addPortalAccentLights(Scene scene) {
        scene.lights.addAll(List.of(
                new PointLight(new Color(55, 75, 250), new Point(-92, 112, -320))
                        .setKl(0.00080)
                        .setKq(0.0000032),

                new PointLight(new Color(230, 95, 35), new Point(164, 92, -316))
                        .setKl(0.00090)
                        .setKq(0.0000035),

                new SpotLight(
                        new Color(90, 130, 260),
                        new Point(35, 36, -180),
                        new Vector(0, -0.16, -1))
                        .setKl(0.00080)
                        .setKq(0.0000030)
                        .setNarrowBeam(16)
        ));
    }

    /**
     * Builds the portal variant of the Stage 8 bonus scene.
     * <p>
     * This variant adds extra portal geometry to the same Stage8CrazyShowcase
     * lighting setup used by the base showcase scene.
     * </p>
     * @return the configured portal showcase scene
     */
    public static Scene createPortalShowcaseScene() {
        Scene scene = createShowcaseScene();

        Material portalBead = new Material()
                .setKD(new Double3(0.10, 0.07, 0.12))
                .setKS(0.76)
                .setKT(new Double3(0.10, 0.08, 0.13))
                .setKR(0.0)
                .setShininess(220);

        Material portalCore = new Material()
                .setKD(new Double3(0.07, 0.08, 0.18))
                .setKS(0.68)
                .setKT(new Double3(0.18, 0.18, 0.34))
                .setKR(0.0)
                .setShininess(175);

        Point portalCenter = new Point(35, 18, -372);
        addPortalRing(scene, portalCenter, 122, 18, 12, portalBead);
        addPortalCore(scene, portalCenter, 42, portalCore);

        return scene;
    }

    /**
     * Adds a portal ring made from repeated small spheres.
     * @param scene scene receiving the portal
     * @param center center of the portal ring
     * @param radius radius from the portal center to each bead center
     * @param count number of beads around the ring
     * @param beadRadius radius of each bead sphere
     * @param material material shared by all portal beads
     */
    private static void addPortalRing(
            Scene scene,
            Point center,
            double radius,
            int count,
            double beadRadius,
            Material material) {
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            Point beadCenter = center.add(new Vector(
                    radius * Math.cos(angle),
                    radius * Math.sin(angle),
                    0));

            scene.geometries.add(
                    new Sphere(beadCenter, beadRadius)
                            .setEmission(portalBeadColor(i, count))
                            .setMaterial(material)
            );
        }
    }

    /**
     * Adds a subtle transparent portal core behind the bead ring.
     * @param scene scene receiving the portal core
     * @param center center of the portal core
     * @param radius core sphere radius
     * @param material material for the portal core
     */
    private static void addPortalCore(Scene scene, Point center, double radius, Material material) {
        scene.geometries.add(
                new Sphere(center.add(new Vector(0, -6, 14)), radius)
                        .setEmission(new Color(48, 38, 145))
                        .setMaterial(material)
        );
    }

    /**
     * Chooses a cool portal bead color with a few warm accents.
     * @param index bead index
     * @param count total number of beads
     * @return emission color for the bead
     */
    private static Color portalBeadColor(int index, int count) {
        if (index == 2 || index == count - 3 || index == count / 2) {
            return new Color(245, 158, 92);
        }
        if (index % 3 == 0) {
            return new Color(180, 116, 178);
        }
        if (index % 3 == 1) {
            return new Color(126, 96, 230);
        }
        return new Color(210, 136, 118);
    }

    /**
     * Renders the portal variant from a single camera setup.
     * @param fileName output image file name without extension
     * @param location camera location
     * @param target point the camera looks at
     * @param vpWidth view-plane width
     * @param vpHeight view-plane height
     * @param vpDistance distance from camera to view plane
     * @param rotationDegrees camera rotation angle in degrees
     */
    private static void renderPortalShowcaseScene(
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
                .setRayTracer(createPortalShowcaseScene(), RayTracerType.SIMPLE);

        if (rotationDegrees != 0) {
            builder.rotate(rotationDegrees);
        }

        builder.build()
                .renderImage()
                .writeToImage(fileName);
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

    /**
     * Main method to run verification renders from command line.
     * @param args command-line arguments, currently unused
     */
    public static void main(String[] args) {
        BonusStage8Tests t = new BonusStage8Tests();
        System.out.println("Running bonusComplexSceneFrontView...");
        t.bonusComplexSceneFrontView();
        System.out.println("Done: images/bonusStage8Front.png");
        System.out.println("Running bonusStage8RightLowDiagonalView...");
        t.bonusStage8RightLowDiagonalView();
        System.out.println("Done: images/bonusStage8RightLowDiagonal.png");
        System.out.println("Running bonusPortalShowcaseLowDiagonalView...");
        t.bonusPortalShowcaseLowDiagonalView();
        System.out.println("Done: images/bonusStage8PortalLowDiagonal.png");
    }
}


