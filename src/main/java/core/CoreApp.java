package core;

import core.audio.*;
import core.entity.Kind;
import core.entity.SpriteComponent;
import core.entity.gameEntityFactory;
import core.gameplay.*;
import core.level.*;
import core.ui.*;


import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.SceneFactory;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.application.Platform;
import javafx.scene.Cursor;

public class CoreApp extends GameApplication {

    private Entity player;

    private static final int TILE_SIZE=48;
    
    private  final int windowX=800, windowY=600;

    private boolean right,left,up,down;
    private WallMovement wallMovement;

    private enum Phase {PLAYING , LOST , WON}
    private Phase  phase = Phase.PLAYING;

    private final java.util.List <String[]> rooms = new Room().getMaps();
    private int levelIndex =0;

    private Hud hud;

    private boolean roomTransitionPending;

    private final WinScreen winScreen = new WinScreen();
    private final GameOverScreen gameOverScreen = new GameOverScreen();
    private final RoomMusic roomMusic = new RoomMusic();

    public static void main(String[] args) { launch(args); }


        @Override
        protected void initSettings(GameSettings settings) {
            settings.setTitle("Robber Bobber");
            settings.setVersion("1.00");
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
            
            getGameScene().setBackgroundColor(Color.web("#202B38")); 
            getGameWorld().addEntityFactory(new gameEntityFactory());

            phase = Phase.PLAYING;
            up = down = left = right = false;
            
            startRoom(rooms.get(levelIndex));
        }

        private void startRoom(String[] map) {
            
            int worldWidth ;
            int worldHeight;

            worldHeight = map.length * TILE_SIZE;
            worldWidth = map[0].length() * TILE_SIZE;
            wallMovement = new WallMovement(worldWidth, worldHeight);

            player = LoadRoom.loadRoom(map, TILE_SIZE);


            PatrolRoutes patrols = PatrolRoutes.load(TILE_SIZE);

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
            if (roomTransitionPending) return;
            roomTransitionPending = true;

            Platform.runLater(() -> {
                gameOverScreen.stopMusic();
                winScreen.stopMusic();
                roomMusic.stop();

                Alarm.reset();
                levelIndex = index;
                getGameController().startNewGame();
            });
        }

        @Override 
        protected void initPhysics(){

            onCollisionBegin(Kind.PLAYER, Kind.COIN, (p,c)->{

                if(phase != Phase.PLAYING) return;

                inc("score",1);
                play("COIN.wav"); 
                c.removeFromWorld();

            });

            onCollisionBegin(Kind.PLAYER, Kind.EXIT, (p,e)->{

                if(phase != Phase.PLAYING) return;

                if( getGameWorld().getEntitiesByType(Kind.COIN).isEmpty()){
                    finish(Phase.WON);
                    play("EXIT-HIT.wav");
                }
                else{
                    hud.setStatus("Collect the remaining coins, then return to the exit.");
                }

            });

            onCollisionBegin(Kind.PLAYER, Kind.GUARD, (p,g)->{

                if(phase != Phase.PLAYING) return;

                hud.setStatus("Press R to retry");
                finish(Phase.LOST);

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
            
            }
            
        @Override 
        protected void onUpdate(double tpf){
            if (phase != Phase.PLAYING) return;

            roomMusic.update();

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

            Platform.runLater(() -> {
                getGameScene().setCursor(Cursor.DEFAULT);
                roomTransitionPending = false;
            });
        }

        private void finish(Phase next){
            if(phase != Phase.PLAYING) return;

            phase = next;
            up=down=left=right=false;
            player.getComponent(SpriteComponent.class).setMoving(false);

            set("finished", true);

            roomMusic.stop();

            if (phase == Phase.WON) {
                int nextIndex = levelIndex + 1;
                boolean hasNextLevel = nextIndex < rooms.size();

                winScreen.show(hasNextLevel, () -> openRoom(nextIndex));
            } else {
                int currentIndex = levelIndex;
                gameOverScreen.show(() -> openRoom(currentIndex));
            }

    } 
}