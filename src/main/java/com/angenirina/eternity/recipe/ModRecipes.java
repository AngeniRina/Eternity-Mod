package com.angenirina.eternity.recipe;

import com.angenirina.eternity.Eternity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Eternity.MOD_ID);

    public static final RegistryObject<RecipeSerializer<EternityFoundryRecipe>> ETERNITY_FOUNDRY_SERIALIZER =
            SERIALIZERS.register("eternity_foundry", () -> EternityFoundryRecipe.Serializer.INSTANCE);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}