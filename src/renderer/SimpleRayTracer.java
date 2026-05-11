package renderer;

import static primitives.Util.alignZero;

import geometries.api.Intersectable;
import lighting.LightSource;
import primitives.Color;
import primitives.Double3;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Phong ray tracer: ambient + emission + diffuse + specular per light source.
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
        return closest == null ? _scene.background : calcColor(closest, ray.direction());
    }

    /**
     * Computes the full Phong color at the given intersection.
     * @param intersection the closest intersection
     * @param v            the ray direction
     * @return computed color
     */
    private Color calcColor(Intersectable.Intersection intersection, Vector v) {
        if (!preprocessIntersection(intersection, v)) {
            return Color.BLACK;
        }
        return _scene.ambientLight.getIntensity()
                .scale(intersection.material.kA)
                .add(calcLocalEffects(intersection));
    }

    /**
     * Caches ray direction, surface normal, and their dot product on the intersection.
     * @param intersection the intersection to preprocess
     * @param v            the ray direction
     * @return false when the ray is tangent to the surface (vNormal == 0)
     */
    private boolean preprocessIntersection(Intersectable.Intersection intersection, Vector v) {
        intersection.v = v;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return intersection.vNormal != 0;
    }

    /**
     * Caches the light source, its direction to the hit point, and their dot product with the normal.
     * @param intersection the preprocessed intersection
     * @param light        the light source currently being evaluated
     * @return true when the light is on the same side of the surface as the viewer
     */
    private boolean preprocessLightSource(Intersectable.Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.l = light.getL(intersection.point);
        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.lNormal * intersection.vNormal > 0;
    }

    /**
     * Sums emission plus diffuse and specular contributions from all lights in the scene.
     * @param intersection the intersection (must have been preprocessed)
     * @return local lighting color
     */
    private Color calcLocalEffects(Intersectable.Intersection intersection) {
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : _scene.lights) {
            if (preprocessLightSource(intersection, lightSource)) {
                Color lightIntensity = lightSource.getIntensity(intersection.point);
                color = color.add(
                        lightIntensity.scale(
                                calcDiffuse(intersection).add(calcSpecular(intersection))
                        )
                );
            }
        }
        return color;
    }

    /**
     * Computes the diffuse component: kD * |l · n|.
     * @param intersection the intersection (must have lNormal cached)
     * @return diffuse attenuation as {@link Double3}
     */
    private Double3 calcDiffuse(Intersectable.Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Computes the specular component: kS * max(0, -v · r)^nShininess.
     * @param intersection the intersection (must have l, normal, v, lNormal cached)
     * @return specular attenuation as {@link Double3}
     */
    private Double3 calcSpecular(Intersectable.Intersection intersection) {
        Vector r = intersection.l.subtract(
                intersection.normal.scale(2 * intersection.lNormal));
        double minusVR = alignZero(-intersection.v.dotProduct(r));
        if (minusVR <= 0) return Double3.ZERO;
        return intersection.material.kS.scale(
                Math.pow(minusVR, intersection.material.nShininess));
    }
}
