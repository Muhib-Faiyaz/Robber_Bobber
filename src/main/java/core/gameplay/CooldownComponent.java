package core.gameplay;

import com.almasb.fxgl.entity.component.Component;

public class CooldownComponent extends Component {
    private double cooldown;

    @Override
    public void onUpdate(double tpf) {
        cooldown = Math.max(0, cooldown - tpf);
    }

    public boolean tryUse() {
        if (cooldown > 0) return false;
        cooldown = 0.75;
        return true;
    }
}