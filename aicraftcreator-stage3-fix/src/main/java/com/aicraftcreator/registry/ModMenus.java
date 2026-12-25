package com.aicraftcreator.registry;

import com.aicraftcreator.AICraftCreator;
import com.aicraftcreator.menu.AICraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, AICraftCreator.MOD_ID);

    public static final RegistryObject<MenuType<AICraftingMenu>> AI_CRAFTING = MENUS.register("ai_crafting",
            () -> IForgeMenuType.create((id, inventory, data) -> new AICraftingMenu(id)));

    private ModMenus() {}
}
