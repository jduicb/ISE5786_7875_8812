package scene;

import geometries.impl.Geometries;
import lighting.AmbientLight;
import primitives.Color;

/**
 * Passive data structure representing a 3D scene.
 * <p>
 * All fields are {@code public}. Setters return {@code this} for method chaining.
 */
public class Scene {

    /** Scene name. */
    public String name;

    /** Background color (default: black). */
    public Color background = Color.BLACK;

    /** Ambient light (default: none). */
    public AmbientLight ambientLight = AmbientLight.NONE;

    /** Scene geometries (default: empty collection). */
    public Geometries geometries = new Geometries();

    /**
     * Constructs a scene with the given name.
     * @param name the scene name
     */
    public Scene(String name) {
        this.name = name;
    }

    /**
     * Sets the background color.
     * @param background the background color
     * @return this scene
     */
    public Scene setBackground(Color background) {
        this.background = background;
        return this;
    }

    /**
     * Sets the ambient light.
     * @param ambientLight the ambient light
     * @return this scene
     */
    public Scene setAmbientLight(AmbientLight ambientLight) {
        this.ambientLight = ambientLight;
        return this;
    }

    /**
     * Sets the geometry collection.
     * @param geometries the geometries to use
     * @return this scene
     */
    public Scene setGeometries(Geometries geometries) {
        this.geometries = geometries;
        return this;
    }
}
