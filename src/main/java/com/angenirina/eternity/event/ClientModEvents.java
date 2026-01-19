package com.angenirina.eternity.event;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.menu.ModMenuTypes;
import com.angenirina.eternity.screen.EternityFoundryScreen;
import com.angenirina.eternity.screen.CoreUpgradeTableScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Eternity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // 绑定菜单和屏幕
        event.enqueueWork(() -> {
            // 永恒铸造炉
            MenuScreens.register(ModMenuTypes.ETERNITY_FOUNDRY_MENU.get(), EternityFoundryScreen::new);
            // 核心升级台
            MenuScreens.register(ModMenuTypes.CORE_UPGRADE_TABLE_MENU.get(), CoreUpgradeTableScreen::new);
        });
    }
}