package com.example.soulreaper;

import java.util.List;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class SoulReaperItem extends Item {
    public SoulReaperItem(Settings settings) {
        super(settings);
    }

    /** 右クリックで専用インベントリを開く */
    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!world.isClient) {
            ItemStack sword = user.getMainHandStack();
            user.openHandledScreen(new ExtendedScreenHandlerFactory<Integer>() {
                @Override
                public Integer getScreenOpeningData(ServerPlayerEntity player) {
                    return 0;
                }

                @Override
                public Text getDisplayName() {
                    return Text.translatable("gui.soulreaper.soul_reaper");
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
                    return new SoulReaperScreenHandler(syncId, inv, sword);
                }
            });
        }
        return ActionResult.SUCCESS;
    }

    /** 攻撃が当たったとき、収めた魂のMobなら即死させる */
    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof PlayerEntity player && player.getWorld() instanceof ServerWorld world) {
            boolean instantKill = target.isAlive() && hasSoulFor(stack, target.getType());
            int combo = SoulEffects.registerHit(world, player);   // 1 = 単発, 2以上 = 連打
            SoulEffects.spawnHitEffect(world, player, target, combo, instantKill);
            if (instantKill) {
                executeKill(world, player, target);
            }
        }
        return super.postHit(stack, target, attacker);
    }

    /**
     * 即死処理。/kill コマンド(ダメージ処理を通す方式)より強い3段構え。
     *  ① 通常の致死ダメージ … ドロップ・経験値をプレイヤーの手柄にする
     *  ② ①で死なない相手(無敵・トーテム・ダメージ無効化)には、ダメージ処理を一切通さず
     *     HPを直接0にして死亡処理を呼ぶ → 無敵やトーテムでは防げない
     *  ③ 他のMODなどにHPを戻された場合の最終手段として、エンティティを強制削除する
     */
    private static void executeKill(ServerWorld world, PlayerEntity player, LivingEntity target) {
        DamageSource source = world.getDamageSources().playerAttack(player);

        target.damage(world, source, 1_000_000f);

        if (target.isAlive()) {
            target.setHealth(0.0f);
            target.onDeath(source);
        }

        if (!target.isRemoved() && target.getHealth() > 0.0f) {
            target.remove(Entity.RemovalReason.KILLED);
        }
    }

    public static boolean hasSoulFor(ItemStack sword, EntityType<?> type) {
        return sword.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT)
                .stream()
                .anyMatch(s -> SoulItem.getEntityType(s).filter(t -> t == type).isPresent());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.soulreaper.targets").formatted(Formatting.GRAY));
        stack.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).stream()
                .forEach(s -> SoulItem.getEntityType(s).ifPresent(t ->
                        tooltip.add(Text.literal(" ").append(t.getName()).formatted(Formatting.AQUA))));
    }
}
