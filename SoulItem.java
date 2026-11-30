package com.example.soulreaper;

import java.util.Optional;

import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** すべてのMobが落とす「魂」。どのMobの魂かはコンポーネントに入っている */
public class SoulItem extends Item {
    public SoulItem(Settings settings) {
        super(settings);
    }

    /** 指定Mobの魂を作る */
    public static ItemStack create(EntityType<?> type) {
        ItemStack stack = new ItemStack(ModItems.SOUL);
        stack.set(ModComponents.SOUL_MOB, Registries.ENTITY_TYPE.getId(type));
        return stack;
    }

    /** 魂に記録されたMobの種類(魂でない/未設定/MODが無くなっている場合は empty) */
    public static Optional<EntityType<?>> getEntityType(ItemStack stack) {
        if (!(stack.getItem() instanceof SoulItem)) return Optional.empty();
        Identifier id = stack.get(ModComponents.SOUL_MOB);
        if (id == null || !Registries.ENTITY_TYPE.containsId(id)) return Optional.empty();
        return Optional.of(Registries.ENTITY_TYPE.get(id));
    }

    /** 「ゾンビの魂」のように、Mob名入りの名前にする */
    @Override
    public Text getName(ItemStack stack) {
        return getEntityType(stack)
                .map(t -> (Text) Text.translatable("item.soulreaper.soul.of", t.getName()))
                .orElseGet(() -> super.getName(stack));
    }
}
