package primitives;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Double3}.
 */
class Double3Tests {

   /** Default constructor to satisfy JavaDoc generator. */
   Double3Tests() { /* to satisfy JavaDoc generator */ }

   /**
    * Verifies that one significant channel is enough for a triad to remain above
    * a scalar threshold.
    */
   @Test
   void testIsGreaterThanScalarWhenAnyChannelIsAboveThreshold() {
      assertTrue(new Double3(0.002, 0, 0).isGreaterThan(0.001),
            "A single channel above the threshold should be considered significant");
      assertTrue(new Double3(0.001, 0, 0).isGreaterThan(0.001),
            "A channel equal to the threshold should be the exact inverse of isLowerThan");
      assertFalse(new Double3(0.0002, 0.0003, 0.0004).isGreaterThan(0.001),
            "No channel above the threshold should be considered insignificant");
   }

   /**
    * Verifies that one component greater than its matching component is enough
    * for component-wise significance.
    */
   @Test
   void testIsGreaterThanTriadWhenAnyChannelIsAboveThreshold() {
      assertTrue(new Double3(0.1, 0.2, 0.5).isGreaterThan(new Double3(0.2, 0.2, 0.4)),
            "A single channel above the matching threshold should be significant");
      assertTrue(new Double3(0.1, 0.2, 0.4).isGreaterThan(new Double3(0.2, 0.2, 0.4)),
            "A channel equal to its matching threshold should be the exact inverse of isLowerThan");
      assertFalse(new Double3(0.1, 0.19, 0.3).isGreaterThan(new Double3(0.2, 0.2, 0.4)),
            "No channel above the matching threshold should be insignificant");
   }
}
