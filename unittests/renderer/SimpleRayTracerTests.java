package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static primitives.Util.alignZero;

import java.util.List;
import org.junit.jupiter.api.Test;

import geometries.api.Geometry;
import geometries.api.Intersectable;
import geometries.impl.Sphere;
import lighting.AmbientLight;
import lighting.PointLight;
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

   /**
    * Verifies that a hit rejected by preprocessing contributes no color.
    */
   @Test
   void testTraceRayReturnsBlackWhenPreprocessRejectsIntersection() {
      Scene scene = new Scene("Preprocess rejection")
         .setAmbientLight(new AmbientLight(new Color(100, 100, 100)));

      scene.geometries.add(
         new OrthogonalNormalGeometry()
            .setEmission(new Color(10, 20, 30))
            .setMaterial(new Material().setKA(1d)));

      SimpleRayTracer rayTracer = new SimpleRayTracer(scene);

      assertEquals(Color.BLACK,
         rayTracer.traceRay(new Ray(Point.ZERO, new Vector(0, 0, -1))),
         "traceRay should return black when preprocessIntersection rejects the hit");
   }

   /**
    * Verifies that each transparent hit on a shadow ray contributes attenuation,
    * even when the same geometry is intersected more than once.
    */
   @Test
   void testTransparentShadowCountsRepeatedHitsOnSameGeometry() {
      Scene scene = new Scene("Repeated transparent shadow hits");
      scene.geometries.add(
            new LitReceiverGeometry().setMaterial(new Material().setKD(1d)),
            new RepeatedTransparentShadowGeometry().setMaterial(new Material().setKT(0.5)));
      scene.lights.add(new PointLight(new Color(100, 100, 100), new Point(0, 0, 1)));

      SimpleRayTracer rayTracer = new SimpleRayTracer(scene);

      assertEquals(new Color(25, 25, 25),
            rayTracer.traceRay(new Ray(Point.ZERO, new Vector(0, 0, -1))),
            "Two transparent shadow hits with kT=0.5 should attenuate light to 25%");
   }

   /**
    * Verifies that shadow intersections beyond the light source are ignored.
    */
   @Test
   void testShadowCasterBehindLightIsIgnored() {
      Scene scene = new Scene("Shadow caster behind light");
      scene.geometries.add(
            new LitReceiverGeometry().setMaterial(new Material().setKD(1d)),
            new BehindLightShadowGeometry());
      scene.lights.add(new PointLight(new Color(100, 100, 100), new Point(0, 0, 1)));

      SimpleRayTracer rayTracer = new SimpleRayTracer(scene);

      assertEquals(new Color(100, 100, 100),
            rayTracer.traceRay(new Ray(Point.ZERO, new Vector(0, 0, -1))),
            "A geometry behind the light source should not shadow the lit point");
   }

   /**
    * Test geometry whose normal is orthogonal to the tested ray direction.
    */
   private static final class OrthogonalNormalGeometry extends Geometry {
      /**
       * Constructs an orthogonal-normal test geometry.
       */
      private OrthogonalNormalGeometry() {
      }

      @Override
      public Vector getNormal(Point point) {
         return Vector.AXIS_X;
      }

      @Override
      protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
         // The hardcoded distance to the intersection is 1
         double t = 1;

         // We must check if this distance is within the allowed maxDistance
         if (alignZero(t - maxDistance) <= 0) {
            return List.of(new Intersection(this, ray.getPoint(t)));
         }

         // If the intersection is further than the light source, return null
         return null;
      }
   }

   /**
    * Test geometry that receives direct light at a fixed point.
    */
   private static final class LitReceiverGeometry extends Geometry {
      /**
       * Constructs a lit receiver test geometry.
       */
      private LitReceiverGeometry() {
      }

      @Override
      public Vector getNormal(Point point) {
         return new Vector(0, 0, -1);
      }

      @Override
      protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
         if (!ray.direction().equals(new Vector(0, 0, -1))) return null;

         double t = 1;
         return alignZero(t - maxDistance) <= 0
               ? List.of(new Intersectable.Intersection(this, ray.getPoint(t)))
               : null;
      }
   }

   /**
    * Test geometry that intersects the same shadow ray twice.
    */
   private static final class RepeatedTransparentShadowGeometry extends Geometry {
      /**
       * Constructs a repeated transparent shadow test geometry.
       */
      private RepeatedTransparentShadowGeometry() {
      }

      @Override
      public Vector getNormal(Point point) {
         return Vector.AXIS_Z;
      }

      @Override
      protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
         if (!ray.direction().equals(Vector.AXIS_Z)) return null;

         double t1 = 0.5;
         double t2 = 1.0;
         return alignZero(t2 - maxDistance) <= 0
               ? List.of(
                     new Intersectable.Intersection(this, ray.getPoint(t1)),
                     new Intersectable.Intersection(this, ray.getPoint(t2)))
               : null;
      }
   }

   /**
    * Test geometry whose only shadow hit is behind the light source.
    */
   private static final class BehindLightShadowGeometry extends Geometry {
      /**
       * Constructs a behind-light shadow test geometry.
       */
      private BehindLightShadowGeometry() {
      }

      @Override
      public Vector getNormal(Point point) {
         return Vector.AXIS_Z;
      }

      @Override
      protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
         if (!ray.direction().equals(Vector.AXIS_Z)) return null;

         double t = 3.0;
         return alignZero(t - maxDistance) <= 0
               ? List.of(new Intersectable.Intersection(this, ray.getPoint(t)))
               : null;
      }
   }
}
