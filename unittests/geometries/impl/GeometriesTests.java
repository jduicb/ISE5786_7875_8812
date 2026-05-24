package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Tests {@link Geometries#findIntersections(Ray)}.
 * Scene used in all tests: Sphere center(1,1,0) r=1, Plane z=0, Triangle T1(1,1,0) T2(0,2,0) T3(2,2,0).
 */
class GeometriesTests {

   /** Default constructor to satisfy JavaDoc generator */
   GeometriesTests() { /* to satisfy JavaDoc generator */ }

   /** Sphere for intersection tests: center (1,1,0), radius 1 */
   private static final Sphere SPHERE = new Sphere(new Point(1, 1, 0), 1d);
   /** Plane for intersection tests: plane z=0, reference point (1,1,0) */
   private static final Plane PLANE = new Plane(new Point(1, 1, 0), new Vector(0, 0, 1));
   /** Triangle for intersection tests: T1(1,1,0), T2(0,2,0), T3(2,2,0) in plane z=0 */
   private static final Triangle TRIANGLE =
         new Triangle(new Point(1, 1, 0), new Point(0, 2, 0), new Point(2, 2, 0));

   /** Error message for wrong intersection count */
   private static final String ERROR_COUNT = "ERROR: wrong number of intersection points";

   /**
    * Tests {@link Geometries#findIntersections(Ray)}: 4 cases (EP01, BV01–BV03).
    * Only intersection count is verified, not specific point values.
    */
   @Test
   void testFindIntersections() {
      Geometries geometries = new Geometries(SPHERE, PLANE, TRIANGLE);

      // ============ Equivalence Partitions Tests ==============

      // EP01: some geometries intersect (sphere 2 pts + plane 1 pt; triangle vertex excluded)
      // head(1,1,3) dir(0,0,-1):
      //   Sphere: (3-t)²=1 → t=2→(1,1,1) and t=4→(1,1,-1). 2 pts.
      //   Plane z=0: t=3 → (1,1,0) = T1 vertex → triangle null, plane 1 pt.
      //   Total: 3 pts.
      var result = geometries.findIntersections(
            new Ray(new Point(1, 1, 3), new Vector(0, 0, -1)));
      assertNotNull(result, ERROR_COUNT);
      assertEquals(3, result.size(), ERROR_COUNT);

      // =============== Boundary Values Tests ==================

      // BV01: no geometry intersects — null
      // Ray parallel to z=0 and far from the sphere
      assertNull(geometries.findIntersections(
            new Ray(new Point(5, 5, 5), new Vector(1, 0, 0))), ERROR_COUNT);

      // BV02: exactly one geometry intersects (plane only)
      // head(5,5,3) dir(0,0,-1): sphere too far, plane 1 pt at (5,5,0) outside triangle
      result = geometries.findIntersections(
            new Ray(new Point(5, 5, 3), new Vector(0, 0, -1)));
      assertNotNull(result, ERROR_COUNT);
      assertEquals(1, result.size(), ERROR_COUNT);

      // BV03: all geometries intersect
      // Intersections are collected per geometry; same coordinates may be counted twice.
      // head(1,1.5,3) dir(0,0,-1):
      //   Sphere: dist from (1,1.5) to center (1,1,0) → 2 pts.
      //   Plane z=0: t=3 → (1,1.5,0) inside triangle → 1 pt.
      //   Triangle: same hit point inside T → 1 pt.
      //   Total: 4 pts.
      result = geometries.findIntersections(
            new Ray(new Point(1, 1.5, 3), new Vector(0, 0, -1)));
      assertNotNull(result, ERROR_COUNT);
      assertEquals(4, result.size(), ERROR_COUNT);
   }

   /** Tests that maxDistance is forwarded to each geometry in the collection. */
   @Test
   void testMaxDistance() {
      Geometries geometries = new Geometries(
            new Sphere(new Point(3, 0, 0), 1d),
            new Plane(new Point(4, 0, 0), Vector.AXIS_X)
      );
      Ray ray = new Ray(Point.ZERO, Vector.AXIS_X);

      var result = geometries.calcIntersections(ray, 2d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(1, result.size(), ERROR_COUNT);
      assertEquals(new Point(2, 0, 0), result.get(0).point, ERROR_COUNT);

      result = geometries.calcIntersections(ray, 4d);
      assertNotNull(result, ERROR_COUNT);
      assertEquals(3, result.size(), ERROR_COUNT);
   }
}
