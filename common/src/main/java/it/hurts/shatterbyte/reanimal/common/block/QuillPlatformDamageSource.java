package it.hurts.shatterbyte.reanimal.common.block;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

public final class QuillPlatformDamageSource extends DamageSource {
    private static final GameProfile LOOT_PROFILE = new GameProfile(UUID.fromString("3f6b43f9-bf91-4d81-a152-9b2d7a23f4b7"), "ReAnimal_Quill");

    private static LootPlayerProvider lootPlayerProvider;

    QuillPlatformDamageSource(ServerLevel level) {
        super(level.damageSources().cactus().typeHolder());
    }

    public static void setLootPlayerProvider(LootPlayerProvider provider) {
        lootPlayerProvider = provider;
    }

    public DamageSource forLoot(ServerLevel level, Mob mob) {
        var player = lootPlayerProvider.get(level, LOOT_PROFILE);

        player.setPos(mob.position());

        if (mob.lastHurtByPlayerTime == 0 || mob.lastHurtByPlayer == null) {
            mob.lastHurtByPlayer = player;
            mob.lastHurtByPlayerTime = LivingEntity.PLAYER_HURT_EXPERIENCE_TIME;
        }

        return new DamageSource(this.typeHolder(), player);
    }

    public interface LootPlayerProvider {
        ServerPlayer get(ServerLevel level, GameProfile profile);
    }
}
