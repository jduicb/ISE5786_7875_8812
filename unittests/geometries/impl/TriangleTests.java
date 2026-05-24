package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Triangle}.
 * Tests {@link Triangle#getNormal(Point)} (inherited from {@link Polygon})
 * and {@link Triangle#findIntersections(Ray)}.
 */
class TriangleTests {

   /** Default constructor to satisfy JavaDoc generator */
   TriangleTests() { /* to satisfy JavaDoc generator */ }

   /** First vertex (getNormal test): (1,0,0) */
   private static final Point P1 = new Point(1, 0, 0);
   /** Second vertex (getNormal test): (0,1,0) */
   private static final Point P2 = new Point(0, 1, 0);
   /** Third vertex (getNormal test): (0,0,1) */
   private static final Point P3 = new Point(0, 0, 1);

   /** Triangle for intersection tests: T1(1,1,0), T2(-1,1,0), T3(0,-1,0) in plane z=0 */
   private static final Triangle T_INT = new Triangle(
         new Point(1, 1, 0), new Point(-1, 1, 0), new Point(0, -1, 0));

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong normal */
   private static final String ERROR_NORMAL = "ERROR: wrong triangle normal";
   /** Error message for wrong number of intersections */
   private static final String ERROR_COUNT  = "ERROR: wrong number of intersection points";
   /** Error message for wrong intersection point */
   private static final String ERROR_POINT  = "ERROR: wrong intersection point";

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

   /**
    * Tests {@link Triangle#findIntersections(Ray)}.
    * The first 9 cases cover the same plane-intersection scenarios as PlaneTests.
    * The last 6 cases are triangle-specific: inside, outside against edge/vertex, on boundary.
    */
   @Test
   void testFindIntersections() {
      List<Point> result;

      // ============ Plane-inheritance tests (9 cases) ==============
      // Triangle intersection is two-phase: plane hit first, inside/outside check second.

      // EP01: general-angle ray hits the plane at a point inside the triangle — 1 intersection
      // Ray head(1,0.5,1) dir(-1,0,-1)/√2 → hits z=0 at (0,0.5,0) which is inside T
      result = T_INT.findIntersections(
            new Ray(new Point(1, 0.5, 1), new Vector(-1, 0, -1)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(0, 0.5, 0), result.get(0), ERROR_POINT);

      // EP02: general-angle ray, plane z=0 is behind the origin — 0 intersections
      // head(0,0.5,-1) dir=(1,0,-1)/√2 → t = -√2 < 0
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 0.5, -1), new Vector(1, 0, -1))), ERROR_COUNT);

      // BV11: ray parallel to plane z=0, origin lies IN the plane — 0 intersections
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 0.5, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV12: ray parallel to plane z=0, origin NOT in the plane — 0 intersections
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 0.5, 1), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV21: ray orthogonal to plane z=0, origin before the plane — 1 intersection (inside T)
      // head(0.2,0.2,2) dir=(0,0,-1) → hits at (0.2,0.2,0) which is inside T
      result = T_INT.findIntersections(
            new Ray(new Point(0.2, 0.2, 2), new Vector(0, 0, -1)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(0.2, 0.2, 0), result.get(0), ERROR_POINT);

      // BV22: ray orthogonal to plane, origin ON the plane (t = 0 excluded) — 0 intersections
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 0.5, 0), new Vector(0, 0, -1))), ERROR_COUNT);

      // BV23: ray orthogonal to plane, origin after the plane — 0 intersections
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 0.5, -1), new Vector(0, 0, -1))), ERROR_COUNT);

      // BV31: origin ON the plane, ray neither parallel nor orthogonal — 0 intersections (t=0)
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 0.5, 0), new Vector(1, 0, -1))), ERROR_COUNT);

      // BV41: origin exactly at reference point Q = T1 = (1,1,0) — 0 intersections (t=0)
      assertNull(T_INT.findIntersections(
            new Ray(new Point(1, 1, 0), new Vector(1, 0, -1))), ERROR_COUNT);

      // ============ Triangle-specific tests (6 cases) ==============

      // EP01: ray hits plane at a point strictly inside the triangle — 1 intersection
      result = T_INT.findIntersections(
            new Ray(new Point(0, 0.5, 2), new Vector(0, 0, -1)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(0, 0.5, 0), result.get(0), ERROR_POINT);

      // EP02: ray hits plane outside the triangle, against an edge — 0 intersections
      // hits at (0,2,0): y=2 > 1, outside edge T1T2
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 2, 2), new Vector(0, 0, -1))), ERROR_COUNT);

      // EP03: ray hits plane outside the triangle, against a vertex — 0 intersections
      // hits at (1.5,1.5,0): outside near vertex T1(1,1,0)
      assertNull(T_INT.findIntersections(
            new Ray(new Point(1.5, 1.5, 2), new Vector(0, 0, -1))), ERROR_COUNT);

      // BV01: ray hits plane exactly on an edge — 0 intersections (edge excluded)
      // midpoint of T1T2: (0,1,0)
      assertNull(T_INT.findIntersections(
            new Ray(new Point(0, 1, 2), new Vector(0, 0, -1))), ERROR_COUNT);

      // BV02: ray hits plane exactly at a vertex — 0 intersections (vertex excluded)
      // vertex T1 = (1,1,0)
      assertNull(T_INT.findIntersections(
            new Ray(new Point(1, 1, 2), new Vector(0, 0, -1))), ERROR_COUNT);

      // BV03: ray hits plane on the continuation of edge T1T2 beyond T1 — 0 intersections
      // edge T1T2 lies along y=1; point (2,1,0) is on the line y=1 but outside the segment
      assertNull(T_INT.findIntersections(
            new Ray(new Point(2, 1, 2), new Vector(0, 0, -1))), ERROR_COUNT);
   }

   /** Tests maxDistance filtering for Triangle through its Polygon implementation. */
   @Test
   void testMaxDistance() {
      Ray ray = new Ray(new Point(0, 0.5, 2), new Vector(0, 0, -1));

      assertNull(T_INT.calcIntersections(ray, 1.5), ERROR_COUNT);

      var result = T_INT.calcIntersections(ray, 2d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(0, 0.5, 0), result.get(0).point, ERROR_POINT);
   }
}
