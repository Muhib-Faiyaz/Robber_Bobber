package core.ui;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.MenuType;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;

import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;


public class MainMenu extends FXGLMenu {
      
    private MediaPlayer menuMusic;


    public MainMenu (){

    super(MenuType.MAIN_MENU);

    getContentRoot().setCursor(javafx.scene.Cursor.DEFAULT);

    double width = getAppWidth();
    double height = getAppHeight();

    Pane layout = new Pane();
    layout.setPrefSize(width, height);

    var background = MainMenu.class.getResource("/assets/textures/menu.png");
    if (background == null) {
        throw new IllegalStateException("Missing /assets/textures/menu.png");
    }

    layout.setStyle(
            "-fx-background-image: url('" + background.toExternalForm() + "');" +
            "-fx-background-size: 100% 100%;" +
            "-fx-background-repeat: no-repeat;"
    );

    Button start = new Button();
    start.setAccessibleText("Start");
    start.setOpacity(0);
    start.setPickOnBounds(true);
    start.setManaged(false);
    start.setOnAction(event -> fireNewGame());

    // START button bounds in the 800 × 600 artwork.
    start.resizeRelocate(
            286 * width / 800.0,
            288 * height / 600.0,
            228 * width / 800.0,
            82 * height / 600.0
    );

    layout.getChildren().add(start);
    getContentRoot().getChildren().add(layout);

    }
    @Override
    public void onCreate() {
        var track = MainMenu.class.getResource("/assets/music/menuMusic.mp3");

        if (track == null) {
            System.err.println("Missing menu music: /assets/music/menuMusic.mp3");
            return;
        }

        menuMusic = new MediaPlayer(new Media(track.toExternalForm()));
        menuMusic.setVolume(0.25);
        menuMusic.setCycleCount(MediaPlayer.INDEFINITE);
        menuMusic.play();
    }

    @Override
    public void onDestroy() {
        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }
    }
}
