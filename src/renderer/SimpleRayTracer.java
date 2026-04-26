package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;

import java.util.List;

/**
 * Basic ray tracer: returns ambient light color on any geometry hit,
 * or the scene background color when no intersection is found.
 * <p>
 * Package-private: not part of the public API.
 */
class SimpleRayTracer extends RayTracerBase {

    /**
     * Constructs a simple ray tracer for the given scene.
     * @param scene the scene to trace
     */
    SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    Color traceRay(Ray ray) {
        List<Point> intersections = _scene.geometries.findIntersections(ray);
        if (intersections == null) return _scene.background;

        Point closestPoint = ray.findClosestPoint(intersections);
        return calcColor(closestPoint);
    }

    /**
     * Returns the ambient light intensity for the given intersection point.
     * @param intersection the closest intersection point
     * @return ambient light color
     */
    private Color calcColor(Point intersection) {
        return _scene.ambientLight.getIntensity();
    }
}
