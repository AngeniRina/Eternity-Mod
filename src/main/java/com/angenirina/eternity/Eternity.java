package com.angenirina.eternity;

import com.angenirina.eternity.block.ModBlocks;
import com.angenirina.eternity.block.entity.ModBlockEntities;
import com.angenirina.eternity.item.ModCreativeModTabs;
import com.angenirina.eternity.item.ModItems;
import com.angenirina.eternity.menu.ModMenuTypes;
import com.angenirina.eternity.recipe.ModRecipes;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.lang.reflect.Field;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Eternity.MOD_ID)
public class Eternity
{
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "eternity";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

/* // Create a Deferred Register to hold Blocks which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    //
 */

    public Eternity(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 1. 注册物品
        ModItems.register(modEventBus);
        // 2. 注册方块
        ModBlocks.register(modEventBus);
        // 3. 注册物品栏
        ModCreativeModTabs.register(modEventBus);
        // 4. 注册方块实体 (Block Entities)
        ModBlockEntities.register(modEventBus);
        // 5. 注册菜单类型 (Menus)
        ModMenuTypes.register(modEventBus);
        // 6. 配方注册
        ModRecipes.register(modEventBus);

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        LOGGER.info("HELLO FROM COMMON SETUP");

        // ... (保留) ...
        if (Config.logDirtBlock) LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));
        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);
        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));

        //修改基岩 BlockState 的硬度
        event.enqueueWork(() -> {
            try {
                LOGGER.info("Eternity Mod: Attempting to modify Bedrock hardness...");

                // 1. 获取 BlockBehaviour.BlockStateBase 类 (这是 BlockState 的父类)
                // 在 SRG 映射下，我们需要找 destroySpeed 字段
                // 1.20.1 SRG: destroySpeed -> f_60625_ (注意：不是 f_60439_，那是 Block 类的)
                Class<?> blockStateBaseClass = Class.forName("net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase");

                Field destroySpeedField = null;

                // 2. 尝试获取字段
                try {
                    // 尝试 SRG 名 (发布/构建环境)
                    destroySpeedField = ObfuscationReflectionHelper.findField(blockStateBaseClass, "f_60625_");
                } catch (Exception e) {
                    // 尝试 Mojang 名 (开发环境)
                    try {
                        destroySpeedField = blockStateBaseClass.getDeclaredField("destroySpeed");
                    } catch (Exception ex) {
                        LOGGER.error("Could not find destroySpeed field in BlockStateBase!");
                        return;
                    }
                }

                // 3. 解锁权限
                destroySpeedField.setAccessible(true);

                // 4. 获取基岩的所有状态
                var states = Blocks.BEDROCK.getStateDefinition().getPossibleStates();

                for (var state : states) {
                    // 修改硬度为 50.0F
                    destroySpeedField.setFloat(state, 50.0F);
                }

                LOGGER.info("!!! SUCCESS: Bedrock BlockState hardness changed to 50.0F !!!");

            } catch (Exception e) {
                LOGGER.error("Eternity Mod: Critical error while modifying Bedrock State!", e);
            }
        });
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        /*if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
            event.accept(EXAMPLE_BLOCK_ITEM);*/
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
    }
}