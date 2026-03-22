package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for class {@link Triangle}.
 * The tests verify:
 * <ul>
 * <li>{@link Triangle#getNormal(Point)} (inherited from {@link Polygon})</li>
 * </ul>
 */
class TriangleTests {

   /** Default constructor to satisfy JavaDoc generator */
   TriangleTests() { /* to satisfy JavaDoc generator */ }

   /** First vertex: (1,0,0) */
   private static final Point P1 = new Point(1, 0, 0);
   /** Second vertex: (0,1,0) */
   private static final Point P2 = new Point(0, 1, 0);
   /** Third vertex: (0,0,1) */
   private static final Point P3 = new Point(0, 0, 1);

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong normal */
   private static final String ERROR_NORMAL = "ERROR: wrong triangle normal";

   /**
    * Test method for {@link Triangle#getNormal(Point)}.
    * Verifies the normal is unit length and orthogonal to the triangle's edges.
    */
   @Test
   void testGetNormal() {
      Triangle triangle = new Triangle(P1, P2, P3);
      Vector   edge1    = P2.subtract(P1);   // (-1, 1, 0)
      Vector   edge2    = P3.subtract(P2);   // (0, -1, 1)

      // ============ Equivalence Partitions Tests ==============

      // EP01: normal at a point inside the triangle (centroid approximation)
      Point  centroid = new Point(1d / 3, 1d / 3, 1d / 3);
      Vector n        = triangle.getNormal(centroid);

      // Ensure unit length
      assertEquals(1d, n.length(), DELTA, ERROR_NORMAL);

      // Ensure orthogonal to both edges
      assertEquals(0d, n.dotProduct(edge1), DELTA, ERROR_NORMAL);
      assertEquals(0d, n.dotProduct(edge2), DELTA, ERROR_NORMAL);
   }
}
