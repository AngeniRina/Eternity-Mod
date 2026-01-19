package com.angenirina.eternity.block.entity;

import com.angenirina.eternity.block.custom.CoreUpgradeTableBlock;
import com.angenirina.eternity.item.ModItems;
import com.angenirina.eternity.menu.CoreUpgradeTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CoreUpgradeTableBlockEntity extends BlockEntity implements MenuProvider {

    // 4个槽位：0=核心, 1=升级件, 2=催化剂, 3=输出
    private final ItemStackHandler itemHandler = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            // 这里可以做一些简单的限制，但主要逻辑在 Menu 里处理
            return slot != 3; // 输出槽不允许玩家放入物品
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    public CoreUpgradeTableBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.CORE_UPGRADE_TABLE_BE.get(), pPos, pBlockState);
    }

    // --- 不支持自动化：故意不重写 getCapability ---
    // 这样漏斗和导管就“看”不到这个方块的内部，完美符合你的要求。

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.eternity.core_upgrade_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new CoreUpgradeTableMenu(pContainerId, pPlayerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for(int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    // 提供给 Menu 调用的 Handler 获取方法
    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }
}