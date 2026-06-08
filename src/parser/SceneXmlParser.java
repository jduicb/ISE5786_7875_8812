package parser;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import scene.Scene;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.File;

/**
 * Parses an XML file to construct a Scene object.
 * Follows SRP by strictly isolating parsing logic from rendering logic.
 */
public class SceneXmlParser {

    /**
     * Constructs a scene XML parser.
     */
    public SceneXmlParser() {
    }

    /**
     * Parses the XML scene descriptor and builds a Scene.
     * @param filePath the relative path to the XML file
     * @return a fully populated Scene object
     */
    public static Scene parse(String filePath) {
        try {
            File xmlFile = new File(filePath);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            // 1. Initialize Scene with name
            String sceneName = doc.getDocumentElement().getAttribute("name");
            Scene scene = new Scene(sceneName);

            // 2. Parse Background Color
            NodeList bgList = doc.getElementsByTagName("background");
            if (bgList.getLength() > 0) {
                Element bg = (Element) bgList.item(0);
                scene.setBackground(new Color(
                        Double.parseDouble(bg.getAttribute("r")),
                        Double.parseDouble(bg.getAttribute("g")),
                        Double.parseDouble(bg.getAttribute("b"))
                ));
            }

            // 3. Parse Ambient Light
            NodeList ambientList = doc.getElementsByTagName("ambientLight");
            if (ambientList.getLength() > 0) {
                Element al = (Element) ambientList.item(0);
                scene.setAmbientLight(new AmbientLight(new Color(
                        Double.parseDouble(al.getAttribute("r")),
                        Double.parseDouble(al.getAttribute("g")),
                        Double.parseDouble(al.getAttribute("b"))
                )));
            }

            // 4. Parse Geometries and Materials
            parseGeometries(doc, scene);

            // 5. Parse External Lights (Stage 7)
            parseLights(doc, scene);

            return scene;

        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse XML scene file: " + filePath, e);
        }
    }

    /**
     * Parses geometry elements from the XML document into the scene.
     * @param doc XML document to read
     * @param scene scene that receives parsed geometries
     */
    private static void parseGeometries(Document doc, Scene scene) {
        // Parse Spheres
        NodeList spheres = doc.getElementsByTagName("sphere");
        for (int i = 0; i < spheres.getLength(); i++) {
            Element el = (Element) spheres.item(i);
            Sphere s = new Sphere(
                    new Point(Double.parseDouble(el.getAttribute("cx")), Double.parseDouble(el.getAttribute("cy")), Double.parseDouble(el.getAttribute("cz"))),
                    Double.parseDouble(el.getAttribute("radius"))
            );
            applyGeometryProperties(s, el);
            scene.geometries.add(s);
        }

        // Parse Triangles (Assuming standard vertex structure for simplicity)
        NodeList triangles = doc.getElementsByTagName("triangle");
        // ... Triangle parsing logic (you can add this based on your exact XML triangle structure) ...
    }

    /**
     * Applies emission and material attributes from an XML element to a geometry.
     * @param geom geometry to update
     * @param el XML element containing geometry attributes
     */
    private static void applyGeometryProperties(geometries.api.Geometry geom, Element el) {
        // Apply Emission Color if present
        if (!el.getAttribute("r").isEmpty() && !el.getAttribute("g").isEmpty() && !el.getAttribute("b").isEmpty()) {
            geom.setEmission(new Color(
                    Double.parseDouble(el.getAttribute("r")),
                    Double.parseDouble(el.getAttribute("g")),
                    Double.parseDouble(el.getAttribute("b"))
            ));
        }

        // Apply Material Properties if present
        Material material = new Material();
        if (!el.getAttribute("kA").isEmpty()) material.setKA(Double.parseDouble(el.getAttribute("kA")));
        if (!el.getAttribute("kD").isEmpty()) material.setKD(Double.parseDouble(el.getAttribute("kD")));
        if (!el.getAttribute("kS").isEmpty()) material.setKS(Double.parseDouble(el.getAttribute("kS")));
        if (!el.getAttribute("nShininess").isEmpty()) material.setShininess(Integer.parseInt(el.getAttribute("nShininess")));
        geom.setMaterial(material);
    }

    /**
     * Parses light elements from the XML document into the scene.
     * @param doc XML document to read
     * @param scene scene that receives parsed lights
     */
    private static void parseLights(Document doc, Scene scene) {
        // Parse Spot Lights
        NodeList spotLights = doc.getElementsByTagName("spotLight");
        for (int i = 0; i < spotLights.getLength(); i++) {
            Element el = (Element) spotLights.item(i);
            Color color = new Color(Double.parseDouble(el.getAttribute("r")), Double.parseDouble(el.getAttribute("g")), Double.parseDouble(el.getAttribute("b")));
            Point pos = new Point(Double.parseDouble(el.getAttribute("px")), Double.parseDouble(el.getAttribute("py")), Double.parseDouble(el.getAttribute("pz")));
            Vector dir = new Vector(Double.parseDouble(el.getAttribute("dx")), Double.parseDouble(el.getAttribute("dy")), Double.parseDouble(el.getAttribute("dz")));

            SpotLight sl = new SpotLight(color, pos, dir);
            if (!el.getAttribute("kC").isEmpty()) sl.setKc(Double.parseDouble(el.getAttribute("kC")));
            if (!el.getAttribute("kL").isEmpty()) sl.setKl(Double.parseDouble(el.getAttribute("kL")));
            if (!el.getAttribute("kQ").isEmpty()) sl.setKq(Double.parseDouble(el.getAttribute("kQ")));
            if (!el.getAttribute("narrowBeam").isEmpty()) sl.setNarrowBeam(Integer.parseInt(el.getAttribute("narrowBeam")));
            scene.lights.add(sl);
        }

        // You can add parsing loops for directionalLight and pointLight here using the same pattern!
    }
}
