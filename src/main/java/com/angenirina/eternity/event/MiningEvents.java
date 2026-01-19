package com.angenirina.eternity.event;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.item.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MiningEvents {

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        BlockState state = event.getState();
        Player player = event.getEntity();

        // 1. 锁定基岩
        if (state.is(Blocks.BEDROCK)) {
            // 检查主手是否持有永恒合金镐
            // 检查主手是否持有永恒合金镐
            if (player.getMainHandItem().is(ModItems.ETERNAL_PICKAXE.get())) {
                // 测试成功后，记得把这行删掉或改成 1.0F
                event.setNewSpeed(100.0F);
            } else {
                event.setCanceled(true);
            }
        }
    }
}