package com.angenirina.eternity.item;

import com.angenirina.eternity.Eternity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    // 1. 龙息：比下界合金略强 (护甲+1, 抗性0.3)
    DRAGON_BREATH("dragon_breath", 40, new int[]{4, 7, 9, 4}, 18,
            SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.3F,
            () -> Ingredient.of(ModItems.DRAGON_BREATH_ALLOY_INGOT.get())),

    // 2. 魂能：更强 (护甲+2, 抗性0.5)
    SOUL_ENERGY("soul_energy", 45, new int[]{5, 8, 10, 5}, 22,
            SoundEvents.ARMOR_EQUIP_ELYTRA, 4.5F, 0.5F,
            () -> Ingredient.of(ModItems.SOUL_ENERGY_ALLOY_INGOT.get())),

    // 3. 永恒：终极 (护甲+4, 抗性1.0 MAX)
    ETERNAL("eternal", 50, new int[]{7, 10, 12, 7}, 26,
            SoundEvents.ARMOR_EQUIP_GOLD, 5.0F, 1.0F,
            () -> Ingredient.of(ModItems.ETERNAL_ALLOY_INGOT.get()));

    // --- 以下为模板代码，无需修改 ---
    private static final int[] BASE_DURABILITY = {11, 16, 15, 13};
    private final String name;
    private final int durabilityMultiplier;
    private final int[] protectionAmounts;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repairIngredient;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] protectionAmounts, int enchantmentValue, SoundEvent equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmounts = protectionAmounts;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return BASE_DURABILITY[type.ordinal()] * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return this.protectionAmounts[type.ordinal()];
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public String getName() {
        return Eternity.MOD_ID + ":" + this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}