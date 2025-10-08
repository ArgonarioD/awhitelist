package tech.argonariod.mc.mod.awhitelist;

import lombok.Getter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = AWhitelist.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.BooleanValue ENABLE_CHECK = BUILDER.comment("Enable AWhitelist check").define("enableCheck", true);
    private static final ForgeConfigSpec.ConfigValue<String> WHITELIST_KICK_MESSAGE = BUILDER.comment("Kick message for not whitelisted player").define("whitelistKickMessage", "You are not whitelisted on this server.");

    static final ForgeConfigSpec SPEC = BUILDER.build();

    @Getter
    private static boolean enableCheck;
    @Getter
    private static String whitelistKickMessage;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        enableCheck = ENABLE_CHECK.get();
        whitelistKickMessage = WHITELIST_KICK_MESSAGE.get();
    }
}
