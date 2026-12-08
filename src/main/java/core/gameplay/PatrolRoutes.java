package core.gameplay;

import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PatrolRoutes {
    public record Route(List<Point2D> points, boolean detectThroughWalls) {}
    private record Tile(int column, int row) {}

    private final int tileSize;
    private final Map<Tile, Route> routes = new HashMap<>();

    private PatrolRoutes(int tileSize) {
        this.tileSize = tileSize;
    }

    public static PatrolRoutes load(int tileSize) {
        PatrolRoutes result = new PatrolRoutes(tileSize);

        try (var input = PatrolRoutes.class.getResourceAsStream(
                "/assets/levels/patrols.tmx")) {
            if (input == null) {
                return result;
            }

            var factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl", true);
            var groups = factory.newDocumentBuilder().parse(input)
                    .getElementsByTagName("objectgroup");

            for (int i = 0; i < groups.getLength(); i++) {
                Element group = (Element) groups.item(i);
                if (!"GuardPatrols".equals(group.getAttribute("name"))) {
                    continue;
                }

                if (number(group, "offsetx") != 0 || number(group, "offsety") != 0) {
                    throw new IllegalArgumentException("GuardPatrols needs zero layer offset");
                }

                var objects = group.getElementsByTagName("object");
                for (int j = 0; j < objects.getLength(); j++) {
                    result.add((Element) objects.item(j));
                }
            }

            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Could not load patrols.tmx", e);
        }
    }

    public Route forGuard(Entity guard) {
        return routes.getOrDefault(tileAt(guard.getCenter()),
                new Route(List.of(guard.getCenter()), false));
    }

    private void add(Element object) {
        var lines = object.getElementsByTagName("polyline");
        if (lines.getLength() == 0) {
            return;
        }
        if (number(object, "rotation") != 0) {
            throw new IllegalArgumentException("Patrol polylines need zero rotation");
        }

        double x = number(object, "x");
        double y = number(object, "y");
        Element line = (Element) lines.item(0);
        List<Point2D> points = new ArrayList<>();

        for (String pair : line.getAttribute("points").trim().split("\\s+")) {
            String[] coordinates = pair.split(",");
            points.add(new Point2D(x + Double.parseDouble(coordinates[0]),
                                   y + Double.parseDouble(coordinates[1])));
        }

        boolean detectThroughWalls = false;
        var properties = object.getElementsByTagName("property");
        for (int i = 0; i < properties.getLength(); i++) {
            Element property = (Element) properties.item(i);
            if ("detectThroughWalls".equals(property.getAttribute("name"))) {
                detectThroughWalls = Boolean.parseBoolean(property.getAttribute("value"));
            }
        }

        Tile spawn = tileAt(points.getFirst());
        if (routes.putIfAbsent(spawn, new Route(List.copyOf(points), detectThroughWalls))
                != null) {
            throw new IllegalArgumentException("Multiple patrol routes start at " + spawn);
        }
    }

    private Tile tileAt(Point2D point) {
        return new Tile((int) Math.floor(point.getX() / tileSize),
                        (int) Math.floor(point.getY() / tileSize));
    }

    private static double number(Element element, String attribute) {
        String value = element.getAttribute(attribute);
        return value.isEmpty() ? 0 : Double.parseDouble(value);
    }
}