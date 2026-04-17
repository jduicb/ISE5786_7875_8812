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
 * Each test uses a 3×3 grid (resolution 3×3, view-plane 3×3 units, distance 1).
 * With the camera at the origin looking down the −Z axis, each pixel (j,i)
 * produces a ray in direction (j−1, 1−i, −1). At depth z=−d the ray hits
 * world-position (d·(j−1), d·(1−i), −d). Tests count the total number of
 * intersection points returned across all nine pixels and compare to the
 * analytically expected value.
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
	 * Counts total intersection points produced by shooting one ray per pixel
	 * through a 3×3 grid against the given geometry.
	 *
	 * @param camera   the camera whose {@link Camera#constructRay} is under test
	 * @param geometry any {@link geometries.api.Intersectable} shape
	 * @return sum of intersection-point counts across all 9 pixels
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

	/**
	 * Camera + Sphere: only the center ray hits a small sphere (2 intersections).
	 * <p>
	 * The sphere at (0,0,−3) with radius 1 is centred on the Z axis. The center
	 * pixel ray (direction (0,0,−1)) passes through it at t = 2 and t = 4 (2 hits).
	 * The eight surrounding pixel rays have horizontal/vertical offsets of ±1 or
	 * ±1,±1, placing them at minimum distances of √2 ≈ 1.41 and √3 ≈ 1.73 from
	 * the sphere centre — both exceed the radius 1, so they all miss.
	 * </p>
	 */
	@Test
	void testCameraSphereCenter2Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -3), 1);
		assertEquals(2, countIntersections(buildCamera(), sphere),
			"Camera + small Sphere: only center ray should hit (2 intersections)");
	}

	/**
	 * Camera + Sphere: all 9 rays enter and exit the sphere (18 intersections).
	 * <p>
	 * The sphere is centred at (0,0,−5) with radius 4.5. The farthest pixel rays
	 * (corner pixels, direction (±1,±1,−1)) have a minimum distance of
	 * 5√6/3 ≈ 4.08 from the sphere centre, which is less than the radius 4.5, so
	 * every ray enters and exits the sphere — 2 points per ray × 9 rays = 18.
	 * </p>
	 */
	@Test
	void testCameraSphereShoots3RaysIntersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -5), 4.5);
		assertEquals(18, countIntersections(buildCamera(), sphere),
			"Camera + Sphere: all 9 rays should enter and exit (2 hits each)");
	}

	/**
	 * Camera + Plane: every ray hits the plane exactly once (9 intersections).
	 * <p>
	 * The plane is perpendicular to the Z axis (z = −3). All nine pixel rays have
	 * a non-zero Z component (−1), so none is parallel to the plane; each
	 * intersects exactly once regardless of its horizontal offset.
	 * </p>
	 */
	@Test
	void testCameraPlane3RaysIntersections() {
		// Three non-collinear points that all lie on z = -3
		Plane plane = new Plane(
			new Point(-3, -3, -3),
			new Point(3, -3, -3),
			new Point(0, 3, -3)
		);
		assertEquals(9, countIntersections(buildCamera(), plane),
			"Camera + Plane: all 9 rays should hit once (perpendicular plane)");
	}

	/**
	 * Camera + Triangle: only the center ray hits a small triangle (1 intersection).
	 * <p>
	 * The triangle lies at z = −3 with vertices (0, 1, −3), (1, −1, −3), (−1, −1, −3).
	 * Its bounding region in that plane is roughly [−1,1] × [−1,1]. The center pixel
	 * ray hits z = −3 at (0, 0, −3), which is inside the triangle (1 hit). All other
	 * eight pixel rays hit z = −3 at points with |x| or |y| ≥ 3, which lie well
	 * outside the triangle (0 hits each).
	 * </p>
	 */
	@Test
	void testCameraTriangleCenter1Intersection() {
		Triangle triangle = new Triangle(
			new Point(0,  1, -3),
			new Point(1, -1, -3),
			new Point(-1, -1, -3)
		);
		assertEquals(1, countIntersections(buildCamera(), triangle),
			"Camera + small Triangle: only center ray should hit (1 intersection)");
	}

	/**
	 * Camera + Triangle: all 9 rays pierce the triangle (9 intersections).
	 * <p>
	 * Each pixel ray (j,i) hits z = −3 at the point (3(j−1), 3(1−i), −3).
	 * The nine hit points span [−3,3] × [−3,3] in that plane. The triangle
	 * with vertices (0,10,−3), (−10,−10,−3), (10,−10,−3) contains all nine
	 * points: at height y = 3 (top row) its left boundary is at x = −3.5 and
	 * right at x = 3.5, which brackets every hit-point x in [−3,3].
	 * </p>
	 */
	@Test
	void testCameraTriangle3RaysIntersections() {
		Triangle triangle = new Triangle(
			new Point(0, 10, -3),
			new Point(-10, -10, -3),
			new Point(10, -10, -3)
		);
		assertEquals(9, countIntersections(buildCamera(), triangle),
			"Camera + Triangle: all 9 rays should hit the large triangle");
	}
}
