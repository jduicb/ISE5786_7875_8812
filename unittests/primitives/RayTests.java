package primitives;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for class {@link Ray}.
 * The tests verify:
 * <ul>
 * <li>{@link Ray#Ray(Point, Vector)} — direction is normalized on construction</li>
 * </ul>
 */
class RayTests {

   /** Default constructor to satisfy JavaDoc generator */
   RayTests() { /* to satisfy JavaDoc generator */ }

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong ray direction */
   private static final String ERROR_DIRECTION = "ERROR: wrong ray direction length";

   /**
    * Test method for {@link Ray#getPoint(double)}.
    * Verifies point computation for t positive, negative, and zero.
    */
   @Test
   void testGetPoint() {
      Ray ray = new Ray(new Point(1, 2, 3), new Vector(0, 0, 1));

      // getPoint(t) is a pure geometric helper (any real t); intersection code enforces t > 0.

      // ============ Equivalence Partitions Tests ==============

      // EP1: t > 0 — point forward along ray
      assertEquals(new Point(1, 2, 4), ray.getPoint(1),
                   "ERROR: getPoint(t>0) returned wrong point");

      // EP2: t < 0 — point behind ray origin
      assertEquals(new Point(1, 2, 2), ray.getPoint(-1),
                   "ERROR: getPoint(t<0) returned wrong point");

      // =============== Boundary Values Tests ==================

      // BV1: t = 0 — must return ray head
      assertEquals(new Point(1, 2, 3), ray.getPoint(0),
                   "ERROR: getPoint(0) must return ray head");
   }

   /**
    * Test method for {@link Ray#findClosestPoint(List)}.
    */
   @Test
   void testFindClosestPoint() {
      Ray ray = new Ray(new Point(0, 0, 0), new Vector(1, 0, 0));

      // ============ Equivalence Partitions Tests ==============

      // EP01: Closest point is in the middle of the list
      assertEquals(new Point(1, 0, 0),
            ray.findClosestPoint(List.of(new Point(3, 0, 0), new Point(1, 0, 0), new Point(5, 0, 0))),
            "findClosestPoint: middle element should be returned");

      // =============== Boundary Values Tests ==================

      // BV01: null list → return null
      assertNull(ray.findClosestPoint(null),
            "findClosestPoint: null list should return null");

      // BV02: Closest point is the first element
      assertEquals(new Point(1, 0, 0),
            ray.findClosestPoint(List.of(new Point(1, 0, 0), new Point(3, 0, 0), new Point(5, 0, 0))),
            "findClosestPoint: first element should be returned");

      // BV03: Closest point is the last element
      assertEquals(new Point(1, 0, 0),
            ray.findClosestPoint(List.of(new Point(5, 0, 0), new Point(3, 0, 0), new Point(1, 0, 0))),
            "findClosestPoint: last element should be returned");
   }

   /**
    * Test method for {@link Ray#Ray(Point, Vector)}.
    * Verifies that the constructor normalizes the direction vector.
    */
   @Test
   void testConstructor() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: constructor with a non-unit direction → stored direction is unit length
      Ray ray = new Ray(new Point(2, 3, 4), new Vector(0, 3, 4));
      assertEquals(1d, ray.direction().length(), DELTA, ERROR_DIRECTION);

      // =============== Boundary Values Tests ==================

      // BV01: constructor with an already-unit direction → stored direction is unit length
      Ray ray2 = new Ray(new Point(1, 2, 3), new Vector(1, 0, 0));
      assertEquals(1d, ray2.direction().length(), DELTA, ERROR_DIRECTION);
   }
}
