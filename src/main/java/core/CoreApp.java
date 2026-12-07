package core;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.UserAction;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.SceneFactory;

import javafx.scene.paint.Color;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class CoreApp extends GameApplication {

private Entity player;
private HealthComponent pHp;

private static final int tile=48;
private  int worldWidth ;
private  int worldHeight;
private  final int windowX=800, windowY=600;

private boolean right,left,up,down;
private WallMovement wallMovement;

private enum Phase {PLAYING , LOST , WON}
private Phase  phase = Phase.PLAYING;

private final java.util.List <String[]> rooms = new Room().getMaps();
private int levelIndex =0;

private Hud hud;

private MediaPlayer gameOverMusic;
private MediaPlayer gameplayMusic;
private MediaPlayer chaseMusic;
private boolean roomMusicStarted;
private boolean chaseMusicActive;
private MediaPlayer victoryMusic;

 public static void main(String[] args) { launch(args); }


 @Override
 protected void initSettings(GameSettings settings) {
 settings.setTitle("Caught In The Act");
 settings.setVersion("0.90");
 settings.setWidth(windowX);
 settings.setHeight(windowY);

settings.setMainMenuEnabled(true);

settings.setSceneFactory(new SceneFactory() {
    @Override
    public FXGLMenu newMainMenu() {
        return new MainMenu();
    }
});
 
 }



 @Override
 protected void initGameVars(java.util.Map<String,Object> vars){
    vars.put("score",0);
    vars.put("finished",false);
 }


 @Override
 protected void initGame() {
    
    getGameScene().setBackgroundColor(Color.web("#202B38")); // NEW: HUD text is white

    getGameWorld().addEntityFactory(new gameEntityFactory());

    phase = Phase.PLAYING;
    up = down = left = right = false;
    
    startRoom(rooms.get(levelIndex));
 }

private void startRoom(String[] map) {
    

    worldHeight = map.length * tile;
    worldWidth = map[0].length() * tile;
    wallMovement = new WallMovement(worldWidth, worldHeight);

    player = LoadRoom.loadRoom(map, tile);
    pHp = player.getComponent(HealthComponent.class);

    PatrolRoutes patrols = PatrolRoutes.load(tile);

    for (Entity guard : getGameWorld().getEntitiesByType(Kind.GUARD)) {
        guard.addComponent(new GuardBrain(
                player,
                wallMovement,
                patrols.forGuard(guard)
        ));
    }

    var viewport = getGameScene().getViewport();
    viewport.setBounds(0, 0, worldWidth, worldHeight);
    viewport.bindToEntity(player, getAppWidth() / 2.0, getAppHeight() / 2.0);
}


private void openRoom(int index) {

    stopGameOverMusic();
    stopRoomMusic();
    if (victoryMusic != null) {
    victoryMusic.dispose();
    victoryMusic = null;
    }

    Alarm.reset();
    levelIndex = index;
    getGameController().startNewGame();
    
}   
 @Override 
 protected void initPhysics(){

    if(phase != Phase.PLAYING) return;

    onCollisionBegin(Kind.PLAYER, Kind.COIN, (p,c)->{
        inc("score",1);
        play("COIN.wav"); 
        c.removeFromWorld();

    });

    onCollisionBegin(Kind.PLAYER, Kind.EXIT, (p,e)->{

        if( getGameWorld().getEntitiesByType(Kind.COIN).isEmpty()){
            finish(Phase.WON);
            play("EXIT-HIT.wav");
        }
        else{
            hud.setStatus("Collect the remaining coins, then return to the exit.");
        }

    });

    onCollisionBegin(Kind.PLAYER, Kind.GUARD, (p,g)->{

        hud.setStatus("Press R to retry");
        finish(Phase.LOST);

    });
    onCollisionBegin(Kind.PLAYER, Kind.TRAP, (p,g)->{

        pHp.damage(50);
        hud.setStatus("Damage Taken 50 . Health reamaining : "+pHp.getHp());
        if(pHp.getHp()<=0){
            hud.setStatus("You're DEAD");
            finish(Phase.LOST);
        }
        

    });
 }

 private void bind(KeyCode key, String name , java.util.function.Consumer<Boolean> set){

    getInput().addAction(new UserAction(name) {
        @Override 
        protected void onActionBegin(){
            set.accept(true);
        }
        @Override 
        protected void onActionEnd(){
            set.accept(false);
        }
    }, key);
 }

 

 @Override
 protected void initInput(){
     
    bind(KeyCode.D,"Right",v->right=v);
    bind(KeyCode.A,"Left",v->left=v);
    bind(KeyCode.W,"Up",v->up=v);
    bind(KeyCode.S,"Down",v->down=v);

    onKeyDown(KeyCode.R,()->openRoom(levelIndex));
    onKeyDown(KeyCode.ENTER , ()->{
        
        if(phase == Phase.WON && levelIndex+1<rooms.size()){
            openRoom(levelIndex + 1);
        }
    });
    onKeyDown(KeyCode.T, () -> play("EXIT_HIT.wav"));
    onKeyDown(KeyCode.Y, () -> play("guardsChase.wav"));
    onKeyDown(KeyCode.U, () -> play("guardSpot.wav"));
    onKeyDown(KeyCode.I, () -> play("wallHit.wav"));
    onKeyDown(KeyCode.O, () -> play("Alarm.wav"));
    onKeyDown(KeyCode.P, () -> play("COIN.wav"));

    }
    
    @Override 
    protected void onUpdate(double tpf){
        if (phase != Phase.PLAYING) return;

        updateRoomMusic();

        double dx=(right? 1:0) - (left? 1:0);
        double dy= (down? 1:0) - (up? 1:0);

        double length = Math.hypot(dx, dy);
        SpriteComponent sprite = player.getComponent(SpriteComponent.class);

        if (length == 0) {
            sprite.setMoving(false);
            return;
        }

        double step = 300 * Math.min(tpf, 0.05);
        double oldX = player.getX();
        double oldY = player.getY();

        wallMovement.move(player, dx / length * step, dy / length * step);

        sprite.updateMotion(player.getX() - oldX, player.getY() - oldY);
         
    } 

       @Override 
    protected void initUI(){
        hud =new Hud();
        hud.initUI();
    }

    private void showGameOver() {
    Label title = new Label("GAME OVER");
    title.setStyle(
            "-fx-font-family: 'Monospaced';" +
            "-fx-font-size: 44px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffd36a;"
    );

    Button retry = new Button("Retry");
    retry.setStyle(
            "-fx-background-color: #ffd36a;" +
            "-fx-text-fill: #24190d;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 32;"
    );
    retry.setOnAction(event -> openRoom(levelIndex));

    Label shortcut = new Label("Press R to retry");
    shortcut.setStyle("-fx-text-fill: #d6dae2;");

    int coinsLeft = getGameWorld().getEntitiesByType(Kind.COIN).size();

    Label remaining = new Label("Coins remaining: " + coinsLeft);
    remaining.setStyle("-fx-text-fill: #ffd36a; -fx-font-size: 18px;");

    VBox overlay = new VBox(16, title, remaining, retry, shortcut);
    overlay.setAlignment(Pos.CENTER);
    overlay.setPrefSize(getAppWidth(), getAppHeight());
    
    var jailArt = CoreApp.class.getResource( "/assets/textures/gameOver.png");

    if (jailArt != null) {
        overlay.setStyle(
                "-fx-background-image: url('" + jailArt.toExternalForm() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;" +
                "-fx-background-repeat: no-repeat;"
        );
    } else {
        overlay.setStyle("-fx-background-color: #0a0e18;");
        System.err.println("Missing game-over-background.png in assets/textures");
    }

    addUINode(overlay, 0, 0);
    startGameOverMusic();

    }
 

    private void finish(Phase next){
        if(phase != Phase.PLAYING) return;

        phase = next;
        up=down=left=right=false;
        player.getComponent(SpriteComponent.class).setMoving(false);

        set("finished", true);

        stopRoomMusic();

        if(phase == Phase.WON){
            play("exit.wav");
            showWinScreen();
        }
        else{
            showGameOver();
        }

    }

    private void startGameOverMusic() {
    stopGameOverMusic();

    var track = CoreApp.class.getResource("/assets/music/menuMusic.mp3");
    if (track == null) {
        System.err.println("Missing menuMusic.mp3 in assets/music");
        return;
    }

    gameOverMusic = new MediaPlayer(new Media(track.toExternalForm()));
    gameOverMusic.setVolume(0.10);
    gameOverMusic.setCycleCount(MediaPlayer.INDEFINITE);
    gameOverMusic.play();
}

    private void stopGameOverMusic() {
        if (gameOverMusic != null) {
            gameOverMusic.dispose();
            gameOverMusic = null;
        }
}

    private MediaPlayer loadLoop(String path, double volume) {
    var file = CoreApp.class.getResource(path);
    if (file == null) {
        System.err.println("Missing music file: " + path);
        return null;
    }

    MediaPlayer player = new MediaPlayer(new Media(file.toExternalForm()));
    player.setVolume(volume);
    player.setCycleCount(MediaPlayer.INDEFINITE);
    return player;
}

    private void updateRoomMusic() {
    if (!roomMusicStarted) {
        gameplayMusic = loadLoop("/assets/music/Interlude Normal.mp3", 0.1);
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

    private void stopRoomMusic() {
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


private void showWinScreen() {
    boolean hasNextLevel = levelIndex + 1 < rooms.size();

    Label title = new Label(hasNextLevel ? "LEVEL COMPLETE" : "CAMPAIGN COMPLETE");
    title.setStyle(
            "-fx-font-size: 42px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffd36a;"
    );

    Label instructions = new Label(hasNextLevel
            ? "Press Enter for the next level or R to replay this one."
            : "You escaped every level! Press R to replay the final room.");
    instructions.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");

    Button next = new Button(hasNextLevel ? "Next Level" : "Replay Final Room");
    next.setStyle(
            "-fx-background-color: #ffd36a;" +
            "-fx-text-fill: #24190d;" +
            "-fx-font-size: 18px;" +
            "-fx-padding: 10 30;"
    );
    next.setOnAction(event ->
            openRoom(hasNextLevel ? levelIndex + 1 : levelIndex));

    VBox overlay = new VBox(16, title, instructions, next);
    overlay.setAlignment(Pos.CENTER);
    overlay.setPrefSize(getAppWidth(), getAppHeight());

    var rooftop = CoreApp.class.getResource("/assets/textures/winMenu1.png");

    if (hasNextLevel && rooftop != null) {

        overlay.getChildren().remove(title);
        overlay.setAlignment(Pos.TOP_CENTER);

        overlay.setStyle(
                "-fx-background-image: url('" + rooftop.toExternalForm() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;" +
                "-fx-background-repeat: no-repeat;" +
                "-fx-padding: 325 0 0 0;"
        );
    } else {
        overlay.setStyle("-fx-background-color: rgba(10, 14, 24, 0.88);");
    }
    addUINode(overlay, 0, 0);

    victoryMusic = loadLoop("/assets/music/gameWin.wav", 0.30);
    if (victoryMusic != null) {
        victoryMusic.setCycleCount(1);
        victoryMusic.play();
    }
}
 
}