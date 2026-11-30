package com.example.soulreaper;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreenHandlers {
    public static final ScreenHandlerType<SoulReaperScreenHandler> SOUL_REAPER = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of(SoulReaperMod.MOD_ID, "soul_reaper"),
            // クライアント側は空のスタックで生成(中身はサーバーから同期される)
            new ExtendedScreenHandlerType<SoulReaperScreenHandler, Integer>(
                    (syncId, inv, data) -> new SoulReaperScreenHandler(syncId, inv, ItemStack.EMPTY),
                    PacketCodecs.VAR_INT));

    public static void register() {
        // クラスを読み込ませて登録を実行するだけ
    }
}
