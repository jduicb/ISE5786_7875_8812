package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Integration tests for {@link Camera#constructRay(int, int)} combined with
 * geometry intersection.
 * <p>
 * All tests use the same camera: origin, looking down −Z, 3×3 view-plane,
 * distance 1, 3×3 resolution.  Each pixel (j,i) fires a ray in direction
 * (j−1, 1−i, −1).  At depth d that ray reaches world point (d(j−1), d(1−i), −d).
 * Tests sum intersection counts across all nine pixels.
 * </p>
 */
class CameraIntegrationTests {

	/** Default constructor to satisfy documentation tools. */
	CameraIntegrationTests() { /* Default constructor to satisfy documentation tools */ }

	/** Camera placed at the world origin. */
	private static final Point  LOCATION    = Point.ZERO;
	/** Camera looks down the −Z axis. */
	private static final Vector V_TO        = new Vector(0, 0, -1);
	/** World up direction. */
	private static final Vector V_UP        = new Vector(0, 1, 0);
	/** View-plane sits 1 unit in front of the camera. */
	private static final double VP_DISTANCE = 1d;

	/**
	 * Builds the standard 3×3 test camera (3×3 units view plane, 3×3 pixels,
	 * distance 1).
	 *
	 * @return ready-to-use {@link Camera}
	 */
	private Camera buildCamera() {
		return Camera.getBuilder()
			.setLocation(LOCATION)
			.setDirection(V_TO, V_UP)
			.setVpSize(3, 3)
			.setVpDistance(VP_DISTANCE)
			.setResolution(3, 3)
			.build();
	}

	/**
	 * Sums intersection points produced by shooting one ray per pixel through the
	 * 3×3 grid against {@code geometry}.
	 *
	 * @param camera   camera under test
	 * @param geometry shape to intersect against
	 * @return total number of intersection points across all 9 pixels
	 */
	private int countIntersections(Camera camera, geometries.api.Intersectable geometry) {
		int total = 0;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				Ray ray = camera.constructRay(j, i);
				List<Point> hits = geometry.findIntersections(ray);
				if (hits != null) {
					total += hits.size();
				}
			}
		}
		return total;
	}

	// ============================================================
	// Sphere integration tests
	// ============================================================

	/**
	 * Camera + Sphere: only the center ray hits (2 intersections).
	 * <p>
	 * Sphere centre (0,0,−3) r=1. The center ray (0,0,−1) intersects at t=2 and
	 * t=4. The eight surrounding rays are at minimum distances of √2 ≈ 1.41
	 * (edge pixels) and √3 ≈ 1.73 (corner pixels) from the centre — both exceed
	 * radius 1, so those rays miss.
	 * </p>
	 */
	@Test
	void testCameraSphere2Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -3), 1);
		assertEquals(2, countIntersections(buildCamera(), sphere),
			"Sphere (0,0,-3) r=1: only center ray hits (2 intersections)");
	}

	/**
	 * Camera + Sphere: all 9 rays enter and exit (18 intersections).
	 * <p>
	 * Sphere (0,0,−5) r=4.5. Corner rays have minimum distance 5√6/3 ≈ 4.08 to
	 * the centre, which is less than r=4.5, so every ray crosses the sphere twice.
	 * </p>
	 */
	@Test
	void testCameraSphere18Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -5), 4.5);
		assertEquals(18, countIntersections(buildCamera(), sphere),
			"Sphere (0,0,-5) r=4.5: all 9 rays enter and exit (18 intersections)");
	}

	/**
	 * Camera + Sphere: centre and 4 edge pixels hit, corners miss (10 intersections).
	 * <p>
	 * Sphere (0,0,−5) r=3.75. Edge-pixel rays have minimum distance √12.5 ≈ 3.54
	 * to the centre (3.54 &lt; 3.75 → 2 intersections each). Corner rays have
	 * minimum distance 5√6/3 ≈ 4.08 (4.08 &gt; 3.75 → miss).
	 * Total: (1 centre + 4 edge) × 2 = 10.
	 * </p>
	 */
	@Test
	void testCameraSphere10Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -5), 3.75);
		assertEquals(10, countIntersections(buildCamera(), sphere),
			"Sphere (0,0,-5) r=3.75: centre + 4 edge pixels hit × 2 = 10 intersections");
	}

	/**
	 * Camera + Sphere: camera inside sphere, all 9 rays exit once (9 intersections).
	 * <p>
	 * Sphere (0,0,−2) r=2.5. Camera-to-centre distance is 2 &lt; r=2.5, so the
	 * camera is inside the sphere. Every forward ray has exactly one valid
	 * (positive-t) intersection — the exit point. The backward (negative-t)
	 * intersection is discarded by the ray-casting convention.
	 * </p>
	 */
	@Test
	void testCameraSphere9Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -2), 2.5);
		assertEquals(9, countIntersections(buildCamera(), sphere),
			"Sphere (0,0,-2) r=2.5: camera inside, all 9 rays exit once = 9 intersections");
	}

	/**
	 * Camera + Sphere: sphere is behind the camera (0 intersections).
	 * <p>
	 * Sphere (0,0,1) r=0.5 lies in the +Z half-space. All rays travel in the −Z
	 * direction, so no ray can reach the sphere for t &gt; 0.
	 * </p>
	 */
	@Test
	void testCameraSphere0Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, 1), 0.5);
		assertEquals(0, countIntersections(buildCamera(), sphere),
			"Sphere behind camera: no ray hits (0 intersections)");
	}

	// ============================================================
	// Plane integration tests
	// ============================================================

	/**
	 * Camera + Plane: all 9 rays hit a plane perpendicular to Z (9 intersections).
	 * <p>
	 * Plane z=−3 (normal (0,0,1)). All rays have Z component −1 ≠ 0, so none is
	 * parallel to the plane; every ray intersects exactly once.
	 * </p>
	 */
	@Test
	void testCameraPlane9IntersectionsPerpendicular() {
		Plane plane = new Plane(
			new Point(-3, -3, -3),
			new Point(3,  -3, -3),
			new Point(0,   3, -3)
		);
		assertEquals(9, countIntersections(buildCamera(), plane),
			"Plane z=−3 (perpendicular): all 9 rays hit once = 9 intersections");
	}

	/**
	 * Camera + Plane: all 9 rays hit a tilted plane (9 intersections).
	 * <p>
	 * Plane equation y+2z=−10 (normal (0,1,2)). For rows 0, 1, 2 the dot product
	 * of each ray direction with the normal is −1, −2, −3 respectively — all
	 * non-zero — so every ray intersects the plane once.
	 * </p>
	 */
	@Test
	void testCameraPlane9IntersectionsTilted() {
		// Points on plane y + 2z = -10
		Plane plane = new Plane(
			new Point(0, 0, -5),
			new Point(1, 0, -5),
			new Point(0, 2, -6)
		);
		assertEquals(9, countIntersections(buildCamera(), plane),
			"Plane y+2z=−10 (tilted): all 9 rays hit once = 9 intersections");
	}

	/**
	 * Camera + Plane: top row of pixels is parallel to the plane (6 intersections).
	 * <p>
	 * Plane equation y+z=−5 (normal (0,1,1)). Row-0 rays have direction
	 * (j−1, 1, −1); their dot product with (0,1,1) is 1+(−1)=0, so they are
	 * parallel to the plane and produce no intersection. Rows 1 and 2 have
	 * dot products −1 and −2, so each of their three rays hits once.
	 * Total: 3 + 3 = 6.
	 * </p>
	 */
	@Test
	void testCameraPlane6Intersections() {
		// Points on plane y + z = -5
		Plane plane = new Plane(
			new Point(0, 0, -5),
			new Point(1, 0, -5),
			new Point(0, 1, -6)
		);
		assertEquals(6, countIntersections(buildCamera(), plane),
			"Plane y+z=−5: top row parallel (misses), rows 1 and 2 hit once each = 6");
	}

	// ============================================================
	// Triangle integration tests
	// ============================================================

	/**
	 * Camera + Triangle: only the center ray hits (1 intersection).
	 * <p>
	 * Triangle at z=−3 with vertices (0,1,−3), (1,−1,−3), (−1,−1,−3). Its 2D
	 * footprint in the z=−3 plane is roughly [−1,1]×[−1,1]. The center pixel ray
	 * hits (0,0,−3), which is inside the triangle. The eight other pixel rays hit
	 * points at distance ≥3 from the origin, outside the triangle.
	 * </p>
	 */
	@Test
	void testCameraTriangle1Intersection() {
		Triangle triangle = new Triangle(
			new Point( 0,  1, -3),
			new Point( 1, -1, -3),
			new Point(-1, -1, -3)
		);
		assertEquals(1, countIntersections(buildCamera(), triangle),
			"Small triangle: only center ray hits (1 intersection)");
	}

	/**
	 * Camera + Triangle: center and top-center rays hit (2 intersections).
	 * <p>
	 * Triangle at z=−3 with vertices (−0.5,−0.5,−3), (0.5,−0.5,−3), (0,4,−3).
	 * Pixel rays reach z=−3 at (3(j−1), 3(1−i), −3). The two points inside the
	 * triangle are (0,0,−3) (center pixel) and (0,3,−3) (top-center pixel). All
	 * other hit-points lie at |x|=3 or y=−3, outside the triangle's narrow apex.
	 * </p>
	 */
	@Test
	void testCameraTriangle2Intersections() {
		Triangle triangle = new Triangle(
			new Point(-0.5, -0.5, -3),
			new Point( 0.5, -0.5, -3),
			new Point( 0,    4,   -3)
		);
		assertEquals(2, countIntersections(buildCamera(), triangle),
			"Medium triangle: center + top-center rays hit (2 intersections)");
	}

	/**
	 * Camera + Triangle: all 9 rays pierce a large triangle (9 intersections).
	 * <p>
	 * Triangle at z=−3 with vertices (0,10,−3), (−10,−10,−3), (10,−10,−3). At
	 * row y=3 (top pixel hits) the triangle spans x ∈ [−3.5, 3.5], which brackets
	 * every hit-point x ∈ [−3, 3]. All 9 hit-points lie inside the triangle.
	 * </p>
	 */
	@Test
	void testCameraTriangle9Intersections() {
		Triangle triangle = new Triangle(
			new Point(  0, 10, -3),
			new Point(-10,-10, -3),
			new Point( 10,-10, -3)
		);
		assertEquals(9, countIntersections(buildCamera(), triangle),
			"Large triangle: all 9 rays hit (9 intersections)");
	}
}
