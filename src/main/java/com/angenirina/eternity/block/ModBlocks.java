package com.angenirina.eternity.block;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.item.ModItems;
import com.angenirina.eternity.block.custom.EternityFoundryBlock;
import com.angenirina.eternity.block.custom.CoreUpgradeTableBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Eternity.MOD_ID);

    // ================= 锭的衍生物 (方块) =================

    public static final RegistryObject<Block> DRAGON_BREATH_ALLOY_BLOCK = registerBlock("dragon_breath_alloy_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                    .sound(SoundType.NETHERITE_BLOCK)));

    // 2. 魂能合金块：硬度 1.2 倍 (60.0f)
    public static final RegistryObject<Block> SOUL_ENERGY_ALLOY_BLOCK = registerBlock("soul_energy_alloy_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                    .strength(60.0f, 1200.0f) // 硬度 50 * 1.2 = 60
                    .sound(SoundType.NETHERITE_BLOCK)));

    // 3. 永恒合金块：硬度 1.5 倍 (75.0f)
    public static final RegistryObject<Block> ETERNAL_ALLOY_BLOCK = registerBlock("eternal_alloy_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                    .strength(75.0f, 1200.0f) // 硬度 50 * 1.5 = 75
                    .sound(SoundType.NETHERITE_BLOCK)));

    // ================= 机器方块 (Machines) =================

    // 1. 永恒铸造炉
    // 属性：金属材质，硬度5.0，根据LIT状态发光(15或0)
    public static final RegistryObject<Block> ETERNITY_FOUNDRY = registerBlock("eternity_foundry",
            () -> new EternityFoundryBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(5.0f).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel(state -> state.getValue(EternityFoundryBlock.LIT) ? 15 : 0)));

    // 2. 核心升级台
    // 属性：金属材质，硬度5.0，不发光
    public static final RegistryObject<Block> CORE_UPGRADE_TABLE = registerBlock("core_upgrade_table",
            () -> new CoreUpgradeTableBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(5.0f).requiresCorrectToolForDrops().noOcclusion()));

    // --- 辅助方法：同时注册方块和对应的物品 ---
    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}