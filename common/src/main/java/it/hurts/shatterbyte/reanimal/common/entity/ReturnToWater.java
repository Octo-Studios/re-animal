package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.Map;

public class ReturnToWater extends Behavior<Mob> {
    private long nextSearchTick;

    public ReturnToWater() {
        super(Map.of());
    }

    public static boolean activateIfStranded(Mob entity) {
        var navigation = (AquaticSurfaceNavigation<?>) entity.getNavigation();
        var brain = (Brain<Mob>) entity.getBrain();

        if (navigation.hasWaterAt(entity.position()) && entity.isInWater()) {
            if (brain.isActive(Activity.SWIM))
                navigation.stop();

            return false;
        }

        if (!brain.isActive(Activity.SWIM)) {
            brain.setActiveActivityIfPossible(Activity.SWIM);
            brain.stopAll((ServerLevel) entity.level(), entity);
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);

            navigation.stop();
        }

        return true;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Mob entity) {
        var navigation = (AquaticSurfaceNavigation<?>) entity.getNavigation();

        return navigation.isDone() && navigation.canNavigate() && level.getGameTime() >= this.nextSearchTick;
    }

    @Override
    protected void start(ServerLevel level, Mob entity, long gameTime) {
        this.nextSearchTick = gameTime + 20;

        ((AquaticSurfaceNavigation<?>) entity.getNavigation()).returnToWater();
    }
}
