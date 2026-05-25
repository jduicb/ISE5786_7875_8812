package renderer;

import java.util.List;

import primitives.Color;
import primitives.Ray;
import scene.Scene;

/**
 * Abstract base for all ray-tracing strategies.
 * <p>
 * Package-private: not part of the public API.
 */
abstract class RayTracerBase {

    /** The scene to trace rays against. */
    protected final Scene _scene;

    /**
     * Constructs a ray tracer for the given scene.
     * @param scene the scene to trace
     */
    RayTracerBase(Scene scene) {
        this._scene = scene;
    }

    /**
     * Traces a ray and returns the color seen along it.
     * @param ray the ray to trace
     * @return the color seen along the ray
     */
    abstract Color traceRay(Ray ray);

    /**
     * Traces a beam of rays and returns their average color.
     * @param rays rays to trace
     * @return average color seen along the rays
     */
    Color traceRays(List<Ray> rays) {
        if (rays == null || rays.isEmpty()) throw new IllegalArgumentException("Ray beam cannot be empty");

        Color color = Color.BLACK;
        for (Ray ray : rays) {
            color = color.add(traceRay(ray));
        }
        return color.reduce(rays.size());
    }
}
