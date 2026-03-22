package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for class {@link Sphere}.
 * The tests verify:
 * <ul>
 * <li>{@link Sphere#getNormal(Point)}</li>
 * </ul>
 */
class SphereTests {

   /** Default constructor to satisfy JavaDoc generator */
   SphereTests() { /* to satisfy JavaDoc generator */ }

   /** Center of the test sphere */
   private static final Point  CENTER       = new Point(0, 0, 0);
   /** Radius of the test sphere */
   private static final double RADIUS       = 5d;
   /** A point on the sphere surface: (3,4,0), distance from origin = 5 */
   private static final Point  SURFACE_POINT = new Point(3, 4, 0);

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong normal */
   private static final String ERROR_NORMAL = "ERROR: wrong sphere normal";

   /**
    * Test method for {@link Sphere#getNormal(Point)}.
    * Verifies the returned normal is a unit vector directed from center to point.
    */
   @Test
   void testGetNormal() {
      Sphere sphere = new Sphere(CENTER, RADIUS);

      // ============ Equivalence Partitions Tests ==============

      // EP01: normal at a point on the sphere surface (3-4-5 Pythagorean triple)
      Vector n = sphere.getNormal(SURFACE_POINT);

      // Ensure unit length
      assertEquals(1d, n.length(), DELTA, ERROR_NORMAL);

      // Ensure direction is from center toward the surface point
      // normalize(SURFACE_POINT - CENTER) = (3/5, 4/5, 0)
      assertEquals(new Vector(0.6, 0.8, 0), n, ERROR_NORMAL);
   }
}
