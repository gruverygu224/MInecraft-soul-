package com.example.soulreaper;

import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final ToolMaterial SOUL_MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 8.0f, 3.0f, 15, ItemTags.DIAMOND_TOOL_MATERIALS);

    public static final Item SOUL_REAPER = register("soul_reaper",
            SoulReaperItem::new,
            SOUL_MATERIAL.applySwordSettings(new Item.Settings(), 3.0f, -2.4f));

    public static final Item SOUL = register("soul", SoulItem::new, new Item.Settings());

    private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SoulReaperMod.MOD_ID, name));
        return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> e.add(SOUL_REAPER));

        // 専用クリエイティブタブ: 剣 + 全Mobぶんの魂(テスト用)
        Registry.register(Registries.ITEM_GROUP,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(SoulReaperMod.MOD_ID, "main")),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(SOUL_REAPER))
                        .displayName(Text.translatable("itemGroup.soulreaper"))
                        .entries((context, entries) -> {
                            entries.add(SOUL_REAPER);
                            for (EntityType<?> type : Registries.ENTITY_TYPE) {
                                if (type.getSpawnGroup() == SpawnGroup.MISC || !type.isSummonable()) continue;
                                entries.add(SoulItem.create(type));
                            }
                        })
                        .build());
    }
}
