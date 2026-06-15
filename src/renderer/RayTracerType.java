package renderer;

/**
 * Enumerates the available ray tracing strategies.
 * <p>
 * Used to select which ray tracer implementation the renderer should use.
 */
public enum RayTracerType {
   /**
    * A basic ray tracer.
    */
   SIMPLE,

   /**
    * Reserved grid-acceleration tracer type.
    * <p>
    * The current camera builder rejects this type until a matching
    * implementation is added.
    * </p>
    */
   GRID
}
