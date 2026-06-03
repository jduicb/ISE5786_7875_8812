package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import primitives.Color;
import renderer.sampling.SamplePoint;
import renderer.sampling.SamplingArea;
import renderer.sampling.SamplingSettings;
import renderer.sampling.SamplingShape;

/**
 * Tests for {@link AdaptiveSuperSampler}.
 */
class AdaptiveSuperSamplerTests {

   /** Default constructor to satisfy documentation tools. */
   AdaptiveSuperSamplerTests() { /* Default constructor to satisfy documentation tools */ }

   /**
    * Verifies that a smooth region stops after corner and center samples.
    */
   @Test
   void testSmoothRegionStopsAfterFiveSamples() {
      AtomicInteger traces = new AtomicInteger();
      AdaptiveSuperSampler sampler = new AdaptiveSuperSampler(
            adaptiveArea(4, 1),
            sample -> {
               traces.incrementAndGet();
               return new Color(20, 20, 20);
            });

      assertEquals(new Color(20, 20, 20), sampler.samplePixel(),
            "Uniform regions should keep their uniform color");
      assertEquals(5, traces.get(),
            "A smooth region should trace only four corners and one center sample");
   }

   /**
    * Verifies that recursive subdivision reuses lattice samples shared by regions.
    */
   @Test
   void testRecursiveSamplingCachesSharedSampleLocations() {
      Set<String> visitedOffsets = new HashSet<>();
      AtomicInteger traces = new AtomicInteger();
      AdaptiveSuperSampler sampler = new AdaptiveSuperSampler(
            adaptiveArea(3, 0),
            sample -> {
               traces.incrementAndGet();
               visitedOffsets.add(sample.dx() + "," + sample.dy());
               double x = sample.dx();
               double color = x < 0 ? 0 : 100;
               return new Color(color, color, color);
            });

      sampler.samplePixel();

      assertEquals(visitedOffsets.size(), traces.get(),
            "Each adaptive lattice location should be traced at most once");
   }

   /**
    * Verifies that adaptive sampling respects the configured sampled area scale.
    */
   @Test
   void testAdaptiveOffsetsRespectSamplingAreaScale() {
      List<String> offsets = new java.util.ArrayList<>();
      AdaptiveSuperSampler sampler = new AdaptiveSuperSampler(
            adaptiveArea(new SamplingSettings(1, 1).setAreaScale(0.5), 2, 1, 2, 2),
            sample -> {
               offsets.add(sample.dx() + "," + sample.dy());
               return new Color(20, 20, 20);
            });

      sampler.samplePixel();

      assertEquals(Set.of("-0.25,0.25", "0.25,0.25", "-0.25,-0.25", "0.25,-0.25", "0.0,0.0"),
            new HashSet<>(offsets),
            "ASS should sample inside the configured half-sized sampling area");
   }

   /**
    * Verifies that square adaptive sampling uses the smaller physical pixel axis.
    */
   @Test
   void testAdaptiveOffsetsRespectSquareSamplingShape() {
      List<String> offsets = new java.util.ArrayList<>();
      AdaptiveSuperSampler sampler = new AdaptiveSuperSampler(
            adaptiveArea(new SamplingSettings(1, 1).setShape(SamplingShape.SQUARE), 2, 1, 4, 2),
            sample -> {
               offsets.add(sample.dx() + "," + sample.dy());
               return new Color(20, 20, 20);
            });

      sampler.samplePixel();

      assertEquals(Set.of("-0.25,0.5", "0.25,0.5", "-0.25,-0.5", "0.25,-0.5", "0.0,0.0"),
            new HashSet<>(offsets),
            "ASS square shape should shrink the wider axis to match the smaller pixel dimension");
   }

   /**
    * Creates a default adaptive area for sampler tests.
    * @param depth adaptive depth
    * @param tolerance adaptive color tolerance
    * @return adaptive sampling area
    */
   private static SamplingArea adaptiveArea(int depth, double tolerance) {
      return adaptiveArea(new SamplingSettings(1, 1), depth, tolerance, 1, 1);
   }

   /**
    * Creates an adaptive area for sampler tests.
    * @param settings base settings
    * @param depth adaptive depth
    * @param tolerance adaptive color tolerance
    * @param pixelWidth pixel width
    * @param pixelHeight pixel height
    * @return adaptive sampling area
    */
   private static SamplingArea adaptiveArea(
         SamplingSettings settings,
         int depth,
         double tolerance,
         double pixelWidth,
         double pixelHeight) {
      return SamplingArea.fromPixel(settings
            .setAdaptiveDepth(depth)
            .setAdaptiveColorTolerance(tolerance)
            .setAdaptiveEnabled(true), pixelWidth, pixelHeight);
   }
}
