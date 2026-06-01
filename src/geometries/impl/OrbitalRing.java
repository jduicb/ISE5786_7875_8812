package geometries.impl;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

/**
 * Volumetric ring made from overlapping sphere beads.
 * <p>
 * The ring lies in the X/Y plane, so it faces the default Stage 8 camera setup
 * like a sculptural torus without adding a new intersection algorithm.
 * </p>
 */
public class OrbitalRing extends Geometries {

    /**
     * Builds a bead-based orbital ring.
     *
     * @param center ring center
     * @param ringRadius distance from the center to each bead center
     * @param beadRadius radius of each bead sphere
     * @param segments number of bead spheres around the ring
     * @param emission emission color assigned to every bead
     * @param material material assigned to every bead
     */
    public OrbitalRing(
            Point center,
            double ringRadius,
            double beadRadius,
            int segments,
            Color emission,
            Material material) {

        if (center == null) throw new IllegalArgumentException("center cannot be null");
        if (emission == null) throw new IllegalArgumentException("emission cannot be null");
        if (material == null) throw new IllegalArgumentException("material cannot be null");
        if (ringRadius <= 0) throw new IllegalArgumentException("ringRadius must be positive");
        if (beadRadius <= 0) throw new IllegalArgumentException("beadRadius must be positive");
        if (segments < 3) throw new IllegalArgumentException("segments must be at least 3");

        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            Point beadCenter = center.add(new Vector(
                    ringRadius * Math.cos(angle),
                    ringRadius * Math.sin(angle),
                    0));

            add(new Sphere(beadCenter, beadRadius)
                    .setEmission(emission)
                    .setMaterial(material));
        }
    }
}
