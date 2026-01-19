package com.angenirina.eternity.menu;

import com.angenirina.eternity.block.ModBlocks;
import com.angenirina.eternity.block.entity.EternityFoundryBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.SlotItemHandler;

public class EternityFoundryMenu extends AbstractContainerMenu {
    public final EternityFoundryBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    // 客户端构造函数
    public EternityFoundryMenu(int pContainerId, Inventory inv, FriendlyByteBuf extraData) {
        this(pContainerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(4));
    }

    // 服务器构造函数
    public EternityFoundryMenu(int pContainerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenuTypes.ETERNITY_FOUNDRY_MENU.get(), pContainerId);
        checkContainerSize(inv, 5);
        blockEntity = ((EternityFoundryBlockEntity) entity);
        this.level = inv.player.level();
        this.data = data;

        // 绑定数据同步
        addDataSlots(data);

        // --- 添加机器槽位 ---
        this.blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(iItemHandler -> {
            // 0: 输入 (上)
            this.addSlot(new SlotItemHandler(iItemHandler, 0, 80, 11));
            // 1: 输入 (左下)
            this.addSlot(new SlotItemHandler(iItemHandler, 1, 62, 47));
            // 2: 输入 (右下)
            this.addSlot(new SlotItemHandler(iItemHandler, 2, 98, 47));
            // 3: 燃料 (左侧)
            this.addSlot(new SlotItemHandler(iItemHandler, 3, 18, 50));
            // 4: 输出 (右侧大格)
            this.addSlot(new SlotItemHandler(iItemHandler, 4, 148, 30));
        });

        // --- 添加玩家背包槽位 (标准位置) ---
        addPlayerInventory(inv);
        addPlayerHotbar(inv);
    }

    // 进度条数据获取器
    public boolean isCrafting() {
        return data.get(0) > 0;
    }

    public int getScaledProgress() {
        int progress = this.data.get(0);
        int maxProgress = this.data.get(1);  // Max Progress
        int progressArrowSize = 26; // 箭头像素长度，请根据你的贴图调整

        return maxProgress != 0 && progress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    public int getScaledFuel() {
        int fuel = this.data.get(2);
        int maxFuel = this.data.get(3);
        int flameSize = 33; // 火焰像素高度

        return maxFuel != 0 && fuel != 0 ? fuel * flameSize / maxFuel : 0;
    }

    public boolean hasFuel() {
        return data.get(2) > 0;
    }

    // Shift键快速转移物品逻辑 (必写，否则Shift会崩)
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_LAST_SLOT_INDEX = 4;
    private static final int VANILLA_FIRST_SLOT_INDEX = 5;
    private static final int VANILLA_LAST_SLOT_INDEX = 41;

    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;  //EMPTY_ITEM
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        // 检查槽位是否在机器内
        if (pIndex < VANILLA_FIRST_SLOT_INDEX) {
            // 尝试从机器移动到玩家背包
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_LAST_SLOT_INDEX, true)) {
                return ItemStack.EMPTY;
            }
        } else if (pIndex < VANILLA_LAST_SLOT_INDEX) {
            // 尝试从玩家背包移动到机器
            if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_LAST_SLOT_INDEX, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, ModBlocks.ETERNITY_FOUNDRY.get());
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