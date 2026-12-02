package com.tasfiq.hotbarheads;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

/** Adds the Hotbar Heads settings button to Mod Menu. */
public final class HotbarHeadsModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return HotbarHeadsConfigScreen::new;
    }
}
