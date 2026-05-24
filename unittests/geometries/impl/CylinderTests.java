package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

/**
 * Unit tests for class {@link Cylinder}.
 * The tests verify:
 * <ul>
 * <li>{@link Cylinder#getNormal(Point)}</li>
 * </ul>
 * <p>
 * Test cylinder: radius = 1, height = 2, axis from (0,0,0) toward (0,0,1).
 * Bottom cap lies at z = 0, normal = (0,0,-1).
 * Top cap lies at z = 2, normal = (0,0,1).
 * Lateral surface: x²+y² = 1, 0 &lt; z &lt; 2.
 * </p>
 */
class CylinderTests {

    /**
     * Default constructor to satisfy JavaDoc generator
     */
    CylinderTests() { /* to satisfy JavaDoc generator */ }

    /**
     * Axis direction: along the positive Z-axis
     */
    private static final Vector AXIS_DIR = new Vector(0, 0, 1);
    /**
     * Axis head: origin (0,0,0) — also the center of the bottom cap
     */
    private static final Point AXIS_HEAD = new Point(1, 2, 0);
    /**
     * Radius of the test cylinder
     */
    private static final double RADIUS = 1d;
    /**
     * Height of the test cylinder
     */
    private static final double HEIGHT = 2d;

    /**
     * Expected outward normal of the bottom cap (opposite to axis direction)
     */
    private static final Vector BOTTOM_NORMAL = new Vector(0, 0, -1);
    /**
     * Expected outward normal of the top cap (same as axis direction)
     */
    private static final Vector TOP_NORMAL = new Vector(0, 0, 1);

    /**
     * Delta value for accuracy when comparing double values
     */
    private static final double DELTA = 1e-6;

    /**
     * Error message for wrong cylinder normal
     */
    private static final String ERROR_NORMAL = "ERROR: wrong cylinder normal";

    /**
     * Test method for {@link Cylinder#getNormal(Point)}.
     * Verifies normals on the lateral surface, the bottom cap, and the top cap,
     * including center points and rim edges.
     */
    @Test
    void testGetNormal() {
        Cylinder cylinder = new Cylinder(RADIUS, new Ray(AXIS_HEAD, AXIS_DIR), HEIGHT);

        // ============ Equivalence Partitions Tests ==============

        // EP01: point on the lateral surface (z strictly between caps, at radius from axis)
        //   point = (1,0,1): t=1, projection=(0,0,1), normal = normalize((1,0,0)) = (1,0,0)
        Vector n1 = cylinder.getNormal(new Point(2, 2, 1));
        assertEquals(1d, n1.length(), DELTA, ERROR_NORMAL);
        assertEquals(0d, n1.dotProduct(AXIS_DIR), DELTA, ERROR_NORMAL);

        // EP02: point on the bottom cap interior (z=0, strictly inside radius)
        //   point = (0.5, 0, 0): t=0 → bottom cap normal (0,0,-1)
        assertEquals(BOTTOM_NORMAL, cylinder.getNormal(new Point(1.5, 2, 0)), ERROR_NORMAL);

        // EP03: point on the top cap interior (z=height, strictly inside radius)
        //   point = (0.5, 0, 2): t=height → top cap normal (0,0,1)
        assertEquals(TOP_NORMAL, cylinder.getNormal(new Point(1.5, 2, 2)), ERROR_NORMAL);

        // =============== Boundary Values Tests ==================

        // BV01: center of the bottom cap — equals axis head exactly
        //   point = (0,0,0): subtraction would yield zero vector; handled as t=0 → (0,0,-1)
        assertEquals(BOTTOM_NORMAL, cylinder.getNormal(AXIS_HEAD), ERROR_NORMAL);

        // BV02: center of the top cap — on the axis at distance height from head
        //   point = (0,0,2): t=height → top cap normal (0,0,1)
        assertEquals(TOP_NORMAL, cylinder.getNormal(new Point(1, 2, 2)), ERROR_NORMAL);

        // BV03: rim of the bottom cap (corner between lateral surface and bottom cap)
        // Convention: rim points are treated as cap points, so expect cap normal.
        //   point = (1,0,0): t=0, distance from axis = radius; convention → bottom cap normal
        assertEquals(BOTTOM_NORMAL, cylinder.getNormal(new Point(2, 2, 0)), ERROR_NORMAL);

        // BV04: rim of the top cap (corner between lateral surface and top cap)
        //   point = (1,0,2): t=height, distance from axis = radius; convention → top cap normal
        assertEquals(TOP_NORMAL, cylinder.getNormal(new Point(2, 2, 2)), ERROR_NORMAL);

    }

    /**
     * Test method for {@link geometries.impl.Cylinder#findIntersections(primitives.Ray)}.
     */
    @Test
    void testFindIntersections() {
        // Simple cylinder along the Z-axis, radius 1, height 2.
        // Bottom cap is at Z=0, Top cap is at Z=2.
        Cylinder cylinder = new Cylinder(1d, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)), 2d);

        // ============ Equivalence Partitions Tests ==============

        // EP01: Ray intersects the lateral surface (side to side)
        Ray raySide = new Ray(new Point(-2, 0, 1), new Vector(1, 0, 0));
        List<Point> resSide = cylinder.findIntersections(raySide);
        assertNotNull(resSide, "Ray crossing sides should return points");
        assertEquals(2, resSide.size(), "Wrong number of points");
        if (resSide.get(0).distance(new Point(-2, 0, 1)) > resSide.get(1).distance(new Point(-2, 0, 1))) {
            resSide = List.of(resSide.get(1), resSide.get(0));
        }
        assertEquals(List.of(new Point(-1, 0, 1), new Point(1, 0, 1)), resSide, "Side to side intersection");

        // EP02: Ray intersects both the bottom and top caps (cap to cap)
        Ray rayCaps = new Ray(new Point(0, 0.5, -1), new Vector(0, 0, 1));
        List<Point> resCaps = cylinder.findIntersections(rayCaps);
        assertNotNull(resCaps, "Ray crossing caps should return points");
        assertEquals(2, resCaps.size(), "Wrong number of points");
        if (resCaps.get(0).distance(new Point(0, 0.5, -1)) > resCaps.get(1).distance(new Point(0, 0.5, -1))) {
            resCaps = List.of(resCaps.get(1), resCaps.get(0));
        }
        assertEquals(List.of(new Point(0, 0.5, 0), new Point(0, 0.5, 2)), resCaps, "Cap to cap intersection");

        // EP03: Ray intersects one cap and the lateral surface
        Ray rayCapSide = new Ray(new Point(2, 0, 0.5), new Vector(-1, 0, 1));
        List<Point> resCapSide = cylinder.findIntersections(rayCapSide);
        assertNotNull(resCapSide, "Ray crossing cap and side should return points");
        assertEquals(2, resCapSide.size(), "Wrong number of points");
        if (resCapSide.get(0).distance(new Point(2, 0, 0.5)) > resCapSide.get(1).distance(new Point(2, 0, 0.5))) {
            resCapSide = List.of(resCapSide.get(1), resCapSide.get(0));
        }
        assertEquals(List.of(new Point(1, 0, 1.5), new Point(0.5, 0, 2)), resCapSide, "Cap to side intersection");

        // EP04: Ray misses the cylinder completely
        Ray rayMiss = new Ray(new Point(3, 0, 0), new Vector(0, 0, 1));
        assertNull(cylinder.findIntersections(rayMiss), "Ray missing cylinder should return null");
        // =============== Boundary Values Tests ==================

        // **** Group 1: Ray is parallel to the cylinder axis
        // BV11: Parallel inside (enters bottom, exits top) - 2 points
        assertEquals(2, cylinder.findIntersections(new Ray(new Point(0.5, 0, -1), new Vector(0, 0, 1))).size());

        // BV12: Parallel outside (misses) - 0 points
        assertNull(cylinder.findIntersections(new Ray(new Point(2, 0, -1), new Vector(0, 0, 1))));

        // BV13: Parallel on the lateral surface (tangent line) - 0 points
        assertNull(cylinder.findIntersections(new Ray(new Point(1, 0, -1), new Vector(0, 0, 1))));

        // **** Group 2: Ray starts on one of the caps
        // BV21: Starts on bottom cap, goes inside through the top - 1 point
        assertEquals(1, cylinder.findIntersections(new Ray(new Point(0.5, 0, 0), new Vector(0, 0, 1))).size());

        // BV22: Starts on bottom cap, goes outside - 0 points
        assertNull(cylinder.findIntersections(new Ray(new Point(0.5, 0, 0), new Vector(0, 0, -1))));

        // BV23: Starts on top cap, goes inside through the bottom - 1 point
        assertEquals(1, cylinder.findIntersections(new Ray(new Point(0.5, 0, 2), new Vector(0, 0, -1))).size());

        // **** Group 3: The Rims (Corner cases)
        // BV31: Ray hits the bottom rim and top rim exactly (2 points)
        // Ray from (2, 0, -1) to (1, 0, 0) and then to (0, 0, 1) to (-1, 0, 2)...
        // Point(-2, 0, -2) direction (1, 0, 1) hits (-1, 0, -1) [OUT], (1, 0, 1) [SIDE/RIM?], etc.
        // Let's use simpler: Ray from (-2,0,0) to (0,0,2) hits rim (1,0,2)
        assertEquals(2, cylinder.findIntersections(new Ray(new Point(-3, 0, -1), new Vector(1, 0, 1))).size(), "Hits both rims");

        // BV32: Ray hits just one rim and exits through side
        assertEquals(2, cylinder.findIntersections(new Ray(new Point(-2, 0, 2), new Vector(1, 0, -0.5))).size());

        // **** Group 4: Tangent cases
        // BV41: Tangent to the side (0 points)
        assertNull(cylinder.findIntersections(new Ray(new Point(1, -2, 1), new Vector(0, 1, 0))));

        // BV42: Tangent to the top cap edge (0 points)
        assertNull(cylinder.findIntersections(new Ray(new Point(2, 0, 2), new Vector(-1, 1, 0))));
    }

    /** Tests maxDistance filtering for cylinder cap intersections. */
    @Test
    void testMaxDistance() {
        Cylinder cylinder = new Cylinder(1d, new Ray(Point.ZERO, Vector.AXIS_Z), 2d);
        Ray ray = new Ray(new Point(0, 0.5, -1), Vector.AXIS_Z);

        assertNull(cylinder.calcIntersections(ray, 0.5), "Cylinder cap beyond maxDistance should be ignored");

        var result = cylinder.calcIntersections(ray, 1d);
        assertNotNull(result, "Cylinder cap exactly at maxDistance should be included");
        assertEquals(1, result.size(), "Wrong number of points");
        assertEquals(new Point(0, 0.5, 0), result.get(0).point, "Wrong point");

        result = cylinder.calcIntersections(ray, 3d);
        assertNotNull(result, "Cylinder caps within maxDistance should be included");
        assertEquals(2, result.size(), "Wrong number of points");
        assertEquals(List.of(new Point(0, 0.5, 0), new Point(0, 0.5, 2)),
                result.stream().map(hit -> hit.point).toList(), "Wrong points");
    }

    /** Boundary points where caps meet the lateral surface are valid non-tangent intersections. */
    @Test
    void testRimIntersectionsIncludedWithoutDuplicates() {
        Cylinder cylinder = new Cylinder(1d, new Ray(Point.ZERO, Vector.AXIS_Z), 2d);
        Ray ray = new Ray(new Point(2, 0, -1), new Vector(-1, 0, 1));

        var result = cylinder.calcIntersections(ray);

        assertNotNull(result, "Ray crossing through cylinder rims should return points");
        assertEquals(2, result.size(), "Rim points should be included once each");
        assertEquals(List.of(new Point(1, 0, 0), new Point(-1, 0, 2)),
                result.stream().map(hit -> hit.point).toList(), "Wrong rim points");
    }

    /** A ray lying on the lateral surface is treated as tangent, not as cap intersections. */
    @Test
    void testRayOnLateralSurfaceIsTangent() {
        Cylinder cylinder = new Cylinder(1d, new Ray(Point.ZERO, Vector.AXIS_Z), 2d);
        Ray ray = new Ray(new Point(1, 0, -1), Vector.AXIS_Z);

        assertNull(cylinder.calcIntersections(ray),
                "Ray lying on the lateral surface should be treated as tangent");
    }
}
