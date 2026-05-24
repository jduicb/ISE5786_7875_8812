package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Sphere}.
 * Tests {@link Sphere#getNormal(Point)} and {@link Sphere#findIntersections(Ray)}.
 */
class SphereTests {

   /** Default constructor to satisfy JavaDoc generator */
   SphereTests() { /* to satisfy JavaDoc generator */ }

   /** Center of the test sphere (getNormal tests) */
      private static final Point CENTER = new Point(0, 0, 1);
   /** Radius of the test sphere (getNormal tests) */
   private static final double RADIUS = 5d;
      /** A point on the sphere surface: (3,4,1), distance from center = 5 */
      private static final Point SURFACE_POINT = new Point(3, 4, 1);

   /** Center of the sphere used in intersection tests */
   private static final Point SPHERE_CENTER = new Point(2, 0, 0);
   /** Radius of the sphere used in intersection tests */
   private static final double SPHERE_RADIUS = 1d;

   /** Delta value for accuracy when comparing double values */
   private static final double DELTA = 1e-6;

   /** Error message for wrong normal */
   private static final String ERROR_NORMAL = "ERROR: wrong sphere normal";
   /** Error message for wrong number of intersections */
   private static final String ERROR_COUNT = "ERROR: wrong number of intersection points";
   /** Error message for wrong intersection point value or order */
   private static final String ERROR_POINTS = "ERROR: wrong intersection point(s)";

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

   /**
    * Tests {@link Sphere#findIntersections(Ray)}: 17 cases (EP01–EP04, BV11–BV42).
    * Sphere: center (2,0,0), radius 1.
    */
   @Test
   void testFindIntersections() {
      Sphere sphere = new Sphere(SPHERE_CENTER, SPHERE_RADIUS);
      List<Point> result;

      // Cases are organized by ray position: outside/inside/center-line/tangent/orthogonal.

      // ============ Equivalence Partitions Tests ==============

      // EP01: ray completely outside sphere — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(2, 1.1, 0), new Vector(0, 0, 1))), ERROR_COUNT);

      // EP02: ray starts before sphere, crosses it (not through center) — 2 intersections, sorted
      result = sphere.findIntersections(
            new Ray(new Point(2, -2, 0), new Vector(0, 1, 0)));
      assertEquals(2, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(2, -1, 0), new Point(2, 1, 0)), result, ERROR_POINTS);

      // EP03: ray starts inside sphere — 1 intersection
      result = sphere.findIntersections(
            new Ray(new Point(2, 0, 0.5), new Vector(0, 0, 1)));
      assertEquals(1, result.size(), ERROR_COUNT);

      // EP04: ray starts after sphere — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(4, 0.5, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // =============== Boundary Values Tests ==================

      // BV11: ray starts on sphere surface, going inward — 1 intersection
      result = sphere.findIntersections(
            new Ray(new Point(3, 0, 0), new Vector(-1, 0, 0)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(1, 0, 0)), result, ERROR_POINTS);

      // BV12: ray starts on sphere surface, going outward (off center-axis) — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(3, 0, 0), new Vector(1, 0, 1))), ERROR_COUNT);

      // BV21: ray through center, starts before sphere — 2 intersections, sorted closer first
      result = sphere.findIntersections(
            new Ray(new Point(-1, 0, 0), new Vector(1, 0, 0)));
      assertEquals(2, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(1, 0, 0), new Point(3, 0, 0)), result, ERROR_POINTS);

      // BV22: ray through center, starts on sphere going inward — 1 intersection
      result = sphere.findIntersections(
            new Ray(new Point(1, 0, 0), new Vector(1, 0, 0)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(3, 0, 0)), result, ERROR_POINTS);

      // BV23: ray through center, starts inside sphere — 1 intersection
      result = sphere.findIntersections(
            new Ray(new Point(1.5, 0, 0), new Vector(1, 0, 0)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(3, 0, 0)), result, ERROR_POINTS);

      // BV24: ray starts exactly at sphere center — 1 intersection
      result = sphere.findIntersections(
            new Ray(new Point(2, 0, 0), new Vector(0, 1, 0)));
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(2, 1, 0)), result, ERROR_POINTS);

      // BV25: ray through center, starts on sphere going outward — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(3, 0, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV26: ray through center, starts after sphere — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(4, 0, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // Tangent rays are excluded in this implementation.

      // BV31: tangent ray, starts before tangent point — 0 intersections (tangent excluded)
      assertNull(sphere.findIntersections(
            new Ray(new Point(-1, 1, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV32: tangent ray, starts exactly at tangent point — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(2, 1, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV33: tangent ray, starts after tangent point — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(4, 1, 0), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV41: ray outside sphere, direction orthogonal to head→center line — 0 intersections
      assertNull(sphere.findIntersections(
            new Ray(new Point(4, 0, 0), new Vector(0, 1, 0))), ERROR_COUNT);

      // BV42: ray inside sphere, direction orthogonal to head→center line — 1 intersection
      result = sphere.findIntersections(
            new Ray(new Point(2, 0.5, 0), new Vector(1, 0, 0)));
      assertEquals(1, result.size(), ERROR_COUNT);
   }

   /** Tests maxDistance filtering for sphere intersections. */
   @Test
   void testMaxDistance() {
      Sphere sphere = new Sphere(new Point(3, 0, 0), 1d);
      Ray ray = new Ray(Point.ZERO, Vector.AXIS_X);

      // Q1: maxDistance before the first intersection - no points
      assertNull(sphere.calcIntersections(ray, 1.5), ERROR_COUNT);

      // Q2: maxDistance exactly on the first intersection - include first point
      var result = sphere.calcIntersections(ray, 2d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(2, 0, 0), result.get(0).point, ERROR_POINTS);

      // Q3: maxDistance between the two intersections - include first point only
      result = sphere.calcIntersections(ray, 3d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(2, 0, 0), result.get(0).point, ERROR_POINTS);

      // Q4: maxDistance exactly on the second intersection - include both points
      result = sphere.calcIntersections(ray, 4d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(2, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(2, 0, 0), new Point(4, 0, 0)),
            result.stream().map(hit -> hit.point).toList(), ERROR_POINTS);

      // Q5: maxDistance after both intersections - include both points
      result = sphere.calcIntersections(ray, 5d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(2, result.size(), ERROR_COUNT);
      assertEquals(List.of(new Point(2, 0, 0), new Point(4, 0, 0)),
            result.stream().map(hit -> hit.point).toList(), ERROR_POINTS);

      // Q6: ray starts at the sphere center - the single exit point is filtered
      Sphere centeredSphere = new Sphere(Point.ZERO, 1d);
      assertNull(centeredSphere.calcIntersections(new Ray(Point.ZERO, Vector.AXIS_X), 0.5), ERROR_COUNT);
      result = centeredSphere.calcIntersections(new Ray(Point.ZERO, Vector.AXIS_X), 1d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(1, 0, 0), result.get(0).point, ERROR_POINTS);
   }
}
