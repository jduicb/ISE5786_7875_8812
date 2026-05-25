package renderer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link PixelManager}.
 */
class PixelManagerTests {

    /** Default constructor to satisfy documentation tools. */
    PixelManagerTests() { /* Default constructor to satisfy documentation tools */ }

    /**
     * Verifies that pixels are allocated in column,row order and that no pixel
     * is allocated twice.
     */
    @Test
    void testNextPixelAllocatesEveryPixelInColumnRowOrder() {
        PixelManager manager = new PixelManager(2, 3, 0);

        assertEquals(new PixelManager.Pixel(0, 0), manager.nextPixel(), "First pixel should be column 0 row 0");
        assertEquals(new PixelManager.Pixel(1, 0), manager.nextPixel(), "Second pixel should advance column");
        assertEquals(new PixelManager.Pixel(2, 0), manager.nextPixel(), "Third pixel should finish first row");
        assertEquals(new PixelManager.Pixel(0, 1), manager.nextPixel(), "Fourth pixel should move to next row");
        assertEquals(new PixelManager.Pixel(1, 1), manager.nextPixel(), "Fifth pixel should advance column");
        assertEquals(new PixelManager.Pixel(2, 1), manager.nextPixel(), "Sixth pixel should finish second row");
        assertNull(manager.nextPixel(), "No pixel should remain after all pixels were allocated");
    }

    /**
     * Verifies that every pixel is returned once when consumed until exhaustion.
     */
    @Test
    void testNextPixelHasNoDuplicates() {
        PixelManager manager = new PixelManager(3, 4, 0);
        Set<PixelManager.Pixel> pixels = new HashSet<>();

        PixelManager.Pixel pixel;
        while ((pixel = manager.nextPixel()) != null) {
            pixels.add(pixel);
        }

        assertEquals(12, pixels.size(), "A 3x4 image should allocate exactly 12 unique pixels");
    }

    /**
     * Verifies that progress updates can be called once per completed pixel.
     */
    @Test
    void testPixelDoneAcceptsAllRenderedPixels() {
        PixelManager manager = new PixelManager(2, 2, 0);

        assertDoesNotThrow(() -> {
            for (int i = 0; i < 4; i++) {
                manager.pixelDone();
            }
        }, "pixelDone should support one completion update per rendered pixel");
    }
}
