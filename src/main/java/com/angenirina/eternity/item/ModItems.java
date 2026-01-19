package com.angenirina.eternity.item;

import com.angenirina.eternity.Eternity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

public class ModItems {
    // 创建物品注册器
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Eternity.MOD_ID);

    // ================= 1. 工业中间产物 =================

    // 抽离质
    public static final RegistryObject<Item> EXTRACTION_SUBSTANCE = ITEMS.register("extraction_substance",
            () -> new Item(new Item.Properties()));

    // 魂之精华 (特殊燃料：燃烧5秒 = 100 ticks)
    public static final RegistryObject<Item> SOUL_ESSENCE = ITEMS.register("soul_essence",
            () -> new Item(new Item.Properties()) {
                @Override
                public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
                    return 100; // 20 ticks = 1 second
                }
            });

    // 金属融合物
    public static final RegistryObject<Item> METAL_AMALGAM = ITEMS.register("metal_amalgam",
            () -> new Item(new Item.Properties()));
    // 永恒碎片
    public static final RegistryObject<Item> ETERNAL_FRAGMENT = ITEMS.register("eternal_fragment",
            () -> new Item(new Item.Properties()));

    // ================= 2. 高阶合金锭 =================

    // 龙息合金锭
    public static final RegistryObject<Item> DRAGON_BREATH_ALLOY_INGOT = ITEMS.register("dragon_breath_alloy_ingot",
            () -> new Item(new Item.Properties()));

    // 魂能合金锭
    public static final RegistryObject<Item> SOUL_ENERGY_ALLOY_INGOT = ITEMS.register("soul_energy_alloy_ingot",
            () -> new Item(new Item.Properties()));

    // 永恒合金锭
    public static final RegistryObject<Item> ETERNAL_ALLOY_INGOT = ITEMS.register("eternal_alloy_ingot",
            () -> new Item(new Item.Properties()));

    // 魂能体系材料 (5种)
    public static final RegistryObject<Item> WEAK_SOUL_ENERGY = ITEMS.register("weak_soul_energy",
            () -> new Item(new Item.Properties())); // 微弱魂能
    public static final RegistryObject<Item> SOLIDIFIED_SOUL_ENERGY = ITEMS.register("solidified_soul_energy",
            () -> new Item(new Item.Properties())); // 凝实魂能
    public static final RegistryObject<Item> ESSENCE_SOUL_MATTER = ITEMS.register("essence_soul_matter",
            () -> new Item(new Item.Properties())); // 精华魂质
    public static final RegistryObject<Item> CONCENTRATED_SOUL_MATTER = ITEMS.register("concentrated_soul_matter",
            () -> new Item(new Item.Properties())); // 浓缩魂质
    public static final RegistryObject<Item> SOUL_MATTER_COLLOID = ITEMS.register("soul_matter_colloid",
            () -> new Item(new Item.Properties())); // 魂质胶体

    // ================= 2. 叠式战铠核心 (Armor Cores) =================
    // 战铠核心 (Updated)

    // 1. 原版材质核心
    public static final RegistryObject<Item> CHAIN_ARMOR_CORE = ITEMS.register("chain_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(150), ArmorCoreItem.CoreTier.CHAIN));

    public static final RegistryObject<Item> IRON_ARMOR_CORE = ITEMS.register("iron_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(220), ArmorCoreItem.CoreTier.IRON));

    public static final RegistryObject<Item> GOLD_ARMOR_CORE = ITEMS.register("gold_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(100), ArmorCoreItem.CoreTier.GOLD));

    public static final RegistryObject<Item> DIAMOND_ARMOR_CORE = ITEMS.register("diamond_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(480), ArmorCoreItem.CoreTier.DIAMOND));

    public static final RegistryObject<Item> NETHERITE_ARMOR_CORE = ITEMS.register("netherite_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(550).fireResistant(), ArmorCoreItem.CoreTier.NETHERITE));

    // 2. 模组合金核心
    public static final RegistryObject<Item> DRAGON_BREATH_ARMOR_CORE = ITEMS.register("dragon_breath_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(650).fireResistant(), ArmorCoreItem.CoreTier.DRAGON_BREATH));

    public static final RegistryObject<Item> SOUL_ENERGY_ARMOR_CORE = ITEMS.register("soul_energy_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(800).fireResistant(), ArmorCoreItem.CoreTier.SOUL_ENERGY));

    public static final RegistryObject<Item> ETERNAL_ARMOR_CORE = ITEMS.register("eternal_armor_core",
            () -> new ArmorCoreItem(new Item.Properties().durability(1000).fireResistant(), ArmorCoreItem.CoreTier.ETERNAL));

    // ================= 3. 召唤出的盔甲实体 (Summoned Armor) =================

    // 1. 龙息套装
    public static final RegistryObject<Item> DRAGON_BREATH_HELMET = ITEMS.register("dragon_breath_helmet",
            () -> new ArmorItem(ModArmorMaterials.DRAGON_BREATH, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_CHESTPLATE = ITEMS.register("dragon_breath_chestplate",
            () -> new ArmorItem(ModArmorMaterials.DRAGON_BREATH, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_LEGGINGS = ITEMS.register("dragon_breath_leggings",
            () -> new ArmorItem(ModArmorMaterials.DRAGON_BREATH, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_BOOTS = ITEMS.register("dragon_breath_boots",
            () -> new ArmorItem(ModArmorMaterials.DRAGON_BREATH, ArmorItem.Type.BOOTS, new Item.Properties()));

    // 2. 魂能套装
    public static final RegistryObject<Item> SOUL_ENERGY_HELMET = ITEMS.register("soul_energy_helmet",
            () -> new ArmorItem(ModArmorMaterials.SOUL_ENERGY, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_CHESTPLATE = ITEMS.register("soul_energy_chestplate",
            () -> new ArmorItem(ModArmorMaterials.SOUL_ENERGY, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_LEGGINGS = ITEMS.register("soul_energy_leggings",
            () -> new ArmorItem(ModArmorMaterials.SOUL_ENERGY, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_BOOTS = ITEMS.register("soul_energy_boots",
            () -> new ArmorItem(ModArmorMaterials.SOUL_ENERGY, ArmorItem.Type.BOOTS, new Item.Properties()));

    // 3. 永恒套装
    public static final RegistryObject<Item> ETERNAL_HELMET = ITEMS.register("eternal_helmet",
            () -> new ArmorItem(ModArmorMaterials.ETERNAL, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_CHESTPLATE = ITEMS.register("eternal_chestplate",
            () -> new ArmorItem(ModArmorMaterials.ETERNAL, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_LEGGINGS = ITEMS.register("eternal_leggings",
            () -> new ArmorItem(ModArmorMaterials.ETERNAL, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_BOOTS = ITEMS.register("eternal_boots",
            () -> new ArmorItem(ModArmorMaterials.ETERNAL, ArmorItem.Type.BOOTS, new Item.Properties()));

    // ================= 4. 升级组件 (Upgrade Components) =================

    // --- 关键催化剂 ---
    public static final RegistryObject<Item> BINDING_SOUL_ENERGY = ITEMS.register("binding_soul_energy",
            () -> new Item(new Item.Properties()));

    // --- 药液精华 (Potion Essences) ---
    public static final RegistryObject<Item> FIRE_RESISTANCE_ESSENCE = ITEMS.register("fire_resistance_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NIGHT_VISION_ESSENCE = ITEMS.register("night_vision_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STRENGTH_ESSENCE = ITEMS.register("strength_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> REGENERATION_ESSENCE = ITEMS.register("regeneration_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SPEED_ESSENCE = ITEMS.register("speed_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> JUMP_BOOST_ESSENCE = ITEMS.register("jump_boost_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WATER_LUNG_ESSENCE = ITEMS.register("water_lung_essence",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RESISTANCE_ESSENCE = ITEMS.register("resistance_essence",
            () -> new Item(new Item.Properties()));

    // --- 附魔密文 (Enchantment Ciphers) ---
    // 逻辑注：实际附魔逻辑由核心升级台处理
    public static final RegistryObject<Item> PROTECTION_CIPHER = ITEMS.register("protection_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FIRE_PROTECTION_CIPHER = ITEMS.register("fire_protection_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BLAST_PROTECTION_CIPHER = ITEMS.register("blast_protection_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PROJECTILE_PROTECTION_CIPHER = ITEMS.register("projectile_protection_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> THORNS_CIPHER = ITEMS.register("thorns_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> UNBREAKING_CIPHER = ITEMS.register("unbreaking_cipher",
            () -> new Item(new Item.Properties())); // 作用于核心耐久
    public static final RegistryObject<Item> FEATHER_FALLING_CIPHER = ITEMS.register("feather_falling_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RESPIRATION_CIPHER = ITEMS.register("respiration_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> AQUA_AFFINITY_CIPHER = ITEMS.register("aqua_affinity_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_STRIDER_CIPHER = ITEMS.register("depth_strider_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FROST_WALKER_CIPHER = ITEMS.register("frost_walker_cipher",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_SPEED_CIPHER = ITEMS.register("soul_speed_cipher",
            () -> new Item(new Item.Properties()));

    // ================= 5. 超限工具与武器 (Hyper-Tools & Weapons) =================

    // --- 1. 龙息系列 (等级5, 攻速标准) ---
    // 剑：伤害 5+4=9, 攻速 -2.4F (即 4.0-2.4=1.6)
    public static final RegistryObject<Item> DRAGON_BREATH_SWORD = ITEMS.register("dragon_breath_sword",
            () -> new SwordItem(ModToolTiers.DRAGON_BREATH, 4, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_PICKAXE = ITEMS.register("dragon_breath_pickaxe",
            () -> new PickaxeItem(ModToolTiers.DRAGON_BREATH, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_AXE = ITEMS.register("dragon_breath_axe",
            () -> new AxeItem(ModToolTiers.DRAGON_BREATH, 6.0F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_SHOVEL = ITEMS.register("dragon_breath_shovel",
            () -> new ShovelItem(ModToolTiers.DRAGON_BREATH, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> DRAGON_BREATH_HOE = ITEMS.register("dragon_breath_hoe",
            () -> new HoeItem(ModToolTiers.DRAGON_BREATH, -2, 0.0F, new Item.Properties()));

    // --- 2. 魂能系列 (等级5, 攻速较快) ---
    // 剑：伤害 6+5=11, 攻速 -2.2F (即 4.0-2.2=1.8)
    public static final RegistryObject<Item> SOUL_ENERGY_SWORD = ITEMS.register("soul_energy_sword",
            () -> new SwordItem(ModToolTiers.SOUL_ENERGY, 5, -2.2F, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_PICKAXE = ITEMS.register("soul_energy_pickaxe",
            () -> new PickaxeItem(ModToolTiers.SOUL_ENERGY, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_AXE = ITEMS.register("soul_energy_axe",
            () -> new AxeItem(ModToolTiers.SOUL_ENERGY, 6.0F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_SHOVEL = ITEMS.register("soul_energy_shovel",
            () -> new ShovelItem(ModToolTiers.SOUL_ENERGY, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> SOUL_ENERGY_HOE = ITEMS.register("soul_energy_hoe",
            () -> new HoeItem(ModToolTiers.SOUL_ENERGY, -2, 0.0F, new Item.Properties()));

    // --- 3. 永恒系列 (等级6, 攻速极快) ---
    // 剑：伤害 8+7=15, 攻速 -2.0F (即 4.0-2.0=2.0)
    public static final RegistryObject<Item> ETERNAL_SWORD = ITEMS.register("eternal_sword",
            () -> new SwordItem(ModToolTiers.ETERNAL, 7, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_PICKAXE = ITEMS.register("eternal_pickaxe",
            () -> new PickaxeItem(ModToolTiers.ETERNAL, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_AXE = ITEMS.register("eternal_axe",
            () -> new AxeItem(ModToolTiers.ETERNAL, 6.0F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_SHOVEL = ITEMS.register("eternal_shovel",
            () -> new ShovelItem(ModToolTiers.ETERNAL, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> ETERNAL_HOE = ITEMS.register("eternal_hoe",
            () -> new HoeItem(ModToolTiers.ETERNAL, -3, 0.0F, new Item.Properties()));

    // 注册方法，供主类调用
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}