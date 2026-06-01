package renderer;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import geometries.impl.Cylinder;
import geometries.impl.OrbitalRing;
import geometries.impl.Plane;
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
 * Stage 8 crazy showcase render restored from the original May 25 version.
 */
@SuppressWarnings("java:S109")
@Disabled("Long-running showcase render; enable manually to regenerate stage8CrazyShowcase.png.")
class Stage8CrazyShowcaseTests {

    /** Default constructor to satisfy JavaDoc generator. */
    Stage8CrazyShowcaseTests() { /* to satisfy JavaDoc generator */ }

    /**
     * Renders the crazy showcase image.
     */
    @Test
    void stage8CrazyShowcase() {
        Scene scene = new Scene("Stage 8 crazy showcase")
                .setBackground(new Color(7, 8, 13))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 14)));

        Material chromeWarm = new Material().setKD(0.10).setKS(0.54).setKR(0.45).setShininess(230);
        Material chromeDark = new Material().setKD(0.07).setKS(0.56).setKR(0.50).setShininess(260);
        Material clearGlass = new Material().setKD(0.10).setKS(0.42).setKT(0.50).setShininess(150);
        Material greenGlass = new Material().setKD(0.12).setKS(0.42)
                .setKT(new Double3(0.28, 0.56, 0.36)).setShininess(160);
        Material redMirror = new Material().setKD(0.18).setKS(0.42)
                .setKR(new Double3(0.38, 0.06, 0.03)).setShininess(170);
        Material goldGlass = new Material().setKD(0.15).setKS(0.46)
                .setKT(new Double3(0.18, 0.12, 0.03)).setKR(0.12).setShininess(180);
        Material stone = new Material().setKD(0.62).setKS(0.24).setKR(0.10).setShininess(75);
        Material blueChrome = new Material().setKD(0.16).setKS(0.50)
                .setKR(new Double3(0.18, 0.12, 0.36)).setShininess(210);
        Material mirrorFloor = new Material().setKD(0.20).setKS(0.32).setKR(0.32).setShininess(140);
        Material darkWall = new Material().setKD(0.72).setKS(0.08).setShininess(25);

        scene.geometries.add(
                new Plane(new Point(0, -128, 0), Vector.AXIS_Y)
                        .setEmission(new Color(22, 21, 24))
                        .setMaterial(mirrorFloor),
                new Plane(new Point(0, 0, -430), Vector.AXIS_Z)
                        .setEmission(new Color(16, 16, 23))
                        .setMaterial(darkWall),
                new Plane(new Point(-300, 0, 0), Vector.AXIS_X)
                        .setEmission(new Color(16, 18, 24))
                        .setMaterial(darkWall),

                new Cylinder(112, new Ray(new Point(90, -130, -305), Vector.AXIS_Y), 14)
                        .setEmission(new Color(70, 58, 48))
                        .setMaterial(new Material().setKD(0.40).setKS(0.36).setKR(0.22).setShininess(120)),
                new Cylinder(94, new Ray(new Point(-86, -130, -218), Vector.AXIS_Y), 13)
                        .setEmission(new Color(32, 33, 42))
                        .setMaterial(new Material().setKD(0.36).setKS(0.32).setKR(0.26).setShininess(110)),
                new Cylinder(64, new Ray(new Point(174, -130, -210), Vector.AXIS_Y), 12)
                        .setEmission(new Color(82, 68, 44))
                        .setMaterial(new Material().setKD(0.38).setKS(0.38).setKR(0.28).setShininess(130)),

                new OrbitalRing(new Point(98, 8, -335), 78, 13, 32,
                        new Color(82, 58, 30),
                        new Material().setKD(0.28).setKS(0.38)
                                .setKR(new Double3(0.24, 0.15, 0.05))
                                .setShininess(150)),

                new Cylinder(34, new Ray(new Point(0, -128, -265), Vector.AXIS_Y), 210)
                        .setEmission(new Color(12, 12, 14))
                        .setMaterial(chromeDark),
                new Cylinder(42, new Ray(new Point(-150, -128, -285), Vector.AXIS_Y), 190)
                        .setEmission(new Color(82, 78, 72))
                        .setMaterial(stone),
                new Cylinder(28, new Ray(new Point(128, -118, -240), new Vector(-0.42, 0.74, 0.18)), 160)
                        .setEmission(new Color(18, 26, 46))
                        .setMaterial(blueChrome),
                new Cylinder(17, new Ray(new Point(-244, -128, -175), Vector.AXIS_Y), 128)
                        .setEmission(new Color(100, 68, 48))
                        .setMaterial(chromeWarm),
                new Cylinder(9, new Ray(new Point(245, -128, -260), Vector.AXIS_Y), 180)
                        .setEmission(new Color(95, 73, 35))
                        .setMaterial(new Material().setKD(0.25).setKS(0.52).setKR(0.32).setShininess(170)),

                new Sphere(new Point(-125, -70, -156), 55)
                        .setEmission(new Color(34, 122, 78))
                        .setMaterial(greenGlass),
                new Sphere(new Point(-24, -72, -118), 54)
                        .setEmission(new Color(34, 34, 38))
                        .setMaterial(chromeWarm),
                new Sphere(new Point(95, -72, -172), 45)
                        .setEmission(new Color(140, 88, 26))
                        .setMaterial(goldGlass),
                new Sphere(new Point(212, -92, -118), 34)
                        .setEmission(new Color(130, 12, 8))
                        .setMaterial(redMirror),
                new Sphere(new Point(-210, -84, -228), 26)
                        .setEmission(new Color(16, 18, 20))
                        .setMaterial(chromeDark),
                new Sphere(new Point(18, -94, -42), 46)
                        .setEmission(new Color(76, 70, 60))
                        .setMaterial(clearGlass),
                new Sphere(new Point(44, 3, -314), 24)
                        .setEmission(new Color(24, 42, 125))
                        .setMaterial(new Material().setKD(0.12).setKS(0.70)
                                .setKR(new Double3(0.06, 0.08, 0.42))
                                .setShininess(220)),
                new Sphere(new Point(186, -43, -326), 28)
                        .setEmission(new Color(178, 154, 74))
                        .setMaterial(goldGlass),
                new Sphere(new Point(-76, -8, -258), 20)
                        .setEmission(new Color(8, 8, 10))
                        .setMaterial(chromeDark),

                new Triangle(
                        new Point(-205, -126, -318),
                        new Point(-114, -126, -318),
                        new Point(-160, -38, -338))
                        .setEmission(new Color(54, 46, 34))
                        .setMaterial(new Material().setKD(0.54).setKS(0.32).setKR(0.08).setShininess(80)),
                new Triangle(
                        new Point(164, -126, -322),
                        new Point(244, -126, -322),
                        new Point(204, -66, -355))
                        .setEmission(new Color(20, 20, 24))
                        .setMaterial(chromeDark)
        );

        scene.lights.add(new PointLight(new Color(230, 210, 180), new Point(-260, 135, 110))
                .setKl(0.00032)
                .setKq(0.0000012));
        scene.lights.add(new SpotLight(new Color(120, 155, 430), new Point(135, 120, -40), new Vector(-0.4, -0.55, -1.0))
                .setKl(0.00018)
                .setKq(0.0000010)
                .setNarrowBeam(10));
        scene.lights.add(new SpotLight(new Color(265, 170, 75), new Point(270, 88, 40), new Vector(-0.9, -0.45, -1.6))
                .setKl(0.00025)
                .setKq(0.0000011)
                .setNarrowBeam(8));
        scene.lights.add(new PointLight(new Color(165, 24, 14), new Point(242, -86, -46))
                .setKl(0.00055)
                .setKq(0.0000030));
        scene.lights.add(new DirectionalLight(new Color(14, 16, 22), new Vector(-0.25, -0.45, -1.0)));

        Camera.getBuilder()
                .setLocation(new Point(0, 80, 760))
                .setDirection(new Point(0, -35, -230), Vector.AXIS_Y)
                .setVpSize(620, 360)
                .setVpDistance(780)
                .setResolution(900, 520)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("stage8CrazyShowcase");
    }
}
