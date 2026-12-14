package it.hurts.shatterbyte.reanimal.compat.jade;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.EggLayingBird;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEntity;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEntity;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEntity;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Animal;
import snownee.jade.addon.vanilla.NextEntityDropProvider;
import snownee.jade.api.*;

import java.util.List;

@WailaPlugin
public class ReAnimalJadePlugin implements IWailaPlugin, IServerDataProvider<EntityAccessor> {
    private static final ResourceLocation NEXT_EGG = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "next_egg");

    private static final List<Class<? extends Animal>> BIRDS = List.of(KiwiEntity.class, OstrichEntity.class, PenguinEntity.class, PigeonEntity.class, ToucanEntity.class, VultureEntity.class);

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (var bird : BIRDS)
            registration.registerEntityDataProvider(this, bird);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (var bird : BIRDS)
            registration.registerEntityComponent(NextEntityDropProvider.INSTANCE, bird);
    }

    @Override
    public ResourceLocation getUid() {
        return NEXT_EGG;
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        var bird = (EggLayingBird) accessor.getEntity();

        if (bird.isEggTimerActive())
            data.putInt("NextEggIn", bird.getEggTime());
    }
}
