package primitives;

/**
 * Passive data structure describing surface material coefficients.
 */
public class Material {

   /** Ambient attenuation coefficient. */
   public Double3 kA = Double3.ONE;

   /**
    * Sets the ambient attenuation coefficient.
    * @param kA the RGB attenuation coefficient
    * @return this material
    */
   public Material setKA(Double3 kA) {
      if (kA == null) throw new IllegalArgumentException("kA cannot be null");
      this.kA = kA;
      return this;
   }

   /**
    * Sets the same ambient attenuation coefficient on all RGB channels.
    * @param kA the scalar attenuation coefficient
    * @return this material
    */
   public Material setKA(double kA) {
      this.kA = new Double3(kA);
      return this;
   }
}
