package renderer;

import geometries.api.Intersectable;
import primitives.Color;
import primitives.Ray;
import scene.Scene;

/**
 * Basic ray tracer: returns ambient attenuation plus emission color on any geometry hit,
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
        var intersections = _scene.geometries.calcIntersections(ray);
        if (intersections == null || intersections.isEmpty()) return _scene.background;

        var closest = ray.findClosestIntersection(intersections);
        return closest == null ? _scene.background : calcColor(closest);
    }

    /**
     * Returns ambient light attenuated by the material plus the geometry's emission color.
     * @param intersection the closest intersection
     * @return computed color
     */
    private Color calcColor(Intersectable.Intersection intersection) {
        return _scene.ambientLight.getIntensity()
                .scale(intersection.material.kA)
                .add(intersection.geometry.getEmission());
    }
}
