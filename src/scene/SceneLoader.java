package scene;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import primitives.Color;
import primitives.Point;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Loads a {@link Scene} from an XML or JSON file.
 * <p>
 * Currently supports {@code sphere} and {@code triangle} geometry elements.
 * The switch-based dispatch in each format's geometry section is the natural
 * extension point for adding planes, polygons, cylinders, lights, and
 * materials in future stages.
 * <p>
 * XML files are read from {@code <project-root>/xml/}.
 * JSON files are read from {@code <project-root>/json/}.
 */
public class SceneLoader {

    private static final String XML_DIR  = System.getProperty("user.dir") + "/xml/";
    private static final String JSON_DIR = System.getProperty("user.dir") + "/json/";

    private SceneLoader() {}

    /**
     * Loads a scene from an XML file.
     * @param  fileName file name without the {@code .xml} extension
     * @return          populated scene
     */
    public static Scene fromXml(String fileName) {
        String path = XML_DIR + fileName + ".xml";
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder       = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(path));
            doc.getDocumentElement().normalize();

            Element root = doc.getDocumentElement();
            String  name = root.getAttribute("name");
            Scene   scene = new Scene(name.isEmpty() ? "Loaded" : name);

            applyXmlBackground(scene, root);
            applyXmlAmbientLight(scene, root);
            applyXmlGeometries(scene, root);

            return scene;
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse XML scene: " + path, e);
        }
    }

    /**
     * Loads a scene from a JSON file.
     * @param  fileName file name without the {@code .json} extension
     * @return          populated scene
     */
    @SuppressWarnings("unchecked")
    public static Scene fromJson(String fileName) {
        String path = JSON_DIR + fileName + ".json";
        try {
            String            content = Files.readString(Path.of(path));
            Map<String,Object> root   = (Map<String,Object>) parseJsonValue(content, new int[]{0});

            Scene scene = new Scene((String) root.getOrDefault("name", "Loaded"));

            if (root.containsKey("background"))
                scene.setBackground(colorFromMap((Map<String,Object>) root.get("background")));

            if (root.containsKey("ambientLight"))
                scene.setAmbientLight(
                    new AmbientLight(colorFromMap((Map<String,Object>) root.get("ambientLight"))));

            if (root.containsKey("geometries"))
                for (Object item : (List<Object>) root.get("geometries"))
                    addJsonGeometry(scene, (Map<String,Object>) item);

            return scene;
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse JSON scene: " + path, e);
        }
    }

    // ── XML helpers ───────────────────────────────────────────────────────────

    private static void applyXmlBackground(Scene scene, Element root) {
        NodeList nodes = root.getElementsByTagName("background");
        if (nodes.getLength() > 0)
            scene.setBackground(colorFromElement((Element) nodes.item(0)));
    }

    private static void applyXmlAmbientLight(Scene scene, Element root) {
        NodeList nodes = root.getElementsByTagName("ambientLight");
        if (nodes.getLength() > 0)
            scene.setAmbientLight(new AmbientLight(colorFromElement((Element) nodes.item(0))));
    }

    private static void applyXmlGeometries(Scene scene, Element root) {
        NodeList containers = root.getElementsByTagName("geometries");
        if (containers.getLength() == 0) return;
        NodeList children = containers.item(0).getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() != Node.ELEMENT_NODE) continue;
            Element el = (Element) children.item(i);
            switch (el.getTagName()) {
                case "sphere"   -> scene.geometries.add(parseSphereXml(el));
                case "triangle" -> scene.geometries.add(parseTriangleXml(el));
                // Future: plane, polygon, cylinder, ...
            }
        }
    }

    private static Sphere parseSphereXml(Element el) {
        return new Sphere(
            new Point(dattr(el, "cx"), dattr(el, "cy"), dattr(el, "cz")),
            dattr(el, "radius"));
    }

    private static Triangle parseTriangleXml(Element el) {
        NodeList v = el.getElementsByTagName("vertex");
        return new Triangle(vertexPoint((Element) v.item(0)),
                            vertexPoint((Element) v.item(1)),
                            vertexPoint((Element) v.item(2)));
    }

    private static Point vertexPoint(Element el) {
        return new Point(dattr(el, "x"), dattr(el, "y"), dattr(el, "z"));
    }

    private static Color colorFromElement(Element el) {
        return new Color(dattr(el, "r"), dattr(el, "g"), dattr(el, "b"));
    }

    private static double dattr(Element el, String name) {
        return Double.parseDouble(el.getAttribute(name));
    }

    // ── JSON geometry helpers ─────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static void addJsonGeometry(Scene scene, Map<String,Object> geo) {
        switch ((String) geo.get("type")) {
            case "sphere" -> scene.geometries.add(new Sphere(
                    pointFromMap((Map<String,Object>) geo.get("center")),
                    num(geo.get("radius"))));
            case "triangle" -> scene.geometries.add(new Triangle(
                    pointFromMap((Map<String,Object>) geo.get("p0")),
                    pointFromMap((Map<String,Object>) geo.get("p1")),
                    pointFromMap((Map<String,Object>) geo.get("p2"))));
            // Future: plane, polygon, cylinder, ...
        }
    }

    private static Color colorFromMap(Map<String,Object> m) {
        return new Color(num(m.get("r")), num(m.get("g")), num(m.get("b")));
    }

    private static Point pointFromMap(Map<String,Object> m) {
        return new Point(num(m.get("x")), num(m.get("y")), num(m.get("z")));
    }

    private static double num(Object o) { return ((Number) o).doubleValue(); }

    // ── Minimal recursive-descent JSON parser ─────────────────────────────────

    private static Object parseJsonValue(String src, int[] pos) {
        skipWs(src, pos);
        char c = src.charAt(pos[0]);
        return switch (c) {
            case '{'  -> parseJsonObject(src, pos);
            case '['  -> parseJsonArray(src, pos);
            case '"'  -> parseJsonString(src, pos);
            case 't'  -> { pos[0] += 4; yield Boolean.TRUE; }
            case 'f'  -> { pos[0] += 5; yield Boolean.FALSE; }
            case 'n'  -> { pos[0] += 4; yield null; }
            default   -> parseJsonNumber(src, pos);
        };
    }

    private static Map<String,Object> parseJsonObject(String src, int[] pos) {
        Map<String,Object> map = new LinkedHashMap<>();
        pos[0]++;                            // '{'
        while (true) {
            skipWs(src, pos);
            char c = src.charAt(pos[0]);
            if (c == '}') { pos[0]++; break; }
            if (c == ',') { pos[0]++; continue; }
            String key = parseJsonString(src, pos);
            skipWs(src, pos); pos[0]++;      // ':'
            map.put(key, parseJsonValue(src, pos));
        }
        return map;
    }

    private static List<Object> parseJsonArray(String src, int[] pos) {
        List<Object> list = new ArrayList<>();
        pos[0]++;                            // '['
        while (true) {
            skipWs(src, pos);
            char c = src.charAt(pos[0]);
            if (c == ']') { pos[0]++; break; }
            if (c == ',') { pos[0]++; continue; }
            list.add(parseJsonValue(src, pos));
        }
        return list;
    }

    private static String parseJsonString(String src, int[] pos) {
        pos[0]++;                            // opening '"'
        StringBuilder sb = new StringBuilder();
        while (pos[0] < src.length()) {
            char c = src.charAt(pos[0]++);
            if (c == '"') break;
            if (c == '\\') {
                char esc = src.charAt(pos[0]++);
                sb.append(switch (esc) {
                    case 'n' -> '\n'; case 't' -> '\t'; case 'r' -> '\r';
                    default  -> esc;
                });
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static double parseJsonNumber(String src, int[] pos) {
        int start = pos[0];
        while (pos[0] < src.length() && "-0123456789.eE+".indexOf(src.charAt(pos[0])) >= 0)
            pos[0]++;
        return Double.parseDouble(src.substring(start, pos[0]));
    }

    private static void skipWs(String src, int[] pos) {
        while (pos[0] < src.length() && Character.isWhitespace(src.charAt(pos[0])))
            pos[0]++;
    }
}
