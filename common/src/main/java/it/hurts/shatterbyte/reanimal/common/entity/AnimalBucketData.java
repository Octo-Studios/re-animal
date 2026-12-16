package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntConsumer;

public class AnimalBucketData {
    public static void save(Animal animal, ItemStack bucket) {
        save(animal, bucket, null);
    }

    public static void save(Animal animal, ItemStack bucket, @Nullable Integer variant) {
        Bucketable.saveDefaultDataToBucketTag(animal, bucket);

        var tag = bucket.getOrCreateTag();

        if (variant != null)
            tag.putInt("variant", variant);

        tag.putInt("Age", animal.getAge());
    }

    public static void load(Animal animal, CompoundTag tag) {
        load(animal, tag, null);
    }

    public static void load(Animal animal, CompoundTag tag, @Nullable IntConsumer setVariant) {
        Bucketable.loadDefaultDataFromBucketTag(animal, tag);

        if (setVariant != null)
            setVariant.accept(tag.getInt("variant"));

        animal.setAge(tag.getInt("Age"));
    }
}
