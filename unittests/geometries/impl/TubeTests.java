package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import java.util.List;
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
   private static final Point  AXIS_HEAD = new Point(1, 2, 3);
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
      Vector n1 = tube.getNormal(new Point(4, 6, 5));
      assertEquals(1d, n1.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n1.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);

      // Tube is infinite along its axis, so negative projection is still valid.

      // EP02: point on the tube surface behind the axis ray (negative projection)
      //   point = (3,4,-2): t = (3,4,-2)·(0,0,1) = -2 < 0
      //   projection = (0,0,-2), normal direction = (3,4,0)/5
      Vector n2 = tube.getNormal(new Point(4, 6, 1));
      assertEquals(1d, n2.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n2.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);

      // =============== Boundary Values Tests ==================

      // BV01: point on the tube surface level with the axis head (t = 0)
      //   point = (3,4,0): t = (3,4,0)·(0,0,1) = 0  → projection = head = (0,0,0)
      //   normal direction = (3,4,0)/5
      Vector n3 = tube.getNormal(new Point(4, 6, 3));
      assertEquals(1d, n3.length(), DELTA, ERROR_NORMAL);
      assertEquals(0d, n3.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);
   }
   /**
    * Test method for {@link geometries.impl.Tube#findIntersections(primitives.Ray)}.
    */
   @Test
   void testFindIntersections() {
      // A simple tube along the Z-axis with radius 1, starting at the origin
      Tube tube = new Tube(1d, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));

      // ============ Equivalence Partitions Tests ==============

      // EP01: Ray's line is outside the tube (0 points)
      Ray rayOutside = new Ray(new Point(2, 2, 0), new Vector(1, 1, 0));
      assertNull(tube.findIntersections(rayOutside), "Ray outside the tube should return null");

      // EP02: Ray starts outside and crosses the tube (2 points)
      Ray rayCrosses = new Ray(new Point(-2, 0, 0), new Vector(1, 0, 0));
      List<Point> resultCrosses = tube.findIntersections(rayCrosses);
      assertNotNull(resultCrosses, "Ray crosses tube, should return points");
      assertEquals(2, resultCrosses.size(), "Wrong number of points");
      // Sort to ensure order doesn't fail the test
      if (resultCrosses.get(0).distance(new Point(-2,0,0)) > resultCrosses.get(1).distance(new Point(-2,0,0))) {
         resultCrosses = List.of(resultCrosses.get(1), resultCrosses.get(0));
      }
      assertEquals(List.of(new Point(-1, 0, 0), new Point(1, 0, 0)), resultCrosses, "Ray crosses tube");

      // EP03: Ray starts inside and crosses the tube (1 point)
      Ray rayInside = new Ray(new Point(0.5, 0, 0), new Vector(1, 0, 0));
      List<Point> resultInside = tube.findIntersections(rayInside);
      assertNotNull(resultInside, "Ray starts inside tube, should return point");
      assertEquals(1, resultInside.size(), "Wrong number of points");
      assertEquals(List.of(new Point(1, 0, 0)), resultInside, "Ray starts inside tube");

      // EP04: Ray starts after the tube (0 points)
      Ray rayAfter = new Ray(new Point(2, 0, 0), new Vector(1, 0, 0));
      assertNull(tube.findIntersections(rayAfter), "Ray starts after tube should return null");
      // =============== Boundary Values Tests ==================

      // **** Group 1: Ray is parallel to the Tube's axis (Angle = 0 or 180)
      // BV01: Ray is parallel and strictly inside the tube (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(0.5, 0.5, 0), new Vector(0, 0, 1))),
              "Parallel ray inside should return null");

      // BV02: Ray is parallel and strictly outside the tube (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(2, 0, 0), new Vector(0, 0, 1))),
              "Parallel ray outside should return null");

      // BV03: Ray is parallel and exactly on the tube's surface (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(1, 0, 0), new Vector(0, 0, 1))),
              "Parallel ray on surface should return null");

      // BV04: Ray is parallel and exactly on the tube's center axis (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1))),
              "Parallel ray on axis should return null");


      // **** Group 2: Ray is orthogonal (90 degrees) to the Tube's axis
      // BV11: Orthogonal ray starts outside and crosses the axis (2 points)
      List<Point> resOrthogonalCross = tube.findIntersections(new Ray(new Point(-2, 0, 5), new Vector(1, 0, 0)));
      assertEquals(2, resOrthogonalCross.size(), "Wrong number of points");
      if (resOrthogonalCross.get(0).distance(new Point(-2,0,5)) > resOrthogonalCross.get(1).distance(new Point(-2,0,5))) {
         resOrthogonalCross = List.of(resOrthogonalCross.get(1), resOrthogonalCross.get(0));
      }
      assertEquals(List.of(new Point(-1, 0, 5), new Point(1, 0, 5)), resOrthogonalCross, "Orthogonal ray crossing axis");

      // BV12: Orthogonal ray starts inside and crosses the surface (1 point)
      List<Point> resOrthogonalInside = tube.findIntersections(new Ray(new Point(0, 0, 5), new Vector(1, 0, 0)));
      assertEquals(1, resOrthogonalInside.size(), "Wrong number of points");
      assertEquals(List.of(new Point(1, 0, 5)), resOrthogonalInside, "Orthogonal ray starting inside");

      // BV13: Orthogonal ray starts exactly on the surface and goes inside (1 point)
      List<Point> resOrthogonalOnSurfaceIn = tube.findIntersections(new Ray(new Point(-1, 0, 5), new Vector(1, 0, 0)));
      assertEquals(1, resOrthogonalOnSurfaceIn.size(), "Wrong number of points");
      assertEquals(List.of(new Point(1, 0, 5)), resOrthogonalOnSurfaceIn, "Orthogonal ray starting on surface going in");

      // BV14: Orthogonal ray starts exactly on the surface and goes outside (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(1, 0, 5), new Vector(1, 0, 0))),
              "Orthogonal ray starting on surface going out");

      // BV15: Orthogonal ray misses the tube completely (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(2, 2, 5), new Vector(1, 0, 0))),
              "Orthogonal ray missing tube");
      // **** Group 3: Ray is tangent to the Tube (Now returning null per Cylinder rules)
      // BV21: Tangent ray (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(1, -2, 0), new Vector(0, 1, 0))),
              "Tangent ray should now return null");

      // BV22: Tangent ray starting exactly at the tangent point (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(1, 0, 0), new Vector(0, 1, 0))),
              "Tangent ray starting at point should return null");

      // BV23: Tangent ray starting after the tangent point (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(1, 2, 0), new Vector(0, 1, 0))),
              "Tangent ray starting after point should return null");

      // **** Group 4: Ray starts exactly on the Tube's central axis
      // BV31: Ray starts on axis and goes orthogonal (1 point)
      List<Point> resAxisOrthogonal = tube.findIntersections(new Ray(new Point(0, 0, 2), new Vector(1, 0, 0)));
      assertNotNull(resAxisOrthogonal, "Ray starting on axis should return a point");
      assertEquals(1, resAxisOrthogonal.size(), "Wrong number of points");
      assertEquals(List.of(new Point(1, 0, 2)), resAxisOrthogonal, "Ray starting on axis going orthogonal");

      // BV32: Ray starts on axis and goes outwards at a sharp angle (1 point)
      List<Point> resAxisAngle = tube.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 0, 1)));
      assertNotNull(resAxisAngle, "Ray starting on axis at angle should return a point");
      assertEquals(1, resAxisAngle.size(), "Wrong number of points");
      assertEquals(List.of(new Point(1, 0, 1)), resAxisAngle, "Ray starting on axis going at angle");


      // **** Group 5: Ray crosses the axis (but is not orthogonal)
      // BV41: Ray starts outside, crosses axis at an angle (2 points)
      List<Point> resCrossAxisAngle = tube.findIntersections(new Ray(new Point(-2, 0, -2), new Vector(1, 0, 1)));
      assertNotNull(resCrossAxisAngle, "Ray crossing axis at angle should return points");
      assertEquals(2, resCrossAxisAngle.size(), "Wrong number of points");
      if (resCrossAxisAngle.get(0).distance(new Point(-2,0,-2)) > resCrossAxisAngle.get(1).distance(new Point(-2,0,-2))) {
         resCrossAxisAngle = List.of(resCrossAxisAngle.get(1), resCrossAxisAngle.get(0));
      }
      assertEquals(List.of(new Point(-1, 0, -1), new Point(1, 0, 1)), resCrossAxisAngle, "Ray crossing axis at angle");
      // **** Group 6: Symmetry - Rays along the Y-axis (instead of X)
      // BV51: Orthogonal ray crossing from the -Y side (2 points)
      List<Point> resOrthogonalY = tube.findIntersections(new Ray(new Point(0, -2, 3), new Vector(0, 1, 0)));
      assertEquals(2, resOrthogonalY.size(), "Wrong number of points");
      if (resOrthogonalY.get(0).distance(new Point(0,-2,3)) > resOrthogonalY.get(1).distance(new Point(0,-2,3))) {
         resOrthogonalY = List.of(resOrthogonalY.get(1), resOrthogonalY.get(0));
      }
      assertEquals(List.of(new Point(0, -1, 3), new Point(0, 1, 3)), resOrthogonalY, "Orthogonal Y crossing");

      // BV52: Orthogonal Y starts inside (1 point)
      assertEquals(List.of(new Point(0, 1, 3)),
              tube.findIntersections(new Ray(new Point(0, 0.5, 3), new Vector(0, 1, 0))), "Orthogonal Y inside");

      // BV53: Orthogonal Y starts on surface going in (1 point)
      assertEquals(List.of(new Point(0, 1, 3)),
              tube.findIntersections(new Ray(new Point(0, -1, 3), new Vector(0, 1, 0))), "Orthogonal Y surface in");

      // BV54: Orthogonal Y starts on surface going out (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(0, 1, 3), new Vector(0, 1, 0))), "Orthogonal Y surface out");

      // BV55: Orthogonal Y misses completely (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(2, -2, 3), new Vector(0, 1, 0))), "Orthogonal Y misses");


      // **** Group 7: Negative Direction Vectors (shooting backwards)
      // BV61: Orthogonal crossing backwards along -X (2 points)
      List<Point> resNegX = tube.findIntersections(new Ray(new Point(2, 0, 1), new Vector(-1, 0, 0)));
      assertEquals(2, resNegX.size(), "Wrong number of points");
      if (resNegX.get(0).distance(new Point(2,0,1)) > resNegX.get(1).distance(new Point(2,0,1))) {
         resNegX = List.of(resNegX.get(1), resNegX.get(0));
      }
      assertEquals(List.of(new Point(1, 0, 1), new Point(-1, 0, 1)), resNegX, "Negative X crossing");

      // BV62: Angled ray shooting backwards into tube (2 points)
      List<Point> resNegAngle = tube.findIntersections(new Ray(new Point(2, 0, 2), new Vector(-1, 0, -1)));
      assertEquals(2, resNegAngle.size(), "Wrong number of points");
      if (resNegAngle.get(0).distance(new Point(2,0,2)) > resNegAngle.get(1).distance(new Point(2,0,2))) {
         resNegAngle = List.of(resNegAngle.get(1), resNegAngle.get(0));
      }
      assertEquals(List.of(new Point(1, 0, 1), new Point(-1, 0, -1)), resNegAngle, "Negative angle crossing");

      // BV63: Starts inside, shoots backwards -X (1 point)
      assertEquals(List.of(new Point(-1, 0, 1)),
              tube.findIntersections(new Ray(new Point(0.5, 0, 1), new Vector(-1, 0, 0))), "Negative X inside");


      // **** Group 8: Tangent Variations (Updated to match Cylinder 'no-tangency' rule)
      // BV71: Tangent along the top (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(-2, 1, 5), new Vector(1, 0, 0))),
              "Tangent ray should return null");

      // BV72: Tangent along top, starts at point (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(0, 1, 5), new Vector(1, 0, 0))),
              "Tangent ray at point should return null");

      // BV73: Tangent along top, starts after (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(2, 1, 5), new Vector(1, 0, 0))),
              "Tangent ray after point should return null");
      // **** Group 9: Angled Misses (Testing the Discriminant < 0 branch thoroughly)
      // BV81: Ray is angled, passes above the tube (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(-2, 2, 0), new Vector(1, 0, 1))), "Angled miss above");

      // BV82: Ray is angled, passes below the tube (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(-2, -2, 0), new Vector(1, 0, 1))), "Angled miss below");

      // BV83: Ray is angled, passes to the right of the tube (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(2, -2, 0), new Vector(0, 1, 1))), "Angled miss right");


      // **** Group 10: Special Edge Cases (Parallel offsets)
      // BV91: Ray is parallel but pointing strictly backwards (-Z direction) outside (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(2, 0, 5), new Vector(0, 0, -1))), "Parallel backwards outside");

      // BV92: Ray is parallel backwards inside (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(0.5, 0, 5), new Vector(0, 0, -1))), "Parallel backwards inside");

      // BV93: Ray is exactly on the axis pointing backwards (0 points)
      assertNull(tube.findIntersections(new Ray(new Point(0, 0, 5), new Vector(0, 0, -1))), "Axis backwards");
   }

   /** Tests maxDistance filtering for tube intersections. */
   @Test
   void testMaxDistance() {
      Tube tube = new Tube(1d, new Ray(Point.ZERO, Vector.AXIS_Z));
      Ray ray = new Ray(new Point(-2, 0, 0), Vector.AXIS_X);

      assertNull(tube.calcIntersections(ray, 0.5), "Tube hit beyond maxDistance should be ignored");

      var result = tube.calcIntersections(ray, 1d);
      assertNotNull(result, "Tube hit exactly at maxDistance should be included");
      assertEquals(1, result.size(), "Wrong number of points");
      assertEquals(new Point(-1, 0, 0), result.get(0).point, "Wrong point");

      result = tube.calcIntersections(ray, 3d);
      assertNotNull(result, "Tube hits within maxDistance should be included");
      assertEquals(2, result.size(), "Wrong number of points");
      assertEquals(List.of(new Point(-1, 0, 0), new Point(1, 0, 0)),
              result.stream().map(hit -> hit.point).toList(), "Wrong points");
   }
}
