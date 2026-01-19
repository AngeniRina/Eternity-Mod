package com.angenirina.eternity.menu;

import com.angenirina.eternity.block.ModBlocks;
import com.angenirina.eternity.block.entity.CoreUpgradeTableBlockEntity;
import com.angenirina.eternity.item.ModItems;
import com.angenirina.eternity.item.ArmorCoreItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class CoreUpgradeTableMenu extends AbstractContainerMenu {
    public final CoreUpgradeTableBlockEntity blockEntity;
    private final Level level;

    public CoreUpgradeTableMenu(int pContainerId, Inventory inv, FriendlyByteBuf extraData) {
        this(pContainerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    public CoreUpgradeTableMenu(int pContainerId, Inventory inv, BlockEntity entity) {
        super(ModMenuTypes.CORE_UPGRADE_TABLE_MENU.get(), pContainerId);
        blockEntity = ((CoreUpgradeTableBlockEntity) entity);
        this.level = inv.player.level();

        var itemHandler = blockEntity.getItemHandler();

        // Slot 0: 核心
        this.addSlot(new SlotItemHandler(itemHandler, 0, 30, 47) {
            @Override public void setChanged() { super.setChanged(); updateResult(); }
        });

        // Slot 1: 升级材料 (密文/精华)
        this.addSlot(new SlotItemHandler(itemHandler, 1, 48, 47) {
            @Override public void setChanged() { super.setChanged(); updateResult(); }
        });

        // Slot 2: 催化剂 (接合魂能)
        this.addSlot(new SlotItemHandler(itemHandler, 2, 66, 47) {
            @Override public void setChanged() { super.setChanged(); updateResult(); }
        });

        // Slot 3: 输出槽
        this.addSlot(new SlotItemHandler(itemHandler, 3, 124, 47) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }

            @Override
            public void onTake(Player pPlayer, ItemStack pStack) {
                // === 关键逻辑：物品消耗 ===

                // 1. 计算消耗量 (Cost)
                // 必须根据 Slot 0 里的原始核心来算，因为 Slot 3 里的成品权重已经变了
                ItemStack originalCore = itemHandler.getStackInSlot(0);
                int cost = 1; // 默认防错值
                if (!originalCore.isEmpty() && originalCore.getItem() instanceof ArmorCoreItem coreItem) {
                    // 公式: 1 (基数) + 当前权重
                    cost = 1 + coreItem.getCurrentWeight(originalCore);
                }

                // 2. 执行扣除
                itemHandler.extractItem(0, 1, false); // 扣除核心
                itemHandler.extractItem(1, 1, false); // 扣除密文/精华
                itemHandler.extractItem(2, cost, false); // 扣除对应数量的魂能

                super.onTake(pPlayer, pStack);
            }
        });

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
    }

    private void updateResult() {
        var handler = blockEntity.getItemHandler();
        ItemStack coreStack = handler.getStackInSlot(0);
        ItemStack upgradeStack = handler.getStackInSlot(1);
        ItemStack catalystStack = handler.getStackInSlot(2);

        // 1. 基础非空检查
        if (coreStack.isEmpty() || upgradeStack.isEmpty() || catalystStack.isEmpty()) {
            handler.setStackInSlot(3, ItemStack.EMPTY);
            return;
        }

        // 2. 类型检查
        if (!(coreStack.getItem() instanceof ArmorCoreItem coreItem)) {
            handler.setStackInSlot(3, ItemStack.EMPTY);
            return;
        }

        // 3. 催化剂类型检查
        if (!catalystStack.is(ModItems.BINDING_SOUL_ENERGY.get())) {
            handler.setStackInSlot(3, ItemStack.EMPTY);
            return;
        }

        // 4. 计算所需催化剂数量
        // 逻辑：消耗 = 1 + 当前权重
        int currentWeight = coreItem.getCurrentWeight(coreStack);
        int requiredCost = 1 + currentWeight;

        // 检查数量是否足够
        if (catalystStack.getCount() < requiredCost) {
            handler.setStackInSlot(3, ItemStack.EMPTY);
            return;
        }

        // 5. 核心逻辑判断 (容量 & 规则)
        Item upgradeItem = upgradeStack.getItem();
        if (coreItem.canAcceptUpgrade(coreStack, upgradeItem)) {
            // 生成预览成品
            ItemStack resultStack = coreStack.copy();
            resultStack.setCount(1);
            coreItem.addUpgrade(resultStack, upgradeItem);

            handler.setStackInSlot(3, resultStack);
        } else {
            handler.setStackInSlot(3, ItemStack.EMPTY);
        }
    }

    // 标准 Shift 转移逻辑
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_LAST_SLOT_INDEX = 3;
    private static final int VANILLA_FIRST_SLOT_INDEX = 4;
    private static final int VANILLA_LAST_SLOT_INDEX = 40;

    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (pIndex < VANILLA_FIRST_SLOT_INDEX) {
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_LAST_SLOT_INDEX, true)) {
                return ItemStack.EMPTY;
            }
        } else if (pIndex < VANILLA_LAST_SLOT_INDEX) {
            if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_LAST_SLOT_INDEX, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0) sourceSlot.set(ItemStack.EMPTY);
        else sourceSlot.setChanged();
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, ModBlocks.CORE_UPGRADE_TABLE.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}