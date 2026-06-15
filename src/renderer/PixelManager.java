package renderer;

/**
 * PixelManager is a helper class. It is used for multi-threading in the
 * renderer and for following up its progress.
 * <p>
 * A Camera uses one pixel manager object and several Pixel objects - one in
 * each thread.
 * </p>
 * @author Dan Zilberstein
 */
class PixelManager {
   /**
    * Immutable class for object containing allocated pixel (with its row and
    * column numbers).
    * @param col pixel column number
    * @param row pixel row number
    */
   record Pixel(int col, int row) {
   }

   /** Maximum rows of pixels. */
   private int                 maxRows       = 0;
   /** Maximum columns of pixels. */
   private int                 maxCols       = 0;
   /** Total amount of pixels in the generated image. */
   private long                totalPixels   = 0L;

   /** Currently processed row of pixels. */
   private volatile int        cRow          = 0;
   /** Currently processed column of pixels. */
   private volatile int        cCol          = -1;
   /** Amount of pixels that have been processed. */
   private volatile long       pixels        = 0L;
   /** Last printed progress update percentage. */
   private volatile int        lastPrinted   = 0;

   /** Flag of debug printing of progress percentage. */
   private boolean             print         = false;
   /** Progress percentage printing interval. */
   private long                printInterval = 100L;
   /** Printing format. */
   private static final String PRINT_FORMAT  = "%5.1f%%\r";
   /** Mutual exclusion object for synchronizing next pixel allocation. */
   private final Object        mutexNext     = new Object();
   /** Mutual exclusion object for printing progress percentage. */
   private final Object        mutexPixels   = new Object();

   /**
    * Initializes pixel manager data for multi-threading.
    * @param maxRows  the amount of pixel rows
    * @param maxCols  the amount of pixel columns
    * @param interval progress print interval in percent, 0 if printing is not required
    */
   PixelManager(int maxRows, int maxCols, double... interval) {
      if (interval.length > 1) throw new IllegalArgumentException("only up to one interval argument is allowed");
      this.maxRows  = maxRows;
      this.maxCols  = maxCols;
      totalPixels   = (long) maxRows * maxCols;
      printInterval = interval.length == 0 ? printInterval : (long) (interval[0] * 10);
      print         = printInterval != 0;
      if (print) System.out.printf(PRINT_FORMAT, 0d);
   }

   /**
    * Provides the next available pixel in a thread-safe way.
    * @return next pixel, or {@code null} if no pixels remain
    */
   Pixel nextPixel() {
      synchronized (mutexNext) {
         if (cRow == maxRows) return null;

         ++cCol;
         if (cCol < maxCols)
            return new Pixel(cCol, cRow);

         cCol = 0;
         ++cRow;
         if (cRow < maxRows)
            return new Pixel(cCol, cRow);
      }
      return null;
   }

   /**
    * Marks one pixel as completed and prints progress when the configured
    * percentage interval has been reached.
    */
   void pixelDone() {
      boolean flag       = false;
      int     percentage = 0;
      synchronized (mutexPixels) {
         ++pixels;
         if (print) {
            percentage = (int) (1000L * pixels / totalPixels);
            if (percentage - lastPrinted >= printInterval) {
               lastPrinted = percentage;
               flag        = true;
            }
         }
         if (flag) System.out.printf(PRINT_FORMAT, percentage / 10d);
      }
   }
}
