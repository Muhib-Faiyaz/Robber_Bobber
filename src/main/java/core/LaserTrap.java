package core;

import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.component.Component;

import static com.almasb.fxgl.dsl.FXGL.*;

public class LaserTrap extends Component {
    
    private double  cooldown;

    @Override
    public void onUpdate(double tpf) {

        if (getb("finished")) return;

        cooldown -= tpf;
        
        Entity player = getGameWorld().getEntitiesByType(Kind.PLAYER).get(0);
        if ( cooldown <= 0 && entity.isColliding(player)) {
            getGameWorld().getEntitiesByType(Kind.GUARD)
                    .forEach(g -> g.getComponent(GuardBrain.class).alarm(player.getCenter()));
            
            Alarm.trigger();
            getNotificationService().pushNotification("ALARM!");
            cooldown = 3;
        }
    }
}