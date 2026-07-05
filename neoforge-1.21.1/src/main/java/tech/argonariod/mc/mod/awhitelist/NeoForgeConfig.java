package tech.argonariod.mc.mod.awhitelist;

import lombok.Getter;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class NeoForgeConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue ENABLE_CHECK = BUILDER.comment("Enable AWhitelist check").define("enableCheck", true);
    private static final ModConfigSpec.ConfigValue<String> WHITELIST_KICK_MESSAGE = BUILDER.comment("Kick message for not whitelisted player").define("whitelistKickMessage", "You are not whitelisted on this server.");

    static final ModConfigSpec SPEC = BUILDER.build();

    @Getter
    private static boolean enableCheck;
    @Getter
    private static String whitelistKickMessage;

    static void onLoad(final ModConfigEvent event) {
        enableCheck = ENABLE_CHECK.get();
        whitelistKickMessage = WHITELIST_KICK_MESSAGE.get();
    }
}
