package core.entity;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.texture.AnimatedTexture;
import com.almasb.fxgl.texture.AnimationChannel;
import javafx.scene.image.Image;
import javafx.util.Duration;

import static com.almasb.fxgl.dsl.FXGL.image;

public class SpriteComponent extends Component {
    private static final int FRAME_SIZE = 32;
    private static final int COLUMNS = 4;
    private static final double MIN_MOVEMENT = 0.001;

    private final AnimationChannel[] idle = new AnimationChannel[4];
    private final AnimationChannel[] walk = new AnimationChannel[4];
    private final AnimatedTexture sprite;

    private int facingRow;

    public SpriteComponent() {
        this("Thief spritesheet.png");
    }

    public SpriteComponent(String sheetName) {
        Image sheet = image(sheetName);

        for (int row = 0; row < 4; row++) {
            int firstFrame = row * COLUMNS;

            idle[row] = new AnimationChannel(
                    sheet, COLUMNS, FRAME_SIZE, FRAME_SIZE,
                    Duration.seconds(1), firstFrame, firstFrame
            );

            walk[row] = new AnimationChannel(
                    sheet, COLUMNS, FRAME_SIZE, FRAME_SIZE,
                    Duration.seconds(0.4), firstFrame, firstFrame + 3
            );
        }

        sprite = new AnimatedTexture(idle[0]);
        sprite.setSmooth(false);
    }

    @Override
    public void onAdded() {
        entity.getViewComponent().addChild(sprite);
        sprite.loopAnimationChannel(idle[0]);
    }

    public void updateMotion(double dx, double dy) {
        if (Math.hypot(dx, dy) < MIN_MOVEMENT) {
            setMoving(false);
            return;
        }

        if (Math.abs(dx) >= Math.abs(dy)) {
            facingRow = dx < 0 ? 1 : 2;
        } else {
            facingRow = dy < 0 ? 3 : 0;
        }

        setMoving(true);
    }

    public void setMoving(boolean moving) {
        AnimationChannel next = moving ? walk[facingRow] : idle[facingRow];

        if (sprite.getAnimationChannel() != next) {
            sprite.loopAnimationChannel(next);
        }
    }
}