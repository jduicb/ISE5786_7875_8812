package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.Cylinder;
import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Required personal Stage 8 image with shadow, transparency, reflection, and
 * partial shadow through a transparent body.
 */
@SuppressWarnings("java:S109")
class Stage8RequiredImageTests {

   /** Default constructor to satisfy JavaDoc generator. */
   Stage8RequiredImageTests() { /* to satisfy JavaDoc generator */ }

   /**
    * Renders a compact personal scene that demonstrates all required Stage 8
    * effects together.
    */
   @Test
   void stage8RequiredPersonalScene() {
      Scene scene = new Scene("Stage 8 required personal scene")
            .setBackground(new Color(12, 14, 22))
            .setAmbientLight(new AmbientLight(new Color(24, 24, 28)));

      scene.geometries.add(
            new Plane(new Point(0, -90, 0), Vector.AXIS_Y)
                  .setEmission(new Color(35, 36, 42))
                  .setMaterial(new Material().setKD(0.42).setKS(0.22).setKR(0.24).setShininess(90)),
            new Triangle(
                  new Point(-115, -88, -125),
                  new Point(120, -88, -145),
                  new Point(20, 82, -205))
                  .setEmission(new Color(82, 34, 38))
                  .setMaterial(new Material().setKD(0.38).setKS(0.14).setShininess(45)),
            new Sphere(new Point(-42, -48, -95), 36)
                  .setEmission(new Color(34, 78, 160))
                  .setMaterial(new Material().setKD(0.16).setKS(0.38).setKT(0.55).setShininess(130)),
            new Cylinder(16, new Ray(new Point(58, -90, -155), Vector.AXIS_Y), 105)
                  .setEmission(new Color(72, 54, 36))
                  .setMaterial(new Material().setKD(0.32).setKS(0.42).setKR(0.36).setShininess(150))
      );

      scene.lights.add(new PointLight(new Color(230, 155, 115), new Point(95, 75, 105))
            .setKl(0.00045)
            .setKq(0.000002));
      scene.lights.add(new SpotLight(new Color(390, 280, 205), new Point(-135, 120, 95), new Vector(1, -1, -1.7))
            .setKl(0.0002)
            .setKq(0.000001)
            .setNarrowBeam(8));

      Camera.getBuilder()
            .setLocation(new Point(0, 35, 430))
            .setDirection(new Point(0, -40, -135), Vector.AXIS_Y)
            .setVpDistance(480)
            .setVpSize(260, 260)
            .setResolution(500, 500)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("stage8RequiredPersonalScene");
   }
}
