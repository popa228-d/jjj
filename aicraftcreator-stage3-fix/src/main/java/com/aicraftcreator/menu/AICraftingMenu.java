package com.aicraftcreator.menu;

import com.aicraftcreator.registry.ModBlocks;
import com.aicraftcreator.registry.ModMenus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/** No slots yet: materials are taken from the player inventory in stage 5. */
public class AICraftingMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;

    public AICraftingMenu(int id) {
        this(id, ContainerLevelAccess.NULL);
    }

    public AICraftingMenu(int id, ContainerLevelAccess access) {
        super(ModMenus.AI_CRAFTING.get(), id);
        this.access = access;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.AI_CRAFTING_TABLE.get());
    }
}
