package tech.argonariod.mc.mod.awhitelist;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class Locales {

    public static Component getLocaleLiteral(String langKey, Object... args) {
        return Component.literal(getLocaleString(langKey, args));
    }

    public static String getLocaleString(String langKey, Object... args) {
        MutableComponent translatable = Component.translatable(langKey, args);
        return translatable.getString();
    }
}
