package core;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.UserAction;
import javafx.scene.input.KeyCode;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.SceneFactory;

import javafx.scene.paint.Color;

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

private Hud hud;

private final java.util.List <String[]> rooms = new Room().getMaps();
private int levelIndex =0;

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


    private void finish(Phase next){
        if(phase != Phase.PLAYING) return;

        phase = next;
        up=down=left=right=false;
        player.getComponent(SpriteComponent.class).setMoving(false);

        set("finished", true);

        if(phase == Phase.WON){
            hud.setStatus("Confrats you Escaped! Press R to restart");
            play("exit.wav");
        }
        else{
            hud.setStatus("Press R to retry");
        }

    }
    @Override 
    protected void initUI(){
        hud =new Hud();
        hud.initUI();
    }
 
}