package com.example.soulreaper;

import java.util.List;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

/** 剣の専用インベントリ。中身は剣の ItemStack(CONTAINERコンポーネント)に保存される */
public class SoulReaperScreenHandler extends ScreenHandler {
    public static final int SIZE = 9;

    private final ItemStack sword;
    private final boolean server;
    private final SimpleInventory inventory = new SimpleInventory(SIZE);

    public SoulReaperScreenHandler(int syncId, PlayerInventory playerInv, ItemStack sword) {
        super(ModScreenHandlers.SOUL_REAPER, syncId);
        this.sword = sword;
        this.server = !sword.isEmpty();

        if (server) {
            List<ItemStack> saved = sword
                    .getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT)
                    .stream().toList();
            for (int i = 0; i < Math.min(saved.size(), SIZE); i++) {
                inventory.setStack(i, saved.get(i));
            }
            inventory.addListener(inv -> save());
        }

        for (int i = 0; i < SIZE; i++) {
            addSlot(new SoulSlot(inventory, i, 8 + i * 18, 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 49 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 107));
        }
    }

    private void save() {
        sword.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(inventory.getHeldStacks()));
    }

    /** 魂アイテムだけ入れられる・1スロット1個 */
    private static class SoulSlot extends Slot {
        SoulSlot(Inventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return stack.getItem() instanceof SoulItem;
        }

        @Override
        public int getMaxItemCount() {
            return 1;
        }
    }

    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        if (server) {
            // 開いている剣自体を動かせないようにする
            if (slotIndex >= 0 && slotIndex < slots.size() && slots.get(slotIndex).getStack() == sword) return;
            if (actionType == SlotActionType.SWAP && button >= 0 && button < 9
                    && player.getInventory().getStack(button) == sword) return;
        }
        super.onSlotClick(slotIndex, button, actionType, player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasStack()) return ItemStack.EMPTY;
        ItemStack original = slot.getStack();
        if (server && original == sword) return ItemStack.EMPTY;
        ItemStack copy = original.copy();

        if (index < SIZE) {
            if (!insertItem(original, SIZE, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!(original.getItem() instanceof SoulItem) || !insertItem(original, 0, SIZE, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (original.isEmpty()) slot.setStack(ItemStack.EMPTY);
        else slot.markDirty();
        return copy;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return !server || player.getMainHandStack() == sword;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        if (server) save();
    }
}
