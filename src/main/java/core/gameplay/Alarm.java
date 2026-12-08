package core.gameplay;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import static com.almasb.fxgl.dsl.FXGL.addUINode;
import static com.almasb.fxgl.dsl.FXGL.getAppHeight;
import static com.almasb.fxgl.dsl.FXGL.getAppWidth;
import static com.almasb.fxgl.dsl.FXGL.play;
import static com.almasb.fxgl.dsl.FXGL.removeUINode;
import static com.almasb.fxgl.dsl.FXGL.runOnce;

import com.almasb.fxgl.time.TimerAction;




public final class Alarm {

    private static boolean on;
    private static Rectangle tint;
    private static FadeTransition pulse;
    private static TimerAction timeout;


    static final double DURATION = 7;


    private Alarm() { }

    static boolean isOn() {
        return on;
    }

    static void trigger() {
    if (on) return;

    on = true;
    play("Alarm.wav");

    tint = new Rectangle(getAppWidth(), getAppHeight(), Color.RED);
    tint.setMouseTransparent(true);

    pulse = new FadeTransition(Duration.seconds(0.4), tint);
    pulse.setFromValue(0.10);
    pulse.setToValue(0.30);
    pulse.setAutoReverse(true);
    pulse.setCycleCount(Animation.INDEFINITE);

    addUINode(tint);
    pulse.play();

    timeout = runOnce(Alarm::reset, Duration.seconds(DURATION));
}

    public static void reset() {
        on = false;

        if (timeout != null) {
            timeout.expire();
            timeout = null;
        }

        if (pulse != null) {
            pulse.stop();
            pulse = null;
        }

        if (tint != null) {
            removeUINode(tint);
            tint = null;
        }
}
}