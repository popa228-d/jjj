package com.aicraftcreator.registry;

import com.aicraftcreator.AICraftCreator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AICraftCreator.MOD_ID);

    public static final RegistryObject<SoundEvent> TABLE_OPEN = SOUNDS.register("table_open",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(AICraftCreator.MOD_ID, "table_open")));

    private ModSounds() {}
}
