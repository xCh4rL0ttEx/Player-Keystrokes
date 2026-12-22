package info.xcharlottex.playerkeystrokes.mod;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Only used when Mod Menu is installed. */
public final class ModMenuScreen implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return KeystrokesScreen::new;
    }
}
