package primitives;

import static org.junit.jupiter.api.Assertions.*;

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
    * Test method for {@link Ray#Ray(Point, Vector)}.
    * Verifies that the constructor normalizes the direction vector.
    */
   @Test
   void testConstructor() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: constructor with a non-unit direction → stored direction is unit length
      Ray ray = new Ray(new Point(0, 0, 0), new Vector(0, 3, 4));
      assertEquals(1d, ray.direction().length(), DELTA, ERROR_DIRECTION);

      // =============== Boundary Values Tests ==================

      // BV01: constructor with an already-unit direction → stored direction is unit length
      Ray ray2 = new Ray(new Point(1, 2, 3), new Vector(1, 0, 0));
      assertEquals(1d, ray2.direction().length(), DELTA, ERROR_DIRECTION);
   }
}
