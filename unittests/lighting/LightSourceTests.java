package lighting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for light source direction and attenuation calculations.
 */
class LightSourceTests {

   /** Default constructor to satisfy JavaDoc generator */
   LightSourceTests() { /* to satisfy JavaDoc generator */ }

   /**
    * Verifies that directional light has a fixed direction and constant intensity.
    */
   @Test
   void testDirectionalLightGetLAndIntensity() {
      DirectionalLight light = new DirectionalLight(
         new Color(100, 200, 300),
         new Vector(1, 2, 3));

      assertEquals(new Vector(1, 2, 3).normalize(),
         light.getL(new Point(10, 20, 30)),
         "Directional light should return the same normalized direction for every point");
      assertEquals(new Vector(1, 2, 3).normalize(),
         light.getL(new Point(-100, 5, 7)),
         "Directional light direction should not depend on the point");

      assertEquals(new Color(100, 200, 300),
         light.getIntensity(new Point(10, 20, 30)),
         "Directional light intensity should not attenuate");
      assertEquals(new Color(100, 200, 300),
         light.getIntensity(new Point(-100, 5, 7)),
         "Directional light intensity should be constant at every point");
   }

   /**
    * Verifies point light direction from the light position to the shaded point.
    */
   @Test
   void testPointLightGetL() {
      PointLight light = new PointLight(
         new Color(100, 100, 100),
         new Point(1, 2, 3));

      assertEquals(new Vector(1, 0, 0),
         light.getL(new Point(2, 2, 3)),
         "Point light getL should point from the light to the point");
   }

   /**
    * Verifies point light distance attenuation.
    */
   @Test
   void testPointLightIntensityAttenuation() {
      PointLight light = new PointLight(
         new Color(300, 300, 300),
         Point.ZERO)
         .setKc(1)
         .setKl(0.1)
         .setKq(0.01);

      assertEquals(new Color(100, 100, 100),
         light.getIntensity(new Point(10, 0, 0)),
         "Point light intensity should be divided by kC + kL*d + kQ*d^2");
   }

   /**
    * Verifies that point light attenuation coefficients cannot be negative.
    */
   @Test
   void testPointLightRejectsNegativeAttenuation() {
      PointLight light = new PointLight(
         new Color(100, 100, 100),
         Point.ZERO);

      assertThrows(IllegalArgumentException.class,
         () -> light.setKc(-0.1),
         "kC should reject negative attenuation");
      assertThrows(IllegalArgumentException.class,
         () -> light.setKl(-0.1),
         "kL should reject negative attenuation");
      assertThrows(IllegalArgumentException.class,
         () -> light.setKq(-0.1),
         "kQ should reject negative attenuation");
   }

   /**
    * Verifies that the narrow-beam spotlight focuses the light correctly
    * using the power exponent on the directional projection.
    */
   @Test
   void testSpotLightNarrowBeam() {
      // 1. Create a spotlight with a narrow beam factor of 2
      SpotLight narrowLight = new SpotLight(
              new Color(100, 100, 100),
              Point.ZERO,
              new Vector(0, 1, 1)) // Direction is 45 degrees up-right
              .setNarrowBeam(2);   // Exponent = 2

      // 2. Pick a point straight up (Vector 0, 1, 0).
      // The angle between (0,1,1) and (0,1,0) yields a cosine of ~0.707 (which is 1/sqrt(2))
      // Standard spotlight would multiply intensity by 0.707.
      // Narrow-beam (power of 2) should multiply by (0.707)^2 = 0.5.

      Color expectedIntensity = new Color(50, 50, 50); // 100 * 0.5

      assertEquals(expectedIntensity,
              narrowLight.getIntensity(new Point(0, 10, 0)),
              "Narrow-beam spotlight should attenuate intensity by projection^narrowBeam");
   }

   /**
    * Verifies that spotlight narrow-beam exponent must be positive.
    */
   @Test
   void testSpotLightRejectsNonPositiveNarrowBeam() {
      SpotLight light = new SpotLight(
         new Color(100, 100, 100),
         Point.ZERO,
         new Vector(0, 0, -1));

      assertThrows(IllegalArgumentException.class,
         () -> light.setNarrowBeam(0),
         "narrowBeam should reject zero");
      assertThrows(IllegalArgumentException.class,
         () -> light.setNarrowBeam(-1),
         "narrowBeam should reject negative values");
   }

   /**
    * Verifies the point light boundary case at the light position.
    */
   @Test
   void testPointLightBoundaryAtLightPosition() {
      PointLight light = new PointLight(
         new Color(100, 100, 100),
         new Point(1, 2, 3));

      assertThrows(IllegalArgumentException.class,
         () -> light.getL(new Point(1, 2, 3)),
         "getL at the light position should fail because the direction is a zero vector");
      assertEquals(new Color(100, 100, 100),
         light.getIntensity(new Point(1, 2, 3)),
         "Point light intensity at its own position should be the original intensity");
   }

   /**
    * Verifies spotlight intensity in front, behind, and perpendicular to the beam.
    */
   @Test
   void testSpotLightFrontBackAndNinetyDegrees() {
      SpotLight light = new SpotLight(
         new Color(100, 100, 100),
         Point.ZERO,
         new Vector(0, 0, -1));

      assertEquals(new Color(100, 100, 100),
         light.getIntensity(new Point(0, 0, -1)),
         "Spotlight should illuminate points in front of the beam");
      assertEquals(Color.BLACK,
         light.getIntensity(new Point(0, 0, 1)),
         "Spotlight should not illuminate points behind the beam");
      assertEquals(Color.BLACK,
         light.getIntensity(new Point(1, 0, 0)),
         "Spotlight should not illuminate points at 90 degrees to the beam");
   }

   /**
    * Verifies spotlight getL behavior and its zero-vector boundary.
    */
   @Test
   void testSpotLightGetLAndBoundaryAtLightPosition() {
      SpotLight light = new SpotLight(
         new Color(100, 100, 100),
         new Point(1, 2, 3),
         new Vector(0, 0, -1));

      assertEquals(new Vector(0, 1, 0),
         light.getL(new Point(1, 3, 3)),
         "Spotlight getL should point from the light to the point");
      assertThrows(IllegalArgumentException.class,
         () -> light.getL(new Point(1, 2, 3)),
         "Spotlight getL at the light position should fail because the direction is a zero vector");
   }
}
