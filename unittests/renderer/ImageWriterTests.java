package renderer;

import org.junit.jupiter.api.Test;
import primitives.Color;

/**
 * Tests for {@link ImageWriter}.
 */
class ImageWriterTests {

	/** Initializes the test class */
	ImageWriterTests() {}

    /** Width of the test image in pixels */
    private static final int   IMAGE_WIDTH       = 800;
    /** Height of the test image in pixels */
    private static final int   IMAGE_HEIGHT      = 500;
    /** Grid spacing in pixels */
    private static final int   GRID_SIZE         = 50;
    /** Color for grid lines */
    private static final Color GRID_COLOR        = new Color(255, 0, 0);
    /** Background color for non-grid pixels */
    private static final Color BACKGROUND_COLOR  = new Color(0, 0, 255);

    /**
     * Produces a blue 800×500 image with a red grid every 50 pixels.
     * Verifies that {@link ImageWriter#writeToImage(String)} writes a file without error.
     */
    @Test
    void testImageWriter() {
        ImageWriter imageWriter = new ImageWriter(IMAGE_WIDTH, IMAGE_HEIGHT);

        for (int i = 0; i < IMAGE_HEIGHT; i++)
            for (int j = 0; j < IMAGE_WIDTH; j++)
                imageWriter.writePixel(j, i, (i % GRID_SIZE == 0 || j % GRID_SIZE == 0)
                        ? GRID_COLOR : BACKGROUND_COLOR);

        imageWriter.writeToImage("testGrid");
    }
}
