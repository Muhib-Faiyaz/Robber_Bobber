package core.gameplay;

import static com.almasb.fxgl.dsl.FXGL.getGameWorld;
import com.almasb.fxgl.entity.Entity;

import core.entity.Kind;


public final class WallMovement {

    private final int worldWidth;
    private final int worldHeight;

    public WallMovement(int worldWidth,int worldHeight){
        this.worldHeight=worldHeight;
        this.worldWidth= worldWidth;
    }
    
    public void move(Entity actor, double dx, double dy){

        int width = actor.getInt("width");
        int height = actor.getInt("height");
        


        int steps= Math.max(1,(int)Math.ceil(Math.max(Math.abs(dx),Math.abs(dy))));

        double stepX =dx/steps;
        double stepY =dy/steps;

        double x=actor.getX();
        double y=actor.getY();

        for(int i=0;i<steps;i++){

            if (!blocked(x+stepX , y, width, height)){
            x += stepX;
        }
        if(!blocked(x , y+stepY, width, height)){
            y+= stepY;
        }
            actor.setPosition( x , y );
        }
    }
 

 private boolean blocked (double x, double y , int width, int height){

    if(x<0 || y<0 || x+ width > worldWidth || y+height > worldHeight){ 
        return true;
    }
    for (Entity wall: getGameWorld().getEntitiesByType(Kind.WALL)){

        if (overlaps(x, y, width, height, wall.getX(), wall.getY(),
             wall.getInt("width"), wall.getInt("height")))
                    
 
                    return true;
    }
    return false;
 }

 private boolean overlaps (double l, double u, double w, double h, double wl,double wu,double ww, double wh ){
    
    return (l<wl+ww) && (l+w>wl) && (u<wu+wh) && (u+h>wu);
 }

 


}
