package com.angenirina.eternity.item;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Eternity.MOD_ID);

    public static final RegistryObject<CreativeModeTab> ETERNITY_TAB = CREATIVE_MODE_TABS.register("eternity_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.ETERNAL_ALLOY_INGOT.get())) // 使用永恒合金锭作为图标
                    .title(Component.translatable("itemGroup.eternity_tab"))
                    .displayItems((pParameters, pOutput) -> {
                        // 添加物品
                        pOutput.accept(ModItems.EXTRACTION_SUBSTANCE.get());
                        pOutput.accept(ModItems.SOUL_ESSENCE.get());
                        pOutput.accept(ModItems.METAL_AMALGAM.get());
                        pOutput.accept(ModItems.ETERNAL_FRAGMENT.get());

                        pOutput.accept(ModItems.DRAGON_BREATH_ALLOY_INGOT.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_ALLOY_INGOT.get());
                        pOutput.accept(ModItems.ETERNAL_ALLOY_INGOT.get());

                        // --- 魂能体系材料 ---
                        pOutput.accept(ModItems.WEAK_SOUL_ENERGY.get());         // 微弱魂能
                        pOutput.accept(ModItems.SOLIDIFIED_SOUL_ENERGY.get());   // 凝实魂能
                        pOutput.accept(ModItems.ESSENCE_SOUL_MATTER.get());      // 精华魂质
                        pOutput.accept(ModItems.CONCENTRATED_SOUL_MATTER.get()); // 浓缩魂质
                        pOutput.accept(ModItems.SOUL_MATTER_COLLOID.get());      // 魂质胶体


                        // 升级组件
                        pOutput.accept(ModItems.BINDING_SOUL_ENERGY.get());

                        // 药液精华
                        pOutput.accept(ModItems.FIRE_RESISTANCE_ESSENCE.get());
                        pOutput.accept(ModItems.NIGHT_VISION_ESSENCE.get());
                        pOutput.accept(ModItems.STRENGTH_ESSENCE.get());
                        pOutput.accept(ModItems.REGENERATION_ESSENCE.get());
                        pOutput.accept(ModItems.SPEED_ESSENCE.get());
                        pOutput.accept(ModItems.JUMP_BOOST_ESSENCE.get());
                        pOutput.accept(ModItems.WATER_LUNG_ESSENCE.get());
                        pOutput.accept(ModItems.RESISTANCE_ESSENCE.get());

                        // 附魔密文
                        pOutput.accept(ModItems.PROTECTION_CIPHER.get());
                        pOutput.accept(ModItems.FIRE_PROTECTION_CIPHER.get());
                        pOutput.accept(ModItems.BLAST_PROTECTION_CIPHER.get());
                        pOutput.accept(ModItems.PROJECTILE_PROTECTION_CIPHER.get());
                        pOutput.accept(ModItems.THORNS_CIPHER.get());
                        pOutput.accept(ModItems.UNBREAKING_CIPHER.get());
                        pOutput.accept(ModItems.FEATHER_FALLING_CIPHER.get());
                        pOutput.accept(ModItems.RESPIRATION_CIPHER.get());
                        pOutput.accept(ModItems.AQUA_AFFINITY_CIPHER.get());
                        pOutput.accept(ModItems.DEPTH_STRIDER_CIPHER.get());
                        pOutput.accept(ModItems.FROST_WALKER_CIPHER.get());
                        pOutput.accept(ModItems.SOUL_SPEED_CIPHER.get());

                        // 添加方块
                        pOutput.accept(ModBlocks.DRAGON_BREATH_ALLOY_BLOCK.get());
                        pOutput.accept(ModBlocks.SOUL_ENERGY_ALLOY_BLOCK.get());
                        pOutput.accept(ModBlocks.ETERNAL_ALLOY_BLOCK.get());

                        //机器
                        pOutput.accept(ModBlocks.ETERNITY_FOUNDRY.get());
                        pOutput.accept(ModBlocks.CORE_UPGRADE_TABLE.get());

                        // 战铠核心
                        // 原版
                        pOutput.accept(ModItems.CHAIN_ARMOR_CORE.get());
                        pOutput.accept(ModItems.IRON_ARMOR_CORE.get());
                        pOutput.accept(ModItems.GOLD_ARMOR_CORE.get());
                        pOutput.accept(ModItems.DIAMOND_ARMOR_CORE.get());
                        pOutput.accept(ModItems.NETHERITE_ARMOR_CORE.get());
                        // 新增
                        pOutput.accept(ModItems.DRAGON_BREATH_ARMOR_CORE.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_ARMOR_CORE.get());
                        pOutput.accept(ModItems.ETERNAL_ARMOR_CORE.get());

                        // 超限工具与武器
                        // 龙息
                        pOutput.accept(ModItems.DRAGON_BREATH_SWORD.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_PICKAXE.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_AXE.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_SHOVEL.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_HOE.get());
                        // 魂能
                        pOutput.accept(ModItems.SOUL_ENERGY_SWORD.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_PICKAXE.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_AXE.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_SHOVEL.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_HOE.get());
                        // 永恒
                        pOutput.accept(ModItems.ETERNAL_SWORD.get());
                        pOutput.accept(ModItems.ETERNAL_PICKAXE.get());
                        pOutput.accept(ModItems.ETERNAL_AXE.get());
                        pOutput.accept(ModItems.ETERNAL_SHOVEL.get());
                        pOutput.accept(ModItems.ETERNAL_HOE.get());

                        //召唤出的盔甲实体 (Summoned Armor)
                        // 龙息套
                        pOutput.accept(ModItems.DRAGON_BREATH_HELMET.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_CHESTPLATE.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_LEGGINGS.get());
                        pOutput.accept(ModItems.DRAGON_BREATH_BOOTS.get());
                        // 魂能套
                        pOutput.accept(ModItems.SOUL_ENERGY_HELMET.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_CHESTPLATE.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_LEGGINGS.get());
                        pOutput.accept(ModItems.SOUL_ENERGY_BOOTS.get());
                        // 永恒套
                        pOutput.accept(ModItems.ETERNAL_HELMET.get());
                        pOutput.accept(ModItems.ETERNAL_CHESTPLATE.get());
                        pOutput.accept(ModItems.ETERNAL_LEGGINGS.get());
                        pOutput.accept(ModItems.ETERNAL_BOOTS.get());


                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}