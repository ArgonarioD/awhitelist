package tech.argonariod.mc.mod.awhitelist;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkConstants;

@Slf4j
@Mod(AWhitelist.MODID)
public class AWhitelist {

    public static final String MODID = "awhitelist";
    private AWhitelistManager whitelistManager;

    public AWhitelist(FMLJavaModLoadingContext modLoadingContext) {
        modLoadingContext.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modLoadingContext.registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(
                        () -> NetworkConstants.IGNORESERVERONLY,
                        (remoteVersion, isFromServer) -> isFromServer
                ));
        MinecraftForge.EVENT_BUS.register(this);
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
        if (!Config.isEnableCheck()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            boolean playerWhitelisted = whitelistManager.isPlayerWhitelisted(player);
            if (!playerWhitelisted) {
                player.connection.disconnect(Component.literal(Config.getWhitelistKickMessage()));
                log.warn("Player {} (uuid={}) is not whitelisted, kicked.", player.getGameProfile().getName(), player.getUUID());
            }
        }
    }
}
