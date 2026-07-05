package tech.argonariod.mc.mod.awhitelist;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@Slf4j
@Mod(AWhitelistNeoForge.MODID)
public class AWhitelistNeoForge {

    public static final String MODID = "awhitelist";
    private AWhitelistManager whitelistManager;

    public AWhitelistNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, NeoForgeConfig.SPEC);
        modEventBus.addListener(NeoForgeConfig::onLoad);
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
        log.info("AWhitelist mod is loading by server.");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) throws Exception {
        whitelistManager = new AWhitelistManager();
        log.info("AWhitelist mod data has been prepared.");
        AWhitelistCommand aWhitelistCommand = new AWhitelistCommand(whitelistManager);
        aWhitelistCommand.register(event.getDispatcher());
        log.info("AWhitelist mod commands registered.");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!NeoForgeConfig.isEnableCheck()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            boolean playerWhitelisted = whitelistManager.isPlayerWhitelisted(player);
            if (!playerWhitelisted) {
                player.connection.disconnect(Component.literal(NeoForgeConfig.getWhitelistKickMessage()));
                log.warn("Player {} (uuid={}) is not whitelisted, kicked.", player.getGameProfile().getName(), player.getUUID());
            }
        }
    }
}
