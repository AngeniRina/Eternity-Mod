package com.angenirina.eternity.menu;

import com.angenirina.eternity.Eternity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Eternity.MOD_ID);

    //永恒铸造炉
    public static final RegistryObject<MenuType<EternityFoundryMenu>> ETERNITY_FOUNDRY_MENU =
            registerMenuType("eternity_foundry_menu", EternityFoundryMenu::new);
    //核心升级台
    public static final RegistryObject<MenuType<CoreUpgradeTableMenu>> CORE_UPGRADE_TABLE_MENU =
            registerMenuType("core_upgrade_table_menu", CoreUpgradeTableMenu::new);

    private static <T extends AbstractContainerMenu> RegistryObject<MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENUS.register(name, () -> IForgeMenuType.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}