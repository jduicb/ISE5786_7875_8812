package primitives;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Color}.
 */
class ColorTests {

   /** Default constructor to satisfy documentation tools. */
   ColorTests() { /* Default constructor to satisfy documentation tools */ }

   /**
    * Verifies maximum-channel color distance without clamping to 0-255.
    */
   @Test
   void testDifferenceUsesMaximumRgbComponentDistance() {
      Color c1 = new Color(100, 120, 130);
      Color c2 = new Color(105, 118, 140);

      assertEquals(10, c1.difference(c2), 1e-10,
            "Color difference should be the largest absolute RGB component difference");
   }
}
