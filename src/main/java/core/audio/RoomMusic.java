package core.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import static com.almasb.fxgl.dsl.FXGL.getGameWorld;

import core.entity.Kind;
import core.gameplay.GuardBrain;

public class RoomMusic {
    private MediaPlayer gameplayMusic;
    private MediaPlayer chaseMusic;
    private boolean roomMusicStarted;
    private boolean chaseMusicActive;

    public void update() {
        if (!roomMusicStarted) {
            gameplayMusic = loadLoop("/assets/music/Interlude Normal.mp3", 0.10);
            chaseMusic = loadLoop("/assets/music/guardsChase.wav", 0.40);
            roomMusicStarted = true;

            if (gameplayMusic != null) {
                gameplayMusic.play();
            }
        }

        boolean anyGuardChasing = getGameWorld()
                .getEntitiesByType(Kind.GUARD)
                .stream()
                .anyMatch(guard -> guard.getComponent(GuardBrain.class).isChasing());

        if (anyGuardChasing == chaseMusicActive) {
            return;
        }

        chaseMusicActive = anyGuardChasing;

        if (chaseMusicActive) {
            if (gameplayMusic != null) gameplayMusic.pause();
            if (chaseMusic != null) chaseMusic.play();
        } else {
            if (chaseMusic != null) chaseMusic.stop();
            if (gameplayMusic != null) gameplayMusic.play();
        }
    }

    public void stop() {
        if (gameplayMusic != null) {
            gameplayMusic.dispose();
            gameplayMusic = null;
        }

        if (chaseMusic != null) {
            chaseMusic.dispose();
            chaseMusic = null;
        }

        roomMusicStarted = false;
        chaseMusicActive = false;
    }

    private MediaPlayer loadLoop(String path, double volume) {
        var file = RoomMusic.class.getResource(path);
        if (file == null) {
            System.err.println("Missing music file: " + path);
            return null;
        }

        MediaPlayer player = new MediaPlayer(new Media(file.toExternalForm()));
        player.setVolume(volume);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        return player;
    }
}