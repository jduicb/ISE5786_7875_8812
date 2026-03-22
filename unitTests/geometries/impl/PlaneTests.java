package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for class {@link Plane}.
 * The tests verify:
 * <ul>
 * <li>{@link Plane#Plane(Point, Point, Point)}</li>
 * <li>{@link Plane#Plane(Point, Vector)}</li>
 * <li>{@link Plane#getNormal(Point)}</li>
 * </ul>
 */
class PlaneTests {

   /** Default constructor to satisfy JavaDoc generator */
   PlaneTests() { /* to satisfy JavaDoc generator */ }

   /** Point on X-axis: (1,0,0) — used as first construction point and reference point _q */
   private static final Point POINT_X        = new Point(1, 0, 0);
   /** Point on Y-axis: (0,1,0) */
   private static final Point POINT_Y        = new Point(0, 1, 0);
   /** Point on Z-axis: (0,0,1) */
   private static final Point POINT_Z        = new Point(0, 0, 1);
   /** Origin: (0,0,0) — used to form collinear triple with x-axis points */
   private static final Point ORIGIN         = new Point(0, 0, 0);
   /** A second x-axis point: (2,0,0) — used for collinear test */
   private static final Point POINT_2X       = new Point(2, 0, 0);
   /** A point on the plane x+y+z=1 that is NOT the reference point (1,0,0) */
   private static final Point POINT_ON_PLANE = new Point(0, 0.5, 0.5);

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong plane construction */
   private static final String ERROR_CONSTRUCT = "ERROR: wrong plane construction";
   /** Error message for wrong normal */
   private static final String ERROR_NORMAL    = "ERROR: wrong plane normal";

   /**
    * Test method for {@link Plane#Plane(Point, Point, Point)}.
    * Verifies correct and incorrect plane constructions.
    */
   @Test
   void testConstructor3Points() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: three distinct non-collinear points → valid plane, no exception
      assertDoesNotThrow(() -> new Plane(POINT_X, POINT_Y, POINT_Z), ERROR_CONSTRUCT);

      // =============== Boundary Values Tests ==================

      // BV01: first and second points coincide → exception
      assertThrows(IllegalArgumentException.class,
                   () -> new Plane(POINT_X, POINT_X, POINT_Z), ERROR_CONSTRUCT);

      // BV02: first and third points coincide → exception
      assertThrows(IllegalArgumentException.class,
                   () -> new Plane(POINT_X, POINT_Y, POINT_X), ERROR_CONSTRUCT);

      // BV03: second and third points coincide → exception
      assertThrows(IllegalArgumentException.class,
                   () -> new Plane(POINT_X, POINT_Y, POINT_Y), ERROR_CONSTRUCT);

      // BV04: all three points coincide → exception
      assertThrows(IllegalArgumentException.class,
                   () -> new Plane(POINT_X, POINT_X, POINT_X), ERROR_CONSTRUCT);

      // BV05: all three points are collinear → exception
      assertThrows(IllegalArgumentException.class,
                   () -> new Plane(ORIGIN, POINT_X, POINT_2X), ERROR_CONSTRUCT);
   }

   /**
    * Test method for {@link Plane#Plane(Point, Vector)}.
    * Verifies that the stored normal is unit length even when the input is not.
    */
   @Test
   void testConstructorPointVector() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: plane from point and non-unit normal → getNormal returns a unit vector
      Plane plane = new Plane(POINT_X, new Vector(0, 3, 4));
      assertEquals(1d, plane.getNormal(POINT_X).length(), DELTA, ERROR_NORMAL);
   }

   /**
    * Test method for {@link Plane#getNormal(Point)}.
    * Verifies the returned normal is unit length and orthogonal to the plane's in-plane edges.
    */
   @Test
   void testGetNormal() {
      Plane plane  = new Plane(POINT_X, POINT_Y, POINT_Z);
      Vector edge1 = POINT_Y.subtract(POINT_X);   // (-1, 1, 0)
      Vector edge2 = POINT_Z.subtract(POINT_Y);   // (0, -1, 1)

      // ============ Equivalence Partitions Tests ==============

      // EP01: normal at a point on the plane that is not the reference point _q
      Vector n1 = plane.getNormal(POINT_ON_PLANE);
      assertEquals(1d, n1.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n1.dotProduct(edge1), DELTA, ERROR_NORMAL);
      assertEquals(0d, n1.dotProduct(edge2), DELTA, ERROR_NORMAL);

      // =============== Boundary Values Tests ==================

      // BV01: normal at the reference point _q (first constructor point = POINT_X)
      Vector n2 = plane.getNormal(POINT_X);
      assertEquals(1d, n2.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n2.dotProduct(edge1), DELTA, ERROR_NORMAL);
      assertEquals(0d, n2.dotProduct(edge2), DELTA, ERROR_NORMAL);
   }
}
