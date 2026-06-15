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
 * Simple recursive ray tracer that computes local lighting, shadows,
 * transparency, and reflection effects for a scene.
 */
class SimpleRayTracer extends RayTracerBase {

    /** Maximum recursion depth for global effects. */
    private static final int MAX_CALC_COLOR_LEVEL = 10;
    /** Minimum contribution coefficient below which recursion stops. */
    private static final double MIN_CALC_COLOR_K = 0.001;
    /** Initial full-strength contribution coefficient. */
    private static final Double3 INITIAL_K = Double3.ONE;

    /**
     * Constructs a simple ray tracer for the given scene.
     * @param scene the scene to trace
     */
    SimpleRayTracer(Scene scene) {
        super(scene);
    }

    /**
     * Traces a primary or secondary ray and returns the visible color.
     * @param ray ray to trace through the scene
     * @return background color when nothing is hit, otherwise the shaded closest hit
     */
    @Override
    Color traceRay(Ray ray) {
        var intersections = _scene.geometries.calcIntersections(ray);
        if (intersections == null || intersections.isEmpty()) return _scene.background;

        var closest = ray.findClosestIntersection(intersections);

        // Reject tangent hits (vNormal == 0) before doing anything, including ambient
        if (!preprocessIntersection(closest, ray.direction())) return Color.BLACK;

        return calcColor(closest, MAX_CALC_COLOR_LEVEL, INITIAL_K)
                .add(_scene.ambientLight.getIntensity().scale(closest.material.kA));
    }

    /**
     * Calculates the color contribution at an intersection.
     * @param intersection the intersection being shaded
     * @param level remaining recursion depth
     * @param k accumulated contribution coefficient
     * @return the computed color
     */
    private Color calcColor(Intersectable.Intersection intersection, int level, Double3 k) {
        Color color = calcLocalEffects(intersection, k);
        return level == 1 ? color : color.add(calcGlobalEffects(intersection, level, k));
    }

    /**
     * Calculates diffuse and specular local lighting at an intersection.
     * @param intersection the intersection being shaded
     * @param k accumulated contribution coefficient
     * @return local lighting color
     */
    private Color calcLocalEffects(Intersectable.Intersection intersection, Double3 k) {
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : _scene.lights) {
            if (!preprocessLightSource(intersection, lightSource)) continue;

            double lightDistance = lightSource.getDistance(intersection.point);
            Double3 ktr = transparency(intersection, lightSource, lightDistance);
            if (ktr.product(k).isLowerThan(MIN_CALC_COLOR_K)) continue;

            Color lightIntensity = lightSource.getIntensity(intersection.point).scale(ktr);
            color = color.add(
                    lightIntensity.scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
            );
        }
        return color;
    }

    /**
     * Calculates reflection and transparency global effects.
     * @param intersection the intersection being shaded
     * @param level remaining recursion depth
     * @param k accumulated contribution coefficient
     * @return global effects color
     */
    private Color calcGlobalEffects(Intersectable.Intersection intersection, int level, Double3 k) {
        Color result = Color.BLACK;
        Double3 kR = intersection.material.kR;
        Double3 kT = intersection.material.kT;

        if (kR != null && !kR.equals(Double3.ZERO)) {
            result = result.add(calcGlobalEffect(constructReflectionRay(intersection), level, k, kR));
        }
        if (kT != null && !kT.equals(Double3.ZERO)) {
            result = result.add(calcGlobalEffect(constructTransparencyRay(intersection), level, k, kT));
        }
        return result;
    }

    /**
     * Calculates one recursive global effect along a secondary ray.
     * @param ray secondary ray
     * @param level remaining recursion depth
     * @param k accumulated contribution coefficient
     * @param kx effect coefficient
     * @return color contribution of the secondary ray
     */
    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
        Double3 nextK = k.product(kx);
        if (nextK.isLowerThan(MIN_CALC_COLOR_K)) return Color.BLACK;

        var intersections = _scene.geometries.calcIntersections(ray);
        var closest = ray.findClosestIntersection(intersections);

        if (closest == null) return _scene.background.scale(kx);

        // Preprocess the recursive hit before calling calcColor on it to prevent null cached data.
        if (!preprocessIntersection(closest, ray.direction())) return Color.BLACK;

        return calcColor(closest, level - 1, nextK).scale(kx);
    }

    /**
     * Calculates transparency attenuation between an intersection and a light.
     * @param intersection the shaded intersection
     * @param light the tested light source
     * @param maxDistance maximum distance to the light source
     * @return accumulated transparency coefficient
     */
    private Double3 transparency(Intersectable.Intersection intersection, LightSource light, double maxDistance) {
        Ray shadowRay = new Ray(intersection.point, light.getL(intersection.point).scale(-1), intersection.normal);
        var hits = _scene.geometries.calcIntersections(shadowRay, maxDistance);
        if (hits == null) return Double3.ONE;

        Double3 kTr = Double3.ONE;
        for (var hit : hits) {
            kTr = kTr.product(hit.material.kT);
            if (kTr.isLowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO;
        }
        return kTr;
    }

    // --- Helper Methods ---

    /**
     * Prepares cached intersection data for shading.
     * @param intersection the intersection to prepare
     * @param v ray direction at the intersection
     * @return false when the ray is tangent to the surface
     */
    private boolean preprocessIntersection(Intersectable.Intersection intersection, Vector v) {
        intersection.v = v;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return intersection.vNormal != 0;
    }

    /**
     * Prepares cached light data for local shading.
     * @param intersection the intersection to prepare
     * @param light light source to evaluate
     * @return true if the light and view are on the same side of the surface
     */
    private boolean preprocessLightSource(Intersectable.Intersection intersection, LightSource light) {
        if (light == null) return false;

        intersection.light = light;
        intersection.l = light.getL(intersection.point);

        if (intersection.l == null || intersection.normal == null) return false;

        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.lNormal * intersection.vNormal > 0;
    }

    /**
     * Calculates the diffuse coefficient for the current light.
     * @param intersection the intersection being shaded
     * @return diffuse coefficient
     */
    private Double3 calcDiffuse(Intersectable.Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Calculates the specular coefficient for the current light.
     * @param intersection the intersection being shaded
     * @return specular coefficient
     */
    private Double3 calcSpecular(Intersectable.Intersection intersection) {
        Vector r = intersection.l
                .subtract(intersection.normal.scale(2 * intersection.lNormal))
                .normalize();

        double minusVR = alignZero(-intersection.v.dotProduct(r));

        return minusVR <= 0
                ? Double3.ZERO
                : intersection.material.kS.scale(
                Math.pow(minusVR, intersection.material.nShininess)
        );
    }
    /**
     * Constructs a reflected ray from an intersection.
     * @param intersection the source intersection
     * @return reflection ray
     */
    private Ray constructReflectionRay(Intersectable.Intersection intersection) {
        Vector v = intersection.v;
        Vector n = intersection.normal;
        return new Ray(intersection.point, v.subtract(n.scale(2 * v.dotProduct(n))), n);
    }

    /**
     * Constructs a transparency ray from an intersection.
     * @param intersection the source intersection
     * @return transparency ray
     */
    private Ray constructTransparencyRay(Intersectable.Intersection intersection) {
        return new Ray(intersection.point, intersection.v, intersection.normal);
    }
}
