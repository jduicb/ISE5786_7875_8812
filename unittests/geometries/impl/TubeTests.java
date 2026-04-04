package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Tube}.
 * The tests verify:
 * <ul>
 * <li>{@link Tube#getNormal(Point)}</li>
 * </ul>
 * <p>
 * The tube axis runs along the Z-axis from the origin with radius 5.
 * Test points lie on the lateral surface (distance from axis = 5).
 * The normal at each point must be unit length and orthogonal to the axis direction.
 * </p>
 */
class TubeTests {

   /** Default constructor to satisfy JavaDoc generator */
   TubeTests() { /* to satisfy JavaDoc generator */ }

   /** Axis direction of the test tube: along the positive Z-axis */
   private static final Vector AXIS_DIR  = new Vector(0, 0, 1);
   /** Axis head of the test tube: origin (0,0,0) */
   private static final Point  AXIS_HEAD = new Point(0, 0, 0);
   /** Radius of the test tube */
   private static final double RADIUS    = 5d;

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong normal */
   private static final String ERROR_NORMAL = "ERROR: wrong tube normal";

   /**
    * Test method for {@link Tube#getNormal(Point)}.
    * Verifies unit length and orthogonality to the axis direction.
    */
   @Test
   void testGetNormal() {
      Tube tube = new Tube(RADIUS, new Ray(AXIS_HEAD, AXIS_DIR));

      // ============ Equivalence Partitions Tests ==============

      // EP01: point on the tube surface in front of (same side as) the axis ray
      //   point = (3,4,2): t = (3,4,2)·(0,0,1) = 2 > 0
      //   projection = (0,0,2), normal direction = (3,4,0)/5
      Vector n1 = tube.getNormal(new Point(3, 4, 2));
      assertEquals(1d, n1.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n1.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);

      // A tube is infinite in both directions along its axis, so points whose
      // projection on the axis is negative are still valid surface points.

      // EP02: point on the tube surface behind the axis ray (negative projection)
      //   point = (3,4,-2): t = (3,4,-2)·(0,0,1) = -2 < 0
      //   projection = (0,0,-2), normal direction = (3,4,0)/5
      Vector n2 = tube.getNormal(new Point(3, 4, -2));
      assertEquals(1d, n2.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n2.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);

      // =============== Boundary Values Tests ==================

      // BV01: point on the tube surface level with the axis head (t = 0)
      //   point = (3,4,0): t = (3,4,0)·(0,0,1) = 0  → projection = head = (0,0,0)
      //   normal direction = (3,4,0)/5
      Vector n3 = tube.getNormal(new Point(3, 4, 0));
      assertEquals(1d, n3.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n3.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);
   }
}
