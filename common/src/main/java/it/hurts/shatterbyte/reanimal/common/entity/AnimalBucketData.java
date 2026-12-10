package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class AnimalBucketData {
    public static void save(Animal animal, ItemStack bucket) {
        save(animal, bucket, null);
    }

    public static void save(Animal animal, ItemStack bucket, @Nullable Integer variant) {
        Bucketable.saveDefaultDataToBucketTag(animal, bucket);

        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            if (variant != null)
                tag.putInt("variant", variant);

            tag.putInt("Age", animal.getAge());
            tag.putBoolean("AgeLocked", animal.isAgeLocked());
        });
    }

    public static void load(Animal animal, CompoundTag tag, Consumer<Boolean> setAgeLocked) {
        load(animal, tag, setAgeLocked, null);
    }

    public static void load(Animal animal, CompoundTag tag, Consumer<Boolean> setAgeLocked, @Nullable IntConsumer setVariant) {
        Bucketable.loadDefaultDataFromBucketTag(animal, tag);

        if (setVariant != null)
            setVariant.accept(tag.getIntOr("variant", 0));

        animal.setAge(tag.getIntOr("Age", 0));
        
        setAgeLocked.accept(tag.getBooleanOr("AgeLocked", false));
    }
}
