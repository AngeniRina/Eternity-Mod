package com.angenirina.eternity.item;

import com.angenirina.eternity.Eternity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

public class ModToolTiers {

    // --- 第一步：定义挖掘等级标签 (TagKey) ---
    // 这些标签决定了该等级的工具能挖哪些特定的“需要更高级工具”的方块
    public static final TagKey<Block> NEEDS_DRAGON_TOOL = BlockTags.create(new ResourceLocation(Eternity.MOD_ID, "needs_dragon_tool"));
    public static final TagKey<Block> NEEDS_SOUL_TOOL = BlockTags.create(new ResourceLocation(Eternity.MOD_ID, "needs_soul_tool"));
    public static final TagKey<Block> NEEDS_ETERNAL_TOOL = BlockTags.create(new ResourceLocation(Eternity.MOD_ID, "needs_eternal_tool"));

    // --- 第二步：注册工具材质 (Tiers) ---

    // 1. 龙息合金：等级5
    public static final Tier DRAGON_BREATH = TierSortingRegistry.registerTier(
            new ForgeTier(5, 2500, 11.0F, 5.0F, 18,
                    NEEDS_DRAGON_TOOL, // <--- 修复点：这里传入 TagKey 而不是 String
                    () -> Ingredient.of(ModItems.DRAGON_BREATH_ALLOY_INGOT.get())),
            new ResourceLocation(Eternity.MOD_ID, "dragon_breath"),
            List.of(Tiers.NETHERITE), List.of());

    // 2. 魂能合金：等级5
    public static final Tier SOUL_ENERGY = TierSortingRegistry.registerTier(
            new ForgeTier(5, 3000, 14.0F, 6.0F, 22,
                    NEEDS_SOUL_TOOL, // <--- 修复点
                    () -> Ingredient.of(ModItems.SOUL_ENERGY_ALLOY_INGOT.get())),
            new ResourceLocation(Eternity.MOD_ID, "soul_energy"),
            List.of(Tiers.NETHERITE), List.of());

    // 3. 永恒合金：等级6
    public static final Tier ETERNAL = TierSortingRegistry.registerTier(
            new ForgeTier(6, 4096, 18.0F, 8.0F, 26,
                    NEEDS_ETERNAL_TOOL, // <--- 修复点
                    () -> Ingredient.of(ModItems.ETERNAL_ALLOY_INGOT.get())),
            new ResourceLocation(Eternity.MOD_ID, "eternal"),
            List.of(Tiers.NETHERITE), List.of());
}