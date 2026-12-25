package com.aicraftcreator;

import com.aicraftcreator.network.ModNetwork;
import com.aicraftcreator.registry.ModBlockEntities;
import com.aicraftcreator.registry.ModBlocks;
import com.aicraftcreator.registry.ModMenus;
import com.aicraftcreator.registry.ModSounds;
import com.aicraftcreator.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AICraftCreator.MOD_ID)
public final class AICraftCreator {
    public static final String MOD_ID = "aicraftcreator";
    public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    public AICraftCreator(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModNetwork.register();
        modBus.addListener(this::addToCreativeTabs);
    }

    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.AI_CRAFTING_TABLE);
        }
    }
}
