package primitives;

/**
 * Passive data structure describing surface material coefficients.
 */
public class Material {

   /** Ambient attenuation coefficient. */
   public Double3 kA = Double3.ONE;

   /** Diffuse attenuation coefficient. */
   public Double3 kD = Double3.ZERO;

   /** Specular attenuation coefficient. */
   public Double3 kS = Double3.ZERO;

    /** Reflection coefficient (RGB). */
    public Double3 kR = Double3.ZERO;

    /** Transparency (transmission) coefficient (RGB). */
    public Double3 kT = Double3.ZERO;

   /** Shininess exponent for specular highlights. */
   public int nShininess = 0;

   /**
    * Default constructor with standard material coefficients.
    */
   public Material() {}

   /**
    * Validates that a coefficient triad is non-negative in every channel.
    * @param value coefficient value
    * @param name coefficient name
    */
   private static void validateNonNegative(Double3 value, String name) {
      if (value == null) throw new IllegalArgumentException(name + " cannot be null");
      if (value._d1() < 0 || value._d2() < 0 || value._d3() < 0)
         throw new IllegalArgumentException(name + " must be non-negative");
   }

   /**
    * Sets the ambient attenuation coefficient.
    * @param kA the RGB attenuation coefficient
    * @return this material
    */
   public Material setKA(Double3 kA) {
      validateNonNegative(kA, "kA");
      this.kA = kA;
      return this;
   }

   /**
    * Sets the same ambient attenuation coefficient on all RGB channels.
    * @param kA the scalar attenuation coefficient
    * @return this material
    */
   public Material setKA(double kA) {
      return setKA(new Double3(kA));
   }

   /**
    * Sets the diffuse attenuation coefficient.
    * @param kD the RGB diffuse coefficient
    * @return this material
    */
   public Material setKD(Double3 kD) {
      validateNonNegative(kD, "kD");
      this.kD = kD;
      return this;
   }

   /**
    * Sets the same diffuse coefficient on all RGB channels.
    * @param kD the scalar diffuse coefficient
    * @return this material
    */
   public Material setKD(double kD) {
      return setKD(new Double3(kD));
   }

   /**
    * Sets the specular attenuation coefficient.
    * @param kS the RGB specular coefficient
    * @return this material
    */
   public Material setKS(Double3 kS) {
      validateNonNegative(kS, "kS");
      this.kS = kS;
      return this;
   }

   /**
    * Sets the reflection coefficient.
    * @param kR the RGB reflection coefficient
    * @return this material
    */
   public Material setKR(Double3 kR) {
      validateNonNegative(kR, "kR");
      this.kR = kR;
      return this;
   }

   /**
    * Sets the same reflection coefficient on all RGB channels.
    * @param kR the scalar reflection coefficient
    * @return this material
    */
   public Material setKR(double kR) {
      return setKR(new Double3(kR));
   }

   /**
    * Sets the transparency coefficient.
    * @param kT the RGB transparency coefficient
    * @return this material
    */
   public Material setKT(Double3 kT) {
      validateNonNegative(kT, "kT");
      this.kT = kT;
      return this;
   }

   /**
    * Sets the same transparency coefficient on all RGB channels.
    * @param kT the scalar transparency coefficient
    * @return this material
    */
   public Material setKT(double kT) {
      return setKT(new Double3(kT));
   }

   /**
    * Sets the same specular coefficient on all RGB channels.
    * @param kS the scalar specular coefficient
    * @return this material
    */
   public Material setKS(double kS) {
      return setKS(new Double3(kS));
   }

   /**
    * Sets the shininess exponent.
    * @param nShininess the shininess exponent
    * @return this material
    */
   public Material setShininess(int nShininess) {
      this.nShininess = nShininess;
      return this;
   }
}
