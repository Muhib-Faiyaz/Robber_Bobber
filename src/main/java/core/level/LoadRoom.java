package core.level;

import static com.almasb.fxgl.dsl.FXGL.entityBuilder;
import static com.almasb.fxgl.dsl.FXGL.spawn;
import static com.almasb.fxgl.dsl.FXGL.texture;

import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.SpawnData;

import javafx.scene.paint.Color;

public class LoadRoom {
    public static Entity loadRoom(String[] map,int tile){
        Entity player =null ;
        
        for(int i=0;i<map.length;i++){
            for (int j=0;j<map[i].length();j++){
                int x=j*tile;
                int y=i*tile;
                entityBuilder().at(x, y).view(texture("floor.png")).buildAndAttach().setZIndex(-10);
                switch(map[i].charAt(j)){

                    case 'P'->{
                        int inset =(tile-32)/2;
                        SpawnData playerData= new SpawnData(x+inset,y+inset);
                        playerData.put("height",32).put("width",32);
                        player=spawn("player",playerData);
                        player.setZIndex(10);
                    }
                    case '#'->{
                        SpawnData wallData= new SpawnData(x,y);
                        wallData.put("width",tile).put("height",tile).put("color",Color.RED);
                        spawn("wall",wallData);
                    }

                    case '-' -> {
                        SpawnData wallData = new SpawnData(x, y + (tile - 24) / 2.0);
                        wallData.put("width", tile).put("height", 24).put("color", Color.RED);
                        spawn("wall", wallData);
                    }
                    case '|' -> {
                        SpawnData wallData = new SpawnData(x + (tile - 24) / 2.0, y);
                        wallData.put("width", 24).put("height", tile).put("color", Color.RED);
                        spawn("wall", wallData);
                    }
                    case 'O'->{
                        SpawnData objectData= new SpawnData(x,y+12);
                        objectData.put("width",tile).put("height",tile/2).put("color",Color.WHITE);
                        spawn("object",objectData);
                    }
                    case 'C'->{
                        SpawnData coinData =new SpawnData(x+tile/2,y+tile/2);
                        coinData.put("Value",40);
                        spawn("coin",coinData);
                    }
                    case 'E'->{
                        SpawnData exitData= new SpawnData(x,y);
                        exitData.put("width",tile).put("height",tile).put("color",Color.GREEN);
                        Entity  Exit= spawn("exit",exitData);
                        Exit.setZIndex(0);
                    }

                    case 'G'->{
                        int inset =(tile-32)/2;
                        SpawnData guardData= new SpawnData(x+inset,y+inset);
                        guardData.put("height",32).put("width",32);
                        Entity guard =spawn("guard",guardData);
                        guard.setZIndex(10);
                        
                    }
                    case 'T'->{
                        SpawnData trapData= new SpawnData(x,y);
                        trapData.put("width",tile).put("height",tile);
                        spawn("trap",trapData);
                    }
                    case '.'->{}
                    
                    default -> throw new IllegalArgumentException(
                        "Unknown tile at column " + j + ", row " + i);

                }
            }
        }

        if(player == null)throw new IllegalArgumentException("Map has no P tile");
       
        return player;
    }

}