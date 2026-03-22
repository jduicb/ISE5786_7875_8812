package primitives;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for class {@link Point}.
 * The tests verify:
 * <ul>
 * <li>{@link Point#subtract(Point)}</li>
 * <li>{@link Point#add(Vector)}</li>
 * <li>{@link Point#distanceSquared(Point)}</li>
 * <li>{@link Point#distance(Point)}</li>
 * </ul>
 */
class PointTests {

   /** Default constructor to satisfy JavaDoc generator */
   PointTests() { /* to satisfy JavaDoc generator */ }

   /** First test point (1,2,3) */
   private static final Point P1 = new Point(1, 2, 3);
   /** Second test point (4,6,3): offset (3,4,0) from P1, Euclidean distance = 5 */
   private static final Point P2 = new Point(4, 6, 3);

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong subtract result */
   private static final String ERROR_SUBTRACT = "ERROR: wrong subtract result";
   /** Error message for wrong add result */
   private static final String ERROR_ADD      = "ERROR: wrong add result";
   /** Error message for wrong distanceSquared result */
   private static final String ERROR_DIST_SQ  = "ERROR: wrong distanceSquared result";
   /** Error message for wrong distance result */
   private static final String ERROR_DIST     = "ERROR: wrong distance result";

   /**
    * Test method for {@link Point#subtract(Point)}.
    */
   @Test
   void subtract() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: subtract two distinct points → correct vector (3,4,0)
      assertEquals(new Vector(3, 4, 0), P2.subtract(P1), ERROR_SUBTRACT);

      // =============== Boundary Values Tests ==================

      // BV01: subtract a point from itself → zero vector → exception
      assertThrows(IllegalArgumentException.class, () -> P1.subtract(P1), ERROR_SUBTRACT);
   }

   /**
    * Test method for {@link Point#add(Vector)}.
    */
   @Test
   void add() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: add vector to point → correct resulting point
      assertEquals(P2, P1.add(new Vector(3, 4, 0)), ERROR_ADD);

      // =============== Boundary Values Tests ==================

      // BV01: add vector to the origin point → correct resulting point
      assertEquals(new Point(1, 2, 3), Point.ZERO.add(new Vector(1, 2, 3)), ERROR_ADD);
   }

   /**
    * Test method for {@link Point#distanceSquared(Point)}.
    */
   @Test
   void distanceSquared() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: squared distance between two distinct points (3²+4²+0² = 25)
      assertEquals(25d, P1.distanceSquared(P2), DELTA, ERROR_DIST_SQ);

      // =============== Boundary Values Tests ==================

      // BV01: squared distance from a point to itself is zero
      assertEquals(0d, P1.distanceSquared(P1), DELTA, ERROR_DIST_SQ);
   }

   /**
    * Test method for {@link Point#distance(Point)}.
    */
   @Test
   void distance() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: distance between two distinct points (3-4-5 Pythagorean triple → 5)
      assertEquals(5d, P1.distance(P2), DELTA, ERROR_DIST);

      // =============== Boundary Values Tests ==================

      // BV01: distance from a point to itself is zero
      assertEquals(0d, P1.distance(P1), DELTA, ERROR_DIST);
   }
}
