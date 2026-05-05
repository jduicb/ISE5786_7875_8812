package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import geometries.impl.Sphere;
import lighting.AmbientLight;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Unit tests for {@link SimpleRayTracer}.
 */
class SimpleRayTracerTests {

   /** Default constructor to satisfy JavaDoc generator */
   SimpleRayTracerTests() { /* to satisfy JavaDoc generator */ }

   /**
    * Verifies stage 6 shading: ambient attenuation by {@code kA} plus emission.
    */
   @Test
   void testTraceRayAppliesAmbientAttenuationAndEmission() {
      Scene scene = new Scene("Stage 6 shading")
         .setAmbientLight(new AmbientLight(new Color(100, 100, 100)));

      scene.geometries.add(
         new Sphere(new Point(0, 0, -3), 1d)
            .setEmission(new Color(10, 20, 30))
            .setMaterial(new Material().setKA(new Double3(0.4, 0.8, 0))));

      SimpleRayTracer rayTracer = new SimpleRayTracer(scene);

      assertEquals(new Color(50, 100, 30),
         rayTracer.traceRay(new Ray(Point.ZERO, new Vector(0, 0, -1))),
         "traceRay should compute ambient * kA + emission for the closest hit");
   }

   /**
    * Verifies that background color is returned when no geometry is hit.
    */
   @Test
   void testTraceRayReturnsBackgroundWhenRayMisses() {
      Scene scene = new Scene("Background")
         .setBackground(new Color(1, 2, 3))
         .setAmbientLight(new AmbientLight(new Color(100, 100, 100)));

      SimpleRayTracer rayTracer = new SimpleRayTracer(scene);

      assertEquals(new Color(1, 2, 3),
         rayTracer.traceRay(new Ray(Point.ZERO, new Vector(0, 1, 0))),
         "traceRay should return background when nothing is hit");
   }
}
