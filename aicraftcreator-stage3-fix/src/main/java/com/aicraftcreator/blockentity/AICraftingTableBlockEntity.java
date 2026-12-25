package com.aicraftcreator.blockentity;

import com.aicraftcreator.menu.AICraftingMenu;
import com.aicraftcreator.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AICraftingTableBlockEntity extends BlockEntity implements MenuProvider {
    public AICraftingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AI_CRAFTING_TABLE.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.aicraftcreator.ai_crafting_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new AICraftingMenu(id, ContainerLevelAccess.create(level, worldPosition));
    }
}
