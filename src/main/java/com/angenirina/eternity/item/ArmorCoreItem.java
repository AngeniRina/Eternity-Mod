package com.angenirina.eternity.item;

import com.angenirina.eternity.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class ArmorCoreItem extends Item {

    public enum CoreTier {
        CHAIN, IRON, GOLD, DIAMOND, NETHERITE,
        DRAGON_BREATH, SOUL_ENERGY, ETERNAL
    }

    private final CoreTier tier;

    public ArmorCoreItem(Properties pProperties, CoreTier tier) {
        super(pProperties);
        this.tier = tier;
    }

    // --- 1. 动态耐久上限逻辑 ---
    @Override
    public int getMaxDamage(ItemStack stack) {
        int baseDurability = getBaseDurability();
        int unbreakingLvl = 0;
        if (stack.hasTag()) {
            unbreakingLvl = getStoredEnchantmentLevel(stack.getTag(), Enchantments.UNBREAKING);
        }

        double multiplier = switch (unbreakingLvl) {
            case 1 -> 1.1;
            case 2 -> 1.25;
            case 3 -> 1.5;
            case 4 -> 2.0;
            case 5 -> 2.75;
            default -> 1.0;
        };

        return (int) (baseDurability * multiplier);
    }

    // --- 2. 基础属性 ---
    @Override
    public boolean isEnchantable(ItemStack pStack) { return false; }
    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) { return false; }
    @Override
    public boolean isValidRepairItem(ItemStack pToRepair, ItemStack pRepair) { return false; }

    // --- 3. 物品提示框 ---
    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);

        int currentWeight = getCurrentWeight(pStack);
        int maxCapacity = getMaxCapacity();
        String capString = (this.tier == CoreTier.ETERNAL) ? "∞" : String.valueOf(maxCapacity);

        pTooltipComponents.add(Component.literal("升级槽已使用 [" + currentWeight + "/" + capString + "]")
                .withStyle(ChatFormatting.AQUA));

        CompoundTag tag = pStack.getTag();
        if (tag != null) {
            if (tag.contains("StoredEnchantments", 9)) {
                ListTag list = tag.getList("StoredEnchantments", 10);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag enchTag = list.getCompound(i);
                    Enchantment ech = ForgeRegistries.ENCHANTMENTS.getValue(new net.minecraft.resources.ResourceLocation(enchTag.getString("id")));
                    int lvl = enchTag.getShort("lvl");
                    if (ech != null) {
                        MutableComponent text = ech.getFullname(lvl).copy();
                        pTooltipComponents.add(text.withStyle(ChatFormatting.LIGHT_PURPLE));
                    }
                }
            }
            if (tag.contains("StoredEffects", 9)) {
                ListTag list = tag.getList("StoredEffects", 10);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag effectTag = list.getCompound(i);
                    MobEffect mobEffect = ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation(effectTag.getString("id")));
                    if (mobEffect != null) {
                        pTooltipComponents.add(mobEffect.getDisplayName().copy().withStyle(ChatFormatting.GOLD));
                    }
                }
            }
        }

        if (this.tier != CoreTier.ETERNAL && currentWeight >= maxCapacity) {
            pTooltipComponents.add(Component.literal("当前核心升级已满！").withStyle(ChatFormatting.RED));
        } else {
            int nextCost = 1 + currentWeight;
            pTooltipComponents.add(Component.literal("下一次升级需要: " + nextCost + " 接合魂能")
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    // --- 4. 制作初始化 ---
    @Override
    public void onCraftedBy(ItemStack pStack, Level pLevel, Player pPlayer) {
        super.onCraftedBy(pStack, pLevel, pPlayer);
        if (this.tier == CoreTier.GOLD) {
            CompoundTag tag = pStack.getOrCreateTag();
            setStoredEnchantment(tag, Enchantments.ALL_DAMAGE_PROTECTION, 1);
            addStoredEffect(tag, MobEffects.MOVEMENT_SPEED, 0);
        }
    }

    // --- 5. 交互逻辑 (修改重点) ---
    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack coreStack = pPlayer.getItemInHand(pUsedHand);

        if (!pLevel.isClientSide) {
            // [新增逻辑] 濒死检查 (只剩1点耐久时)
            if (coreStack.getDamageValue() >= coreStack.getMaxDamage() - 1) {
                CompoundTag tag = coreStack.getOrCreateTag();

                // 检查是否已经警告过
                if (tag.getBoolean("CriticalWarned")) {
                    // 第二次点击：直接销毁
                    pPlayer.displayClientMessage(Component.translatable("message.eternity.core_shattered").withStyle(ChatFormatting.DARK_RED), true);

                    // 强制召回 (移除盔甲)
                    recallArmor(pPlayer, coreStack);

                    // 播放破碎音效/动画
                    pPlayer.broadcastBreakEvent(pUsedHand);

                    // 销毁物品
                    coreStack.setCount(0);

                    return InteractionResultHolder.consume(coreStack);
                } else {
                    // 第一次点击：发出警告并标记
                    tag.putBoolean("CriticalWarned", true);
                    pPlayer.displayClientMessage(Component.translatable("message.eternity.core_broken").withStyle(ChatFormatting.RED), true);
                    // 失败返回，阻止本次操作
                    return InteractionResultHolder.fail(coreStack);
                }
            }

            // 正常逻辑：如果耐久正常，清除警告标记 (以防修好后无法使用，虽然目前不能修)
            if(coreStack.hasTag() && coreStack.getTag().contains("CriticalWarned")) {
                coreStack.getTag().remove("CriticalWarned");
            }

            // 冷却检查
            if (pPlayer.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(coreStack);
            }

            boolean isActive = coreStack.getOrCreateTag().getBoolean("Active");

            if (isActive) {
                recallArmor(pPlayer, coreStack);
                pPlayer.displayClientMessage(Component.translatable("message.eternity.core_recalled").withStyle(ChatFormatting.YELLOW), true);
            } else {
                if (!isArmorSlotEmpty(pPlayer)) {
                    pPlayer.displayClientMessage(Component.translatable("message.eternity.armor_slots_not_empty").withStyle(ChatFormatting.RED), true);
                    return InteractionResultHolder.fail(coreStack);
                }

                summonArmor(pPlayer, coreStack);
                pPlayer.displayClientMessage(Component.translatable("message.eternity.core_activated").withStyle(ChatFormatting.GREEN), true);
            }

            pPlayer.getCooldowns().addCooldown(this, 30);
            coreStack.hurtAndBreak(1, pPlayer, (p) -> p.broadcastBreakEvent(pUsedHand));
        }

        return InteractionResultHolder.success(coreStack);
    }

    private void summonArmor(Player player, ItemStack coreStack) {
        CompoundTag tag = coreStack.getOrCreateTag();
        UUID id = UUID.randomUUID();
        tag.putUUID("CoreUUID", id);
        tag.putBoolean("Active", true);

        Item[] armorSet = getArmorSet(this.tier);

        equipArmorPiece(player, EquipmentSlot.HEAD, armorSet[0], id, tag);
        equipArmorPiece(player, EquipmentSlot.CHEST, armorSet[1], id, tag);
        equipArmorPiece(player, EquipmentSlot.LEGS, armorSet[2], id, tag);
        equipArmorPiece(player, EquipmentSlot.FEET, armorSet[3], id, tag);

        applyStoredEffects(player, tag);
    }

    public void recallArmor(Player player, ItemStack coreStack) {
        CompoundTag tag = coreStack.getOrCreateTag();
        if (!tag.hasUUID("CoreUUID")) return;
        UUID coreID = tag.getUUID("CoreUUID");

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                ItemStack equipped = player.getItemBySlot(slot);
                if (equipped.hasTag() && equipped.getTag().hasUUID("CoreUUID") && equipped.getTag().getUUID("CoreUUID").equals(coreID)) {
                    player.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }

        clearStoredEffects(player, tag);
        tag.putBoolean("Active", false);
        tag.remove("CoreUUID");
    }

    private void equipArmorPiece(Player player, EquipmentSlot slot, Item item, UUID id, CompoundTag coreTag) {
        ItemStack stack = new ItemStack(item);
        CompoundTag armorTag = stack.getOrCreateTag();

        armorTag.putUUID("CoreUUID", id);
        armorTag.putBoolean("EternitySummoned", true);
        armorTag.putBoolean("Unbreakable", true);

        stack.enchant(Enchantments.BINDING_CURSE, 1);

        if (coreTag.contains("StoredEnchantments")) {
            ListTag stored = coreTag.getList("StoredEnchantments", 10);
            if (!stored.isEmpty()) {
                ListTag currentEnchants = stack.getOrCreateTag().getList("Enchantments", 10);

                String unbreakingId = ForgeRegistries.ENCHANTMENTS.getKey(Enchantments.UNBREAKING).toString();

                for(int i = 0; i < stored.size(); i++) {
                    CompoundTag ench = stored.getCompound(i);
                    if (!ench.getString("id").equals(unbreakingId)) {
                        currentEnchants.add(ench.copy());
                    }
                }

                if (!currentEnchants.isEmpty()) {
                    stack.getOrCreateTag().put("Enchantments", currentEnchants);
                }
            }
        }
        player.setItemSlot(slot, stack);
    }

    // --- 6. 升级判定逻辑 ---

    public int getMaxCapacity() {
        return switch (this.tier) {
            case CHAIN -> 3;
            case IRON -> 5;
            case GOLD, DIAMOND -> 12;
            case NETHERITE -> 18;
            case DRAGON_BREATH -> 25;
            case SOUL_ENERGY -> 36;
            case ETERNAL -> Integer.MAX_VALUE;
        };
    }

    public int getCurrentWeight(ItemStack coreStack) {
        CompoundTag tag = coreStack.getOrCreateTag();
        int weight = 0;
        if (tag.contains("StoredEnchantments", 9)) {
            ListTag list = tag.getList("StoredEnchantments", 10);
            for (int i = 0; i < list.size(); i++) {
                weight += list.getCompound(i).getShort("lvl");
            }
        }
        if (tag.contains("StoredEffects", 9)) {
            weight += tag.getList("StoredEffects", 10).size();
        }
        return weight;
    }

    public boolean canAcceptUpgrade(ItemStack core, Item upgradeItem) {
        CompoundTag tag = core.getOrCreateTag();
        int currentWeight = getCurrentWeight(core);
        int addedWeight = 0;

        // 密文判定
        if (upgradeItem == ModItems.PROTECTION_CIPHER.get()) {
            if (getStoredEnchantmentLevel(tag, Enchantments.ALL_DAMAGE_PROTECTION) >= 5) return false;
            addedWeight = 1;
        }
        else if (upgradeItem == ModItems.UNBREAKING_CIPHER.get()) {
            if (getStoredEnchantmentLevel(tag, Enchantments.UNBREAKING) >= 5) return false;
            addedWeight = 1;
        }
        else if (upgradeItem == ModItems.FIRE_PROTECTION_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.FIRE_PROTECTION) >= 4) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.BLAST_PROTECTION_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.BLAST_PROTECTION) >= 4) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.PROJECTILE_PROTECTION_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.PROJECTILE_PROTECTION) >= 4) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.THORNS_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.THORNS) >= 3) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.FEATHER_FALLING_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.FALL_PROTECTION) >= 4) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.RESPIRATION_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.RESPIRATION) >= 3) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.AQUA_AFFINITY_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.AQUA_AFFINITY) >= 1) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.DEPTH_STRIDER_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.FROST_WALKER) > 0) return false; if (getStoredEnchantmentLevel(tag, Enchantments.DEPTH_STRIDER) >= 3) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.FROST_WALKER_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.DEPTH_STRIDER) > 0) return false; if (getStoredEnchantmentLevel(tag, Enchantments.FROST_WALKER) >= 2) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.SOUL_SPEED_CIPHER.get()) { if (getStoredEnchantmentLevel(tag, Enchantments.SOUL_SPEED) >= 3) return false; addedWeight = 1; }

        // 精华判定
        else if (upgradeItem == ModItems.SPEED_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.MOVEMENT_SPEED)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.FIRE_RESISTANCE_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.FIRE_RESISTANCE)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.NIGHT_VISION_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.NIGHT_VISION)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.STRENGTH_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.DAMAGE_BOOST)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.REGENERATION_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.REGENERATION)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.JUMP_BOOST_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.JUMP)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.WATER_LUNG_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.WATER_BREATHING)) return false; addedWeight = 1; }
        else if (upgradeItem == ModItems.RESISTANCE_ESSENCE.get()) { if (hasStoredEffect(tag, MobEffects.DAMAGE_RESISTANCE)) return false; addedWeight = 1; }
        else { return false; }

        if (this.tier != CoreTier.ETERNAL && currentWeight + addedWeight > getMaxCapacity()) {
            return false;
        }

        return true;
    }

    // --- 7. 执行升级 ---
    public void addUpgrade(ItemStack core, Item upgradeItem) {
        CompoundTag tag = core.getOrCreateTag();

        if (upgradeItem == ModItems.UNBREAKING_CIPHER.get()) {
            int currentLvl = getStoredEnchantmentLevel(tag, Enchantments.UNBREAKING);
            int newLvl = currentLvl + 1;
            setStoredEnchantment(tag, Enchantments.UNBREAKING, newLvl);

            // 实时更新当前耐久值
            int oldDamage = core.getDamageValue();
            int oldMax = core.getMaxDamage();

            double damageRatio = (double) oldDamage / oldMax;

            double multiplier = switch (newLvl) {
                case 1 -> 1.1; case 2 -> 1.25; case 3 -> 1.5; case 4 -> 2.0; case 5 -> 2.75; default -> 1.0;
            };
            int newMax = (int) (getBaseDurability() * multiplier);
            int newDamage = (int) (newMax * damageRatio);
            core.setDamageValue(newDamage);
        }
        else if (upgradeItem == ModItems.PROTECTION_CIPHER.get()) upgradeEnchant(tag, Enchantments.ALL_DAMAGE_PROTECTION);
        else if (upgradeItem == ModItems.FIRE_PROTECTION_CIPHER.get()) upgradeEnchant(tag, Enchantments.FIRE_PROTECTION);
        else if (upgradeItem == ModItems.BLAST_PROTECTION_CIPHER.get()) upgradeEnchant(tag, Enchantments.BLAST_PROTECTION);
        else if (upgradeItem == ModItems.PROJECTILE_PROTECTION_CIPHER.get()) upgradeEnchant(tag, Enchantments.PROJECTILE_PROTECTION);
        else if (upgradeItem == ModItems.THORNS_CIPHER.get()) upgradeEnchant(tag, Enchantments.THORNS);
        else if (upgradeItem == ModItems.FEATHER_FALLING_CIPHER.get()) upgradeEnchant(tag, Enchantments.FALL_PROTECTION);
        else if (upgradeItem == ModItems.RESPIRATION_CIPHER.get()) upgradeEnchant(tag, Enchantments.RESPIRATION);
        else if (upgradeItem == ModItems.AQUA_AFFINITY_CIPHER.get()) upgradeEnchant(tag, Enchantments.AQUA_AFFINITY);
        else if (upgradeItem == ModItems.DEPTH_STRIDER_CIPHER.get()) upgradeEnchant(tag, Enchantments.DEPTH_STRIDER);
        else if (upgradeItem == ModItems.FROST_WALKER_CIPHER.get()) upgradeEnchant(tag, Enchantments.FROST_WALKER);
        else if (upgradeItem == ModItems.SOUL_SPEED_CIPHER.get()) upgradeEnchant(tag, Enchantments.SOUL_SPEED);

        else if (upgradeItem == ModItems.SPEED_ESSENCE.get()) addStoredEffect(tag, MobEffects.MOVEMENT_SPEED, 0);
        else if (upgradeItem == ModItems.FIRE_RESISTANCE_ESSENCE.get()) addStoredEffect(tag, MobEffects.FIRE_RESISTANCE, 0);
        else if (upgradeItem == ModItems.NIGHT_VISION_ESSENCE.get()) addStoredEffect(tag, MobEffects.NIGHT_VISION, 0);
        else if (upgradeItem == ModItems.STRENGTH_ESSENCE.get()) addStoredEffect(tag, MobEffects.DAMAGE_BOOST, 0);
        else if (upgradeItem == ModItems.REGENERATION_ESSENCE.get()) addStoredEffect(tag, MobEffects.REGENERATION, 0);
        else if (upgradeItem == ModItems.JUMP_BOOST_ESSENCE.get()) addStoredEffect(tag, MobEffects.JUMP, 0);
        else if (upgradeItem == ModItems.WATER_LUNG_ESSENCE.get()) addStoredEffect(tag, MobEffects.WATER_BREATHING, 0);
        else if (upgradeItem == ModItems.RESISTANCE_ESSENCE.get()) addStoredEffect(tag, MobEffects.DAMAGE_RESISTANCE, 0);
    }

    // --- 8. 辅助方法 ---

    private int getBaseDurability() {
        return switch (this.tier) {
            case CHAIN -> 150;
            case IRON -> 220;
            case GOLD -> 100;
            case DIAMOND -> 480;
            case NETHERITE -> 550;
            case DRAGON_BREATH -> 650;
            case SOUL_ENERGY -> 800;
            case ETERNAL -> 1000;
        };
    }

    private void upgradeEnchant(CompoundTag tag, Enchantment enchantment) {
        int current = getStoredEnchantmentLevel(tag, enchantment);
        setStoredEnchantment(tag, enchantment, current + 1);
    }

    private int getStoredEnchantmentLevel(CompoundTag tag, Enchantment enchantment) {
        if (!tag.contains("StoredEnchantments", 9)) return 0;
        ListTag list = tag.getList("StoredEnchantments", 10);
        String id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment).toString();
        for (int i = 0; i < list.size(); i++) {
            if (list.getCompound(i).getString("id").equals(id)) return list.getCompound(i).getShort("lvl");
        }
        return 0;
    }

    private void setStoredEnchantment(CompoundTag tag, Enchantment enchantment, int level) {
        ListTag list;
        if (tag.contains("StoredEnchantments", 9)) list = tag.getList("StoredEnchantments", 10);
        else { list = new ListTag(); tag.put("StoredEnchantments", list); }

        String id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment).toString();
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            CompoundTag enchTag = list.getCompound(i);
            if (enchTag.getString("id").equals(id)) {
                enchTag.putShort("lvl", (short) level);
                found = true; break;
            }
        }
        if (!found) {
            CompoundTag newEnch = new CompoundTag();
            newEnch.putString("id", id);
            newEnch.putShort("lvl", (short) level);
            list.add(newEnch);
        }
    }

    private boolean hasStoredEffect(CompoundTag tag, MobEffect effect) {
        if (!tag.contains("StoredEffects", 9)) return false;
        ListTag list = tag.getList("StoredEffects", 10);
        String id = ForgeRegistries.MOB_EFFECTS.getKey(effect).toString();
        for (int i = 0; i < list.size(); i++) {
            if (list.getCompound(i).getString("id").equals(id)) return true;
        }
        return false;
    }

    private void addStoredEffect(CompoundTag tag, MobEffect effect, int amplifier) {
        ListTag list;
        if (tag.contains("StoredEffects", 9)) list = tag.getList("StoredEffects", 10);
        else { list = new ListTag(); tag.put("StoredEffects", list); }
        CompoundTag effectTag = new CompoundTag();
        effectTag.putString("id", ForgeRegistries.MOB_EFFECTS.getKey(effect).toString());
        effectTag.putInt("amplifier", amplifier);
        list.add(effectTag);
    }

    private void applyStoredEffects(Player player, CompoundTag tag) {
        if (tag.contains("StoredEffects", 9)) {
            ListTag list = tag.getList("StoredEffects", 10);
            for(int i = 0; i < list.size(); i++) {
                CompoundTag effectTag = list.getCompound(i);
                MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation(effectTag.getString("id")));
                if (effect != null) {
                    player.addEffect(new MobEffectInstance(effect, -1, effectTag.getInt("amplifier"), false, false, true));
                }
            }
        }
    }

    private void clearStoredEffects(Player player, CompoundTag tag) {
        if (tag.contains("StoredEffects", 9)) {
            ListTag list = tag.getList("StoredEffects", 10);
            for(int i = 0; i < list.size(); i++) {
                CompoundTag effectTag = list.getCompound(i);
                MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation(effectTag.getString("id")));
                if (effect != null) {
                    player.removeEffect(effect);
                }
            }
        }
    }

    private boolean isArmorSlotEmpty(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() &&
                player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() &&
                player.getItemBySlot(EquipmentSlot.LEGS).isEmpty() &&
                player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    private Item[] getArmorSet(CoreTier tier) {
        return switch (tier) {
            case CHAIN -> new Item[] { Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS };
            case IRON -> new Item[] { Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS };
            case GOLD -> new Item[] { Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS };
            case DIAMOND -> new Item[] { Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS };
            case NETHERITE -> new Item[] { Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS };
            case DRAGON_BREATH -> new Item[] { ModItems.DRAGON_BREATH_HELMET.get(), ModItems.DRAGON_BREATH_CHESTPLATE.get(), ModItems.DRAGON_BREATH_LEGGINGS.get(), ModItems.DRAGON_BREATH_BOOTS.get() };
            case SOUL_ENERGY -> new Item[] { ModItems.SOUL_ENERGY_HELMET.get(), ModItems.SOUL_ENERGY_CHESTPLATE.get(), ModItems.SOUL_ENERGY_LEGGINGS.get(), ModItems.SOUL_ENERGY_BOOTS.get() };
            case ETERNAL -> new Item[] { ModItems.ETERNAL_HELMET.get(), ModItems.ETERNAL_CHESTPLATE.get(), ModItems.ETERNAL_LEGGINGS.get(), ModItems.ETERNAL_BOOTS.get() };
        };
    }
}