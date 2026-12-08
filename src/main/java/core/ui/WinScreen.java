package core.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

import static com.almasb.fxgl.dsl.FXGL.addUINode;
import static com.almasb.fxgl.dsl.FXGL.getAppHeight;
import static com.almasb.fxgl.dsl.FXGL.getAppWidth;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class WinScreen {

    private MediaPlayer music;


    public void show(boolean hasNextLevel, Runnable advance) {


    double width = getAppWidth();
    double height = getAppHeight();

    Pane overlay = new Pane();
    overlay.setPrefSize(width, height);

    String imagePath = hasNextLevel
            ? "/assets/textures/winMenu1.png"
            : "/assets/textures/winMenu2.png";

    var artwork = WinScreen.class.getResource(imagePath);

    if (artwork != null) {
        overlay.setStyle(
                "-fx-background-image: url('" + artwork.toExternalForm() + "');" +
                "-fx-background-size: 100% 100%;" +
                "-fx-background-repeat: no-repeat;"
        );
    } else {
        System.err.println("Missing win artwork: " + imagePath);
        overlay.setStyle("-fx-background-color: #0a0e18;");

        Label message = new Label(hasNextLevel
                ? "Level Complete · Press Enter for the next level"
                : "Campaign Complete · Press R to replay the final room");
        message.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        message.setPrefWidth(width);
        message.setAlignment(Pos.CENTER);
        message.relocate(0, height / 2);
        overlay.getChildren().add(message);
    }

    if (hasNextLevel && artwork != null) {
        Button next = new Button("Next Level");
        next.setManaged(false);
        next.setPickOnBounds(true);
        next.setOpacity(0);
        next.setOnAction(event -> advance.run());

        
        next.resizeRelocate(
                278 * width / 800.0,
                356 * height / 600.0,
                243 * width / 800.0,
                71 * height / 600.0
        );

        overlay.getChildren().add(next);
    }

    addUINode(overlay, 0, 0);

    stopMusic();

    var track = WinScreen.class.getResource("/assets/music/gameWin.wav");
    if (track == null) {
        System.err.println("Missing /assets/music/gameWin.wav");
        return;
    }

    music = new MediaPlayer(new Media(track.toExternalForm()));
    music.setVolume(0.30);
    music.setCycleCount(1);
    music.play();
    
    }

    public void stopMusic() {
    if (music != null) {
        music.dispose();
        music = null;
    }
    }

}
