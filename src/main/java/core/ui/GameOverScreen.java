package core.ui;

import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;

import static com.almasb.fxgl.dsl.FXGL.addUINode;
import static com.almasb.fxgl.dsl.FXGL.getAppHeight;
import static com.almasb.fxgl.dsl.FXGL.getAppWidth;

public class GameOverScreen {

    private MediaPlayer music;

    public void show(Runnable restartRoom) {

    double width = getAppWidth();
    double height = getAppHeight();

    Pane overlay = new Pane();
    overlay.setPrefSize(width, height);

    Button restart = new Button("Restart");
    restart.setManaged(false);
    restart.setPickOnBounds(true);
    restart.setOnAction(event -> restartRoom.run());

    var jailArt = GameOverScreen.class.getResource("/assets/textures/gameOver.png");

    if (jailArt != null) {
        overlay.setStyle(
                "-fx-background-image: url('" + jailArt.toExternalForm() + "');" +
                "-fx-background-size: 100% 100%;" +
                "-fx-background-repeat: no-repeat;"
        );

        restart.setOpacity(0);
        
        restart.resizeRelocate(
                272 * width / 800.0,
                262 * height / 600.0,
                274 * width / 800.0,
                86 * height / 600.0
        );
    } else {
        System.err.println("Missing /assets/textures/gameOver.png");
        overlay.setStyle("-fx-background-color: #0a0e18;");
        restart.resizeRelocate((width - 160) / 2, (height - 48) / 2, 160, 48);
    }

    overlay.getChildren().add(restart);
    addUINode(overlay, 0, 0);

    startGameOverMusic();
}

    private void startGameOverMusic() {

    stopMusic();

    var track = GameOverScreen.class.getResource("/assets/music/gameOver.mp3");
    if (track == null) {
        System.err.println("Missing /assets/music/gameOver.mp3");
        return;
    }

    music = new MediaPlayer(new Media(track.toExternalForm()));
    music.setVolume(0.25);
    music.setCycleCount(MediaPlayer.INDEFINITE);
    music.play();

    }

    public void stopMusic() {
    if (music != null) {
        music.dispose();
        music = null;
    }
}
    
    }
