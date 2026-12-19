package com.example.fastplace.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Tells Mod Menu which screen to open when you click this mod's "Configure" button. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FastPlaceConfigScreen::new;
    }
}
