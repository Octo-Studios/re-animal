package it.hurts.shatterbyte.reanimal.common.entity.sea_urchin;

import it.hurts.shatterbyte.reanimal.common.entity.AquaticSurfaceNavigation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class SeaUrchinNavigation extends AquaticSurfaceNavigation<SeaUrchinEntity> {
    public SeaUrchinNavigation(SeaUrchinEntity urchin, Level level) {
        super(urchin, level, (state, side) -> side != Direction.UP);
    }

    @Override
    protected boolean canNavigate() {
        return !this.climber.isRolling() && super.canNavigate();
    }
}
