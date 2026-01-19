package com.angenirina.eternity.block.entity;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Eternity.MOD_ID);

    // 注册永恒铸造炉的实体
    public static final RegistryObject<BlockEntityType<EternityFoundryBlockEntity>> ETERNITY_FOUNDRY_BE =
            BLOCK_ENTITIES.register("eternity_foundry_be",
                    () -> BlockEntityType.Builder.of(EternityFoundryBlockEntity::new,
                            ModBlocks.ETERNITY_FOUNDRY.get()).build(null));

    // 注册核心升级台实体
    public static final RegistryObject<BlockEntityType<CoreUpgradeTableBlockEntity>> CORE_UPGRADE_TABLE_BE =
            BLOCK_ENTITIES.register("core_upgrade_table_be",
                    () -> BlockEntityType.Builder.of(CoreUpgradeTableBlockEntity::new,
                            ModBlocks.CORE_UPGRADE_TABLE.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}