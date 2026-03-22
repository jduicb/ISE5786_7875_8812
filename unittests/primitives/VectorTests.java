package primitives;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for class {@link Vector}.
 * The tests verify:
 * <ul>
 * <li>{@link Vector#Vector(double, double, double)} — zero-vector rejection</li>
 * <li>{@link Vector#add(Vector)}</li>
 * <li>{@link Vector#subtract(Point)} used as vector subtraction</li>
 * <li>{@link Vector#scale(double)}</li>
 * <li>{@link Vector#dotProduct(Vector)}</li>
 * <li>{@link Vector#crossProduct(Vector)}</li>
 * <li>{@link Vector#lengthSquared()}</li>
 * <li>{@link Vector#length()}</li>
 * <li>{@link Vector#normalize()}</li>
 * </ul>
 */
class VectorTests {

   /** Default constructor to satisfy JavaDoc generator */
   VectorTests() { /* to satisfy JavaDoc generator */ }

   /** General test vector (1,2,3) */
   private static final Vector V1      = new Vector(1, 2, 3);
   /** General test vector (2,3,4) */
   private static final Vector V2      = new Vector(2, 3, 4);
   /** Opposite of V1: (-1,-2,-3) */
   private static final Vector V1_NEG  = new Vector(-1, -2, -3);
   /** Pythagorean-triple vector (3,4,0): length = 5 */
   private static final Vector V_345   = new Vector(3, 4, 0);
   /** Unit X-axis vector */
   private static final Vector V_X     = new Vector(1, 0, 0);
   /** Unit Y-axis vector */
   private static final Vector V_Y     = new Vector(0, 1, 0);

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong vector result */
   private static final String ERROR_VECTOR    = "ERROR: wrong vector result";
   /** Error message for wrong scalar result */
   private static final String ERROR_SCALAR    = "ERROR: wrong scalar result";
   /** Error message when an exception should have been thrown */
   private static final String ERROR_EXCEPTION = "ERROR: exception should have been thrown";

   /**
    * Test method for {@link Vector#Vector(double, double, double)}.
    * Verifies that valid vectors are created successfully and that a zero vector throws.
    */
   @Test
   void testConstructor() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: valid non-zero vector construction must not throw
      assertDoesNotThrow(() -> new Vector(1, 2, 3), ERROR_EXCEPTION);

      // =============== Boundary Values Tests ==================

      // BV01: zero vector must not be created → exception
      assertThrows(IllegalArgumentException.class, () -> new Vector(0, 0, 0), ERROR_EXCEPTION);
   }

   /**
    * Test method for {@link Vector#add(Vector)}.
    */
   @Test
   void add() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: sum of two non-opposite vectors
      assertEquals(new Vector(3, 5, 7), V1.add(V2), ERROR_VECTOR);

      // =============== Boundary Values Tests ==================

      // BV01: adding opposite vectors → zero vector → exception
      assertThrows(IllegalArgumentException.class, () -> V1.add(V1_NEG), ERROR_EXCEPTION);
   }

   /**
    * Test method for {@link Vector#subtract(Point)} used as vector subtraction.
    */
   @Test
   void subtract() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: subtract V1 from V2 → (1,1,1)
      assertEquals(new Vector(1, 1, 1), V2.subtract(V1), ERROR_VECTOR);

      // =============== Boundary Values Tests ==================

      // BV01: subtract a vector from itself → zero vector → exception
      assertThrows(IllegalArgumentException.class, () -> V1.subtract(V1), ERROR_EXCEPTION);
   }

   /**
    * Test method for {@link Vector#scale(double)}.
    */
   @Test
   void scale() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: scale by a positive scalar
      assertEquals(new Vector(3, 6, 9), V1.scale(3), ERROR_VECTOR);

      // EP02: scale by a negative scalar
      assertEquals(V1_NEG, V1.scale(-1), ERROR_VECTOR);

      // =============== Boundary Values Tests ==================

      // BV01: scale by zero → zero vector → exception
      assertThrows(IllegalArgumentException.class, () -> V1.scale(0), ERROR_EXCEPTION);
   }

   /**
    * Test method for {@link Vector#dotProduct(Vector)}.
    */
   @Test
   void dotProduct() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: orthogonal vectors → dot product = 0
      assertEquals(0d, V_X.dotProduct(V_Y), DELTA, ERROR_SCALAR);

      // EP02: general vectors → 1*2 + 2*3 + 3*4 = 20
      assertEquals(20d, V1.dotProduct(V2), DELTA, ERROR_SCALAR);

      // =============== Boundary Values Tests ==================

      // BV01: dot product of a vector with itself equals its length squared
      assertEquals(V_345.lengthSquared(), V_345.dotProduct(V_345), DELTA, ERROR_SCALAR);
   }

   /**
    * Test method for {@link Vector#crossProduct(Vector)}.
    */
   @Test
   void crossProduct() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: X × Y = Z
      assertEquals(new Vector(0, 0, 1), V_X.crossProduct(V_Y), ERROR_VECTOR);

      // EP02: result is orthogonal to both operands
      Vector result = V1.crossProduct(V2);
      assertEquals(0d, result.dotProduct(V1), DELTA, ERROR_SCALAR);
      assertEquals(0d, result.dotProduct(V2), DELTA, ERROR_SCALAR);

      // =============== Boundary Values Tests ==================

      // BV01: cross product of parallel vectors → zero vector → exception
      assertThrows(IllegalArgumentException.class,
                   () -> V_X.crossProduct(new Vector(2, 0, 0)), ERROR_EXCEPTION);
   }

   /**
    * Test method for {@link Vector#lengthSquared()}.
    */
   @Test
   void lengthSquared() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: (3,4,0) → 3²+4²+0² = 25
      assertEquals(25d, V_345.lengthSquared(), DELTA, ERROR_SCALAR);

      // =============== Boundary Values Tests ==================

      // BV01: unit vector has length squared = 1
      assertEquals(1d, V_X.lengthSquared(), DELTA, ERROR_SCALAR);
   }

   /**
    * Test method for {@link Vector#length()}.
    */
   @Test
   void length() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: (3,4,0) → length = 5 (Pythagorean triple)
      assertEquals(5d, V_345.length(), DELTA, ERROR_SCALAR);

      // =============== Boundary Values Tests ==================

      // BV01: unit vector has length = 1
      assertEquals(1d, V_X.length(), DELTA, ERROR_SCALAR);
   }

   /**
    * Test method for {@link Vector#normalize()}.
    */
   @Test
   void normalize() {
      // ============ Equivalence Partitions Tests ==============

      // EP01: normalized vector is a unit vector
      assertEquals(1d, V_345.normalize().length(), DELTA, ERROR_SCALAR);

      // EP02: normalized vector is parallel to original (dot product = original length)
      assertEquals(V_345.length(), V_345.normalize().dotProduct(V_345), DELTA, ERROR_SCALAR);

      // =============== Boundary Values Tests ==================

      // BV01: normalizing an already-unit vector yields a unit vector
      assertEquals(1d, V_X.normalize().length(), DELTA, ERROR_SCALAR);
   }
}
