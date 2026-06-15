package primitives;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Material} validation.
 */
class MaterialTests {

   /** Default constructor to satisfy documentation tools. */
   MaterialTests() { /* Default constructor to satisfy documentation tools */ }

   /**
    * Verifies that material attenuation coefficients cannot be negative.
    */
   @Test
   void testMaterialRejectsNegativeCoefficients() {
      Material material = new Material();

      assertThrows(IllegalArgumentException.class,
            () -> material.setKA(new Double3(-0.1, 0, 0)),
            "kA should reject negative RGB coefficients");
      assertThrows(IllegalArgumentException.class,
            () -> material.setKD(-0.1),
            "kD should reject negative scalar coefficients");
      assertThrows(IllegalArgumentException.class,
            () -> material.setKS(new Double3(0, -0.1, 0)),
            "kS should reject negative RGB coefficients");
      assertThrows(IllegalArgumentException.class,
            () -> material.setKR(-0.1),
            "kR should reject negative scalar coefficients");
      assertThrows(IllegalArgumentException.class,
            () -> material.setKT(new Double3(0, 0, -0.1)),
            "kT should reject negative RGB coefficients");
   }
}
