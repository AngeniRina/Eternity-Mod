package com.angenirina.eternity.block.entity;

import com.angenirina.eternity.block.custom.EternityFoundryBlock;
import com.angenirina.eternity.item.ModItems;
import com.angenirina.eternity.menu.EternityFoundryMenu;
import com.angenirina.eternity.recipe.EternityFoundryRecipe; // 导入配方类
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
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional; // 必须导入 Optional

public class EternityFoundryBlockEntity extends BlockEntity implements MenuProvider {
    // 槽位索引定义
    // 0,1,2: 输入 | 3: 燃料 | 4: 输出
    private final ItemStackHandler itemHandler = new ItemStackHandler(5) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            // 槽位限制逻辑
            if (slot == 3) {
                // 燃料槽只允许放魂之精华 (保持原样)
                return stack.is(ModItems.SOUL_ESSENCE.get());
            }
            if (slot == 4) {
                return false; // 输出槽不允许玩家放入物品
            }
            return super.isItemValid(slot, stack);
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    // 数据同步 (进度条, 燃烧时间)
    protected final ContainerData data;
    private int progress = 0;
    // [修改点1] 30秒 = 600 ticks
    private int maxProgress = 600;
    private int fuelTime = 0;
    private int maxFuelTime = 0;

    public EternityFoundryBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.ETERNITY_FOUNDRY_BE.get(), pPos, pBlockState);
        this.data = new ContainerData() {
            @Override
            public int get(int pIndex) {
                return switch (pIndex) {
                    case 0 -> EternityFoundryBlockEntity.this.progress;
                    case 1 -> EternityFoundryBlockEntity.this.maxProgress;
                    case 2 -> EternityFoundryBlockEntity.this.fuelTime;
                    case 3 -> EternityFoundryBlockEntity.this.maxFuelTime;
                    default -> 0;
                };
            }

            @Override
            public void set(int pIndex, int pValue) {
                switch (pIndex) {
                    case 0 -> EternityFoundryBlockEntity.this.progress = pValue;
                    case 1 -> EternityFoundryBlockEntity.this.maxProgress = pValue;
                    case 2 -> EternityFoundryBlockEntity.this.fuelTime = pValue;
                    case 3 -> EternityFoundryBlockEntity.this.maxFuelTime = pValue;
                }
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
    }

    // --- 核心 Tick 逻辑 (每 tick 执行一次) ---
    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, EternityFoundryBlockEntity pEntity) {
        if (pLevel.isClientSide()) {
            return;
        }

        // 1. 处理燃料消耗
        if (pEntity.isLit()) {
            pEntity.fuelTime--;
        }

        // 2. 检查是否需要点火
        if (pEntity.hasRecipe()) {
            // 如果没火了，或者火快灭了但还有配方，尝试续火
            if (!pEntity.isLit()) {
                // 如果有配方但没燃料，且燃料槽有魂之精华
                if (pEntity.hasFuelInSlot()) {
                    pEntity.consumeFuel();
                    setLit(pLevel, pPos, pState, true);
                }
            }

            // 有火且有配方 -> 增加进度 (只有点燃状态才跑进度)
            if (pEntity.isLit()) {
                pEntity.progress++;
                if (pEntity.progress >= pEntity.maxProgress) {
                    pEntity.craftItem();
                    pEntity.resetProgress();
                }
            }
        } else {
            // 没有配方在跑，重置进度
            pEntity.resetProgress();
        }

        // 3. 处理工作进度倒退 (可选：没火了进度倒退)
        if (!pEntity.isLit() && pEntity.progress > 0) {
            pEntity.progress = Math.max(0, pEntity.progress - 2);
        }

        // 4. 更新方块状态 (发光)
        // 只有当火灭了且没有在燃烧时才熄灭状态
        if (pEntity.fuelTime <= 0 && pState.getValue(EternityFoundryBlock.LIT)) {
            setLit(pLevel, pPos, pState, false);
        }
    }

    // --- 辅助逻辑方法 ---

    private boolean isLit() {
        return this.fuelTime > 0;
    }

    private boolean hasFuelInSlot() {
        // 保持使用 SOUL_ESSENCE
        return this.itemHandler.getStackInSlot(3).is(ModItems.SOUL_ESSENCE.get());
    }

    private void consumeFuel() {
        this.itemHandler.extractItem(3, 1, false);
        // [修改点2] 5秒 = 100 ticks (保持不变，确认符合要求)
        this.fuelTime = 100;
        this.maxFuelTime = 100;
    }

    // --- 新的配方逻辑 (集成修正版) ---

    private Optional<EternityFoundryRecipe> getCurrentRecipe() {
        SimpleContainer inventory = new SimpleContainer(this.itemHandler.getSlots());
        for(int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, this.itemHandler.getStackInSlot(i));
        }

        return this.level.getRecipeManager().getRecipeFor(EternityFoundryRecipe.Type.INSTANCE, inventory, level);
    }

    private void craftItem() {
        Optional<EternityFoundryRecipe> recipe = getCurrentRecipe();
        ItemStack result = recipe.get().getResultItem(null);

        // 1. 消耗原料 (Slot 0, 1, 2 各消耗1个)
        this.itemHandler.extractItem(0, 1, false);
        this.itemHandler.extractItem(1, 1, false);
        this.itemHandler.extractItem(2, 1, false);

        // 2. 产出成品 (Slot 4 是输出槽)
        this.itemHandler.setStackInSlot(4, new ItemStack(result.getItem(),
                this.itemHandler.getStackInSlot(4).getCount() + result.getCount()));
    }

    private boolean hasRecipe() {
        Optional<EternityFoundryRecipe> recipe = getCurrentRecipe();

        if (recipe.isEmpty()) {
            return false;
        }
        ItemStack result = recipe.get().getResultItem(null);

        // 传入 ItemStack 进行检查
        return canInsertAmountIntoOutputSlot(result) && canInsertItemIntoOutputSlot(result);
    }

    // 检查输出槽类型是否匹配 (Slot 4)
    private boolean canInsertItemIntoOutputSlot(ItemStack result) {
        return this.itemHandler.getStackInSlot(4).isEmpty() ||
                this.itemHandler.getStackInSlot(4).getItem() == result.getItem();
    }

    // 检查输出槽数量是否已满 (Slot 4)
    private boolean canInsertAmountIntoOutputSlot(ItemStack result) {
        return this.itemHandler.getStackInSlot(4).getMaxStackSize() >
                this.itemHandler.getStackInSlot(4).getCount() + result.getCount() - 1;
    }

    private void resetProgress() {
        this.progress = 0;
    }

    private static void setLit(Level level, BlockPos pos, BlockState state, boolean lit) {
        level.setBlock(pos, state.setValue(EternityFoundryBlock.LIT, lit), 3);
    }

    // --- 标准方法 (Capabilities, NBT, Menu) ---

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.eternity.eternity_foundry");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new EternityFoundryMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if(cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        return super.getCapability(cap, side);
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
        pTag.putInt("eternity_foundry.progress", progress);
        pTag.putInt("eternity_foundry.fuelTime", fuelTime);
        pTag.putInt("eternity_foundry.maxFuelTime", maxFuelTime);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        progress = pTag.getInt("eternity_foundry.progress");
        fuelTime = pTag.getInt("eternity_foundry.fuelTime");
        maxFuelTime = pTag.getInt("eternity_foundry.maxFuelTime");
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for(int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }
}