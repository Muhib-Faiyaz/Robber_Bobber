package core.gameplay;

import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.component.Component;

import core.entity.Kind;
import core.entity.SpriteComponent;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import static com.almasb.fxgl.dsl.FXGL.getb;
import static com.almasb.fxgl.dsl.FXGL.play;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static com.almasb.fxgl.dsl.FXGL.getGameWorld;

/** PATROL -> player inside beam -> CHASE -> RETURN (retraces its steps) -> PATROL. */
public class GuardBrain extends Component {
    private static final double RANGE = 240, PATROL_SPEED = 95, CHASE_SPEED = 250, MAX_CHASE_TIME = 4;
    private static final double HALF_ANGLE = Math.toRadians(24);
    private static final int RAYS = 16;

    private enum State { PATROL, ALERT ,CHASE, RETURN }
    private final Entity target;
    private final WallMovement movement;
    private final List<Point2D> route;
    private final Polygon light = new Polygon();
    private final ArrayDeque<Point2D> trail = new ArrayDeque<>();

    private List<Rectangle2D> walls;
    private State state = State.PATROL;
    private Point2D bounce = new Point2D(1, 0); // used only when the guard has no route
    private Point2D lastSeen;
    private int waypoint, direction = 1;
    private double facing, chaseTime, alertTime;
    

    public GuardBrain(Entity target, WallMovement movement, PatrolRoutes.Route route) {
        this.target = target;
        this.movement = movement;
        this.route = route.points();
    }

    @Override
    public void onAdded() {
        walls = getGameWorld().getEntitiesByType(Kind.WALL).stream()
                .map(w -> new Rectangle2D(w.getX(), w.getY(), w.getInt("width"), w.getInt("height")))
                .toList();
        entity.getViewComponent().addChild(light);
    }

    @Override
    public void onUpdate(double tpf) {

        SpriteComponent sprite = entity.getComponent(SpriteComponent.class);

        if (getb("finished")) {
            sprite.setMoving(false);
            return;
        }
        
        double dt = Math.min(tpf, 0.05);
        updateBeam();
        Point2D player = target.getCenter();
        boolean sees = light.contains(player.subtract(entity.getX(), entity.getY()));
        light.setFill(Color.rgb(255, state == State.PATROL ? 200 : 30, 40, 0.30));
        
        Point2D before = pos();

        switch (state) {
            case PATROL -> {
                if (sees) {
                    lastSeen = player;
                    alertTime = 0;
                    state = State.ALERT;
                    play("guardSpot.wav");
                } else {
                    patrol(dt);
                }
            }
            case ALERT -> {
                if (sees) {
                    lastSeen = player;
                }

                alertTime += dt;

                if (alertTime >= 0.3) {
                    chaseTime = 0;
                    state = State.CHASE;
                }
}
            case CHASE -> chase(player, sees, dt);
            case RETURN -> retrace();
        }

        Point2D displacement = pos().subtract(before);
        sprite.updateMotion(displacement.getX(), displacement.getY());
    }

    // Start (or keep) chasing, heading for this spot. Used by the beam and by the laser.
    void alarm(Point2D spot) {
        if (state != State.CHASE) { state = State.CHASE; chaseTime = 0; }
        lastSeen = spot;
    }

    private void chase(Point2D player, boolean sees, double dt) {

        if (sees) lastSeen = player;
        Point2D before = pos();
        walk(lastSeen, CHASE_SPEED * dt);
        double moved = before.distance(pos());
        chaseTime += dt;
        if (moved > 0.001) trail.push(before);
        if (moved < 0.001 || chaseTime >= MAX_CHASE_TIME || entity.getCenter().distance(lastSeen) < 2) {
            state = State.RETURN;
        }
    }

    // Walk back through the exact positions the chase used, so no pathfinding is needed.
    private void retrace() {
        if (trail.isEmpty()) {
            state = State.PATROL;
            return;
        }
        Point2D back = trail.pop();
        facing = Math.atan2(back.getY() - entity.getY(), back.getX() - entity.getX());
        entity.setPosition(back.getX(), back.getY());
    }

    private void patrol(double dt) {
        double step = PATROL_SPEED * dt;
        if (route.size() < 2) { // shortcut: no Tiled route, so pace along x and turn at walls
            Point2D before = pos();
            walk(entity.getCenter().add(bounce.multiply(100)), step);
            if (before.distance(pos()) < 0.001) bounce = bounce.multiply(-1);
            return;
        }
        walk(route.get(waypoint), step);
        if (entity.getCenter().distance(route.get(waypoint)) < 0.5) {
            if (waypoint + direction < 0 || waypoint + direction >= route.size()) direction = -direction;
            waypoint += direction;
        }
    }

    private void walk(Point2D dest, double maxStep) {
        Point2D delta = dest.subtract(entity.getCenter());
        double dist = delta.magnitude();
        if (dist < 0.001) return;
        facing = Math.atan2(delta.getY(), delta.getX());
        Point2D step = delta.multiply(Math.min(maxStep, dist) / dist);
        movement.move(entity, step.getX(), step.getY());
    }

    private Point2D pos() {
        return new Point2D(entity.getX(), entity.getY());
    }

    // The beam is a fan of rays that stop at walls. It is both the picture and the detection area.
    private void updateBeam() {
        Point2D c = entity.getCenter();
        List<Rectangle2D> near = walls.stream()
                .filter(w -> w.getMinX() < c.getX() + RANGE && w.getMaxX() > c.getX() - RANGE
                        && w.getMinY() < c.getY() + RANGE && w.getMaxY() > c.getY() - RANGE)
                .toList();
        double ox = c.getX() - entity.getX(), oy = c.getY() - entity.getY();
        List<Double> points = new ArrayList<>(List.of(ox, oy));
        for (int i = 0; i <= RAYS; i++) {
            double a = facing - HALF_ANGLE + 2 * HALF_ANGLE * i / RAYS;
            double d = 0;
            while (d < RANGE && !inWall(near, c.getX() + Math.cos(a) * d, c.getY() + Math.sin(a) * d)) {
                d += 4;
            }
            points.add(ox + Math.cos(a) * d);
            points.add(oy + Math.sin(a) * d);
        }
        light.getPoints().setAll(points);
    }

    private static boolean inWall(List<Rectangle2D> walls, double x, double y) {
        return walls.stream().anyMatch(w -> w.contains(x, y));
    }

    public boolean isChasing() {
    return state == State.CHASE;
    }
}