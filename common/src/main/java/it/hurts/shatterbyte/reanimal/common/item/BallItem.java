package it.hurts.shatterbyte.reanimal.common.item;

import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

public class BallItem extends Item {
    public static final int DEFAULT_MODEL_DATA = modelData(List.of(DyeColor.PINK, DyeColor.YELLOW, DyeColor.PINK, DyeColor.YELLOW));

    public BallItem(Properties properties) {
        super(properties);
    }

    private static int modelData(List<DyeColor> colors) {
        var data = 0;

        for (var panel = 0; panel < colors.size(); panel++)
            data |= colors.get(panel).getId() << (panel * 4);

        return data;
    }

    public static void setColors(ItemStack stack, List<DyeColor> colors) {
        var data = modelData(colors);

        if (data == DEFAULT_MODEL_DATA)
            stack.removeTagKey("CustomModelData");
        else
            stack.getOrCreateTag().putInt("CustomModelData", data);
    }

    public static int getModelData(ItemStack stack) {
        var tag = stack.getTag();

        return tag != null && tag.contains("CustomModelData") ? tag.getInt("CustomModelData") : DEFAULT_MODEL_DATA;
    }

    public static DyeColor getColor(ItemStack stack, int panel) {
        return DyeColor.byId(getModelData(stack) >> (panel * 4) & 15);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);

        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player))
            return;

        var power = BowItem.getPowerForTime(this.getUseDuration(stack) - remainingTime);

        if (!level.isClientSide()) {
            var ball = ReAnimalEntities.BALL.create(level);

            ball.setItem(stack);
            ball.setThrower(player);
            ball.setPos(player.getEyePosition().add(0D, -ball.getBbHeight() * 0.5D, 0D));

            ball.kick(player.getLookAngle().scale(0.25D + power * 0.75D).add(player.getDeltaMovement()));

            level.addFreshEntity(ball);

            if (!player.getAbilities().instabuild)
                stack.shrink(1);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
    }
}
