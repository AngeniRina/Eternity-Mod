package com.angenirina.eternity.event;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.item.ArmorCoreItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = Eternity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CoreLogicEvents {

    // 1. 伤害转移逻辑
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player) {
            for (ItemStack armorStack : player.getArmorSlots()) {
                if (isSummonedArmor(armorStack)) {
                    if(armorStack.getTag() == null) continue;

                    UUID armorUUID = armorStack.getTag().getUUID("CoreUUID");
                    ItemStack coreStack = findCoreByUUID(player, armorUUID);

                    if (!coreStack.isEmpty() && coreStack.getItem() instanceof ArmorCoreItem) {
                        int damageAmount = (int) Math.max(1, event.getAmount() / 4);
                        int currentDamage = coreStack.getDamageValue();
                        int maxDamage = coreStack.getMaxDamage();

                        if (currentDamage + damageAmount >= maxDamage) {
                            ArmorCoreItem coreItem = (ArmorCoreItem) coreStack.getItem();
                            coreItem.recallArmor(player, coreStack);
                            coreStack.setCount(0);
                            player.sendSystemMessage(Component.literal("§c核心因能量耗尽而破碎！"));
                        } else {
                            coreStack.setDamageValue(currentDamage + damageAmount);
                        }
                    }
                }
            }
        }
    }

    // 2. 玩家死亡 -> 强制召回
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            findAndRecallAllCores(player);
        }
    }

    // 3. 核心丢弃 -> 强制召回
    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        ItemStack stack = event.getEntity().getItem();
        if (stack.getItem() instanceof ArmorCoreItem) {
            if (stack.getOrCreateTag().getBoolean("Active")) {
                Player player = event.getPlayer();
                ((ArmorCoreItem) stack.getItem()).recallArmor(player, stack);
            }
        }
    }

    // 4. Tick 检测 (防作弊核心)
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
            Player player = event.player;

            // A. 检查装备栏：如果核心不在背包，移除盔甲
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                    ItemStack armor = player.getItemBySlot(slot);
                    if (isSummonedArmor(armor)) {
                        if(armor.getTag() == null) continue;
                        UUID uuid = armor.getTag().getUUID("CoreUUID");
                        ItemStack core = findCoreByUUID(player, uuid);
                        if (core.isEmpty()) {
                            player.setItemSlot(slot, ItemStack.EMPTY);
                        }
                    }
                }
            }

            // B. [关键修复] 检查普通背包：防止刷装备
            // 如果召唤出来的盔甲出现在了普通物品栏里，立刻销毁
            for (int i = 0; i < player.getInventory().items.size(); ++i) {
                ItemStack stack = player.getInventory().items.get(i);
                if (isSummonedArmor(stack)) {
                    // 发现非法持有的召唤装备 -> 销毁
                    player.getInventory().removeItem(stack);
                    // 可选：给个警告
                    // player.displayClientMessage(Component.literal("§c召唤物极不稳定，脱离力场后瞬间消散了。"), true);
                }
            }
            // 检查副手
            ItemStack offhand = player.getInventory().offhand.get(0);
            if (isSummonedArmor(offhand)) {
                player.getInventory().offhand.set(0, ItemStack.EMPTY);
            }
        }
    }

    private static boolean isSummonedArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean("EternitySummoned");
    }

    private static ItemStack findCoreByUUID(Player player, UUID uuid) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof ArmorCoreItem && stack.hasTag()) {
                if (stack.getTag().hasUUID("CoreUUID") && stack.getTag().getUUID("CoreUUID").equals(uuid)) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static void findAndRecallAllCores(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof ArmorCoreItem) {
                ((ArmorCoreItem) stack.getItem()).recallArmor(player, stack);
            }
        }
    }
}