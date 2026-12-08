package core;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.MenuType;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;


public class MainMenu extends FXGLMenu {
      
    private MediaPlayer menuMusic;


    public MainMenu (){

        super(MenuType.MAIN_MENU);

        getContentRoot().setCursor(javafx.scene.Cursor.DEFAULT);

        Label title = new Label("Caught In the Act");

        title.setStyle(
                    "-fx-font-family: 'Monospaced';" +
                    "-fx-font-size: 42px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #ffd36a;"
        );

         Button start = new Button("Start");
        start.setStyle(
                "-fx-background-color: #ffd36a;" +
                "-fx-text-fill: #24190d;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 36 10 36;"
        );

        start.setOnAction(event-> fireNewGame());


        VBox layout = new VBox(24, title, start);
        layout.setAlignment(Pos.CENTER);
        layout.setPrefSize(getAppWidth(), getAppHeight());
        
        var background = MainMenu.class.getResource("/assets/textures/menu.png");
        layout.setStyle(
        "-fx-background-color: #18212c;" +
        "-fx-background-image: url('" + background.toExternalForm() + "');" +
        "-fx-background-size: cover;" +
        "-fx-background-position: center;"
);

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
