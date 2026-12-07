package core;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import com.almasb.fxgl.entity.*;
import com.almasb.fxgl.physics.HitBox;
import com.almasb.fxgl.physics.BoundingShape;
import javafx.geometry.Point2D;

import static com.almasb.fxgl.dsl.FXGL.entityBuilder;
import static com.almasb.fxgl.dsl.FXGL.texture;

public class gameEntityFactory implements EntityFactory {

    @Spawns ("player")
    public Entity spawnPlayer(SpawnData data){

        int height =data.get ("height");
        int width = data.get ("width")
        ;
       return entityBuilder(data)
        .type(Kind.PLAYER)
        .collidable()
        .with(new SpriteComponent())
        .bbox(new HitBox("playerBody", new Point2D(4,4),BoundingShape.box(width-4,height-4)))
        .with(new HealthComponent(100))
        .with("width",width)
        .with("height",height)
        .build();

 

 }

 @Spawns("coin")
 public Entity spawnCoin(SpawnData data){

    int value = data.get("Value");
   
    
    return entityBuilder(data)
    .type(Kind.COIN)
    .view("coin.png")
    .bbox(new HitBox(BoundingShape.circle(10)))
    .collidable()
    .with("Value",value)
    .build();

    
 }

 @Spawns("guard")
public Entity spawnGuard(SpawnData data) {
    int width = data.get("width");
    int height = data.get("height");

    return entityBuilder(data)
            .type(Kind.GUARD)
            .with(new SpriteComponent("Guard.png"))
            .bbox(new HitBox(BoundingShape.box(width, height)))
            .collidable()
            .with("width", width)
            .with("height", height)
            .build();
}

 @Spawns("wall")
public Entity spawnWall(SpawnData data) {
    int width = data.get("width");
    int height = data.get("height");

    String fileName;
    if (width > height) {
        fileName = "wallHorizontal.png";
    } else if (height > width) {
        fileName = "wall_vertical.png";
    } else {
        fileName = "wallPillar.png";
    }

    var wallView = texture(fileName);
    wallView.setSmooth(false);

    return entityBuilder(data)
            .type(Kind.WALL)
            .view(wallView)
            .bbox(new HitBox(BoundingShape.box(width, height)))
            .with("width", width)
            .with("height", height)
            .build();
}

 @Spawns("object")
 public Entity object (SpawnData data){

    int height = data.get("height");
    int width = data.get("width");

    var shelf = texture("shelfHorizontal.png");
   shelf.setPreserveRatio(true);
   shelf.setFitWidth(width);
   shelf.setSmooth(false);

    return entityBuilder(data)
            .type(Kind.WALL)
            .view(shelf)
            .bbox(new HitBox(BoundingShape.box(width, height)))
            .with("width", width)
            .with("height", height)
            .build();
 }
 @Spawns("trap")
 public Entity spawnTrap(SpawnData data){
    int width = data.get("width");
    int height = data.get("height");
    Rectangle view = new Rectangle(width, height, Color.MAGENTA);

    return entityBuilder(data)
    .type(Kind.TRAP)
    .view("laserTrap.png")
    .bbox(new HitBox(BoundingShape.box(width,height)))
    .collidable()
    .with(new LaserTrap(view))
    .build();
 }

 @Spawns("exit")
 public Entity spawnExit (SpawnData data){

    int height = data.get("height");
    int width = data.get("width");

    return entityBuilder(data)
    .type(Kind.EXIT)
    .view("exit.png")
    .bbox(new HitBox(BoundingShape.box( width , height)))
    .with("width",width)
    .with("height",height)
    .collidable()
    .build();
    }


 }