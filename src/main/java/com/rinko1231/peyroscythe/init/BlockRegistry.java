package com.rinko1231.peyroscythe.init;

import com.rinko1231.peyroscythe.PeyroScythe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rinko1231.peyroscythe.PeyroScythe.MODID;

// ModBlocks.java
public class BlockRegistry {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, MODID);

    // 仅用于把自定义业火动画贴图 stitch 进方块图集，不提供物品
    public static final DeferredHolder<Block, Block> SINFIRE_FIRE = BLOCKS.register("sinfire_fire",
            () -> new Block(BlockBehaviour.Properties.of()
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .noLootTable()));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
