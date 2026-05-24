package renderer;

import static primitives.Util.alignZero;

import geometries.api.Intersectable;
import lighting.LightSource;
import primitives.Color;
import primitives.Double3;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

class SimpleRayTracer extends RayTracerBase {

    private static final int MAX_CALC_COLOR_LEVEL = 10;
    private static final double MIN_CALC_COLOR_K = 0.001;
    private static final Double3 INITIAL_K = Double3.ONE;

    SimpleRayTracer(Scene scene) {
        super(scene);
    }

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

    private Color calcColor(Intersectable.Intersection intersection, int level, Double3 k) {
        Color color = calcLocalEffects(intersection, k);
        return level == 1 ? color : color.add(calcGlobalEffects(intersection, level, k));
    }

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

    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
        Double3 nextK = k.product(kx);
        if (nextK.isLowerThan(MIN_CALC_COLOR_K)) return Color.BLACK;

        var intersections = _scene.geometries.calcIntersections(ray);
        var closest = ray.findClosestIntersection(intersections);

        if (closest == null) return _scene.background.scale(kx);

        // Preprocess the recursive hit before calling calcColor on it — fixes NPE on reflected/refracted hits
        if (!preprocessIntersection(closest, ray.direction())) return Color.BLACK;

        return calcColor(closest, level - 1, nextK).scale(kx);
    }

    private Double3 transparency(Intersectable.Intersection intersection, LightSource light, double maxDistance) {
        Ray shadowRay = new Ray(intersection.point, light.getL(intersection.point).scale(-1), intersection.normal);
        var hits = _scene.geometries.calcIntersections(shadowRay, maxDistance);
        if (hits == null) return Double3.ONE;

        Double3 kTr = Double3.ONE;
        java.util.Set<geometries.api.Geometry> seenGeometries = new java.util.HashSet<>();
        for (var hit : hits) {
            if (!seenGeometries.add(hit.geometry)) continue;
            kTr = kTr.product(hit.material.kT);
            if (kTr.isLowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO;
        }
        return kTr;
    }

    // --- Helper Methods ---

    // Returns false when the ray is tangent to the surface (vNormal == 0)
    private boolean preprocessIntersection(Intersectable.Intersection intersection, Vector v) {
        intersection.v = v;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return intersection.vNormal != 0;
    }

    private boolean preprocessLightSource(Intersectable.Intersection intersection, LightSource light) {
        if (light == null) return false;

        intersection.light = light;
        intersection.l = light.getL(intersection.point);

        if (intersection.l == null || intersection.normal == null) return false;

        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.lNormal * intersection.vNormal > 0;
    }

    private Double3 calcDiffuse(Intersectable.Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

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
    private Ray constructReflectionRay(Intersectable.Intersection intersection) {
        Vector v = intersection.v;
        Vector n = intersection.normal;
        return new Ray(intersection.point, v.subtract(n.scale(2 * v.dotProduct(n))), n);
    }

    private Ray constructTransparencyRay(Intersectable.Intersection intersection) {
        return new Ray(intersection.point, intersection.v, intersection.normal);
    }
}