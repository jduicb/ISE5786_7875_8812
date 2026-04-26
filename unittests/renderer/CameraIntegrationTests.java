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
 */
class CameraIntegrationTests {

	/** Initializes the test class */
	CameraIntegrationTests() {}

	/** Camera placed at the world origin. */
	private static final Point LOCATION = Point.ZERO;
	/** Camera looks down the −Z axis. */
	private static final Vector V_TO = new Vector(0, 0, -1);
	/** World up direction. */
	private static final Vector V_UP = new Vector(0, 1, 0);
	/** View-plane sits 1 unit in front of the camera. */
	private static final double VP_DISTANCE = 1d;

	/** * The standard 3x3 test camera used across all integration tests.
	 * Built only once per the module instructions.
	 */
	private static final Camera CAMERA = Camera.getBuilder()
			.setLocation(LOCATION)
			.setDirection(V_TO, V_UP)
			.setVpSize(3, 3)
			.setVpDistance(VP_DISTANCE)
			.setResolution(3, 3)
			.build();

	/**
	 * Helper method to construct rays through all pixels and assert the total intersection count.
	 *
	 * @param camera        camera under test
	 * @param geometry      shape to intersect against
	 * @param expectedCount the expected number of intersections
	 * @param testName      the message to display if the test fails
	 */
	private void assertIntersectionsCount(Camera camera, geometries.api.Intersectable geometry, int expectedCount, String testName) {
		int totalCount = 0;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				Ray ray = camera.constructRay(j, i);
				List<Point> hits = geometry.findIntersections(ray);
				if (hits != null) {
					totalCount += hits.size();
				}
			}
		}
		assertEquals(expectedCount, totalCount, testName);
	}

	// ============================================================
	// Sphere integration tests
	// ============================================================

	/**
	 * Camera + Sphere: only the center ray hits (2 intersections).
	 */
	@Test
	void testCameraSphere2Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -3), 1);
		assertIntersectionsCount(CAMERA, sphere, 2, "Sphere (0,0,-3) r=1: only center ray hits (2 intersections)");
	}

	/**
	 * Camera + Sphere: all 9 rays enter and exit (18 intersections).
	 */
	@Test
	void testCameraSphere18Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -5), 4.5);
		assertIntersectionsCount(CAMERA, sphere, 18, "Sphere (0,0,-5) r=4.5: all 9 rays enter and exit (18 intersections)");
	}

	/**
	 * Camera + Sphere: centre and 4 edge pixels hit, corners miss (10 intersections).
	 */
	@Test
	void testCameraSphere10Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -5), 3.75);
		assertIntersectionsCount(CAMERA, sphere, 10, "Sphere (0,0,-5) r=3.75: centre + 4 edge pixels hit × 2 = 10 intersections");
	}

	/**
	 * Camera + Sphere: camera inside sphere, all 9 rays exit once (9 intersections).
	 */
	@Test
	void testCameraSphere9Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, -2), 2.5);
		assertIntersectionsCount(CAMERA, sphere, 9, "Sphere (0,0,-2) r=2.5: camera inside, all 9 rays exit once = 9 intersections");
	}

	/**
	 * Camera + Sphere: sphere is behind the camera (0 intersections).
	 */
	@Test
	void testCameraSphere0Intersections() {
		Sphere sphere = new Sphere(new Point(0, 0, 1), 0.5);
		assertIntersectionsCount(CAMERA, sphere, 0, "Sphere behind camera: no ray hits (0 intersections)");
	}

	// ============================================================
	// Plane integration tests
	// ============================================================

	/**
	 * Camera + Plane: all 9 rays hit a plane perpendicular to Z (9 intersections).
	 */
	@Test
	void testCameraPlane9IntersectionsPerpendicular() {
		Plane plane = new Plane(
				new Point(-3, -3, -3),
				new Point(3,  -3, -3),
				new Point(0,   3, -3)
		);
		assertIntersectionsCount(CAMERA, plane, 9, "Plane z=−3 (perpendicular): all 9 rays hit once = 9 intersections");
	}

	/**
	 * Camera + Plane: all 9 rays hit a tilted plane (9 intersections).
	 */
	@Test
	void testCameraPlane9IntersectionsTilted() {
		Plane plane = new Plane(
				new Point(0, 0, -5),
				new Point(1, 0, -5),
				new Point(0, 2, -6)
		);
		assertIntersectionsCount(CAMERA, plane, 9, "Plane y+2z=−10 (tilted): all 9 rays hit once = 9 intersections");
	}

	/**
	 * Camera + Plane: top row of pixels is parallel to the plane (6 intersections).
	 */
	@Test
	void testCameraPlane6Intersections() {
		Plane plane = new Plane(
				new Point(0, 0, -5),
				new Point(1, 0, -5),
				new Point(0, 1, -6)
		);
		assertIntersectionsCount(CAMERA, plane, 6, "Plane y+z=−5: top row parallel (misses), rows 1 and 2 hit once each = 6");
	}

	// ============================================================
	// Triangle integration tests
	// ============================================================

	/**
	 * Camera + Triangle: only the center ray hits (1 intersection).
	 */
	@Test
	void testCameraTriangle1Intersection() {
		Triangle triangle = new Triangle(
				new Point( 0,  1, -3),
				new Point( 1, -1, -3),
				new Point(-1, -1, -3)
		);
		assertIntersectionsCount(CAMERA, triangle, 1, "Small triangle: only center ray hits (1 intersection)");
	}

	/**
	 * Camera + Triangle: center and top-center rays hit (2 intersections).
	 */
	@Test
	void testCameraTriangle2Intersections() {
		Triangle triangle = new Triangle(
				new Point(-0.5, -0.5, -3),
				new Point( 0.5, -0.5, -3),
				new Point( 0,    4,   -3)
		);
		assertIntersectionsCount(CAMERA, triangle, 2, "Medium triangle: center + top-center rays hit (2 intersections)");
	}

	/**
	 * Camera + Triangle: all 9 rays pierce a large triangle (9 intersections).
	 */
	@Test
	void testCameraTriangle9Intersections() {
		Triangle triangle = new Triangle(
				new Point(  0, 10, -3),
				new Point(-10,-10, -3),
				new Point( 10,-10, -3)
		);
		assertIntersectionsCount(CAMERA, triangle, 9, "Large triangle: all 9 rays hit (9 intersections)");
	}


	// ============================================================
	// Bonus: Camera Rotation Integration Test
	// ============================================================

	/**
	 * Camera Rotation Bonus: Proves that rotating the camera changes ray intersections.
	 * <p>
	 * A small triangle is placed directly in the path of the top-right pixel's ray
	 * (j=2, i=0) which targets the coordinate (1, 1, -1). The standard camera hits it.
	 * A camera rotated by 45 degrees shifts the pixel's aim to (~1.41, 0, -1),
	 * causing it to completely miss the triangle.
	 * </p>
	 */
	@Test
	void testCameraRotationIntegration() {
		// 1. Arrange: A small triangle located exactly in the path of the top-right pixel
		Triangle triangle = new Triangle(
				new Point(0.8, 0.8, -1),
				new Point(1.2, 0.8, -1),
				new Point(1, 1.2, -1)
		);

		// 2. Assert Standard: Prove the unrotated baseline CAMERA hits it exactly once
		assertIntersectionsCount(CAMERA, triangle, 1,
				"Unrotated camera should hit the top-right triangle");

		// 3. Act: Build a new camera with the exact same specs, but rotated 45 degrees
		Camera rotatedCamera = Camera.getBuilder()
				.setLocation(Point.ZERO)
				.setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
				.setVpSize(3, 3)
				.setVpDistance(1d)
				.setResolution(3, 3)
				.rotate(45) // <--- The Bonus Transformation
				.build();

		// 4. Assert Rotated: Prove the rotated camera misses it because the ray's trajectory changed
		assertIntersectionsCount(rotatedCamera, triangle, 0,
				"45-degree rotated camera should miss the top-right triangle");
	}
}