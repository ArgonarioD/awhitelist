package tech.argonariod.mc.mod.awhitelist;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.lang3.StringUtils;
import tech.argonariod.mc.mod.awhitelist.model.AWhitelistBO;
import tech.argonariod.mc.mod.awhitelist.model.AWhitelistInfoBO;
import tech.argonariod.mc.mod.awhitelist.model.VanillaWhitelistElementBO;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Slf4j
public class AWhitelistManager {
    private static final Path VANILLA_WHITELIST_FILE = Path.of("whitelist.json");
    private static final Path MOD_WHITELIST_FILE = Path.of("config/awhitelist.json");

    private AWhitelistBO whitelist;
    private final Gson gson = new Gson();
    private final ExecutorService saveExecutor = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(10));

    public AWhitelistManager() throws IOException {
        if (Files.notExists(MOD_WHITELIST_FILE)) {
            AWhitelistBO newWhitelist = null;
            if (Files.exists(VANILLA_WHITELIST_FILE)) {
                try {
                    newWhitelist = parseFromVanillaWhitelist(VANILLA_WHITELIST_FILE);
                } catch (Exception e) {
                    log.warn("Failed to parse vanilla whitelist file, create a new whitelist instead of parse from vanilla's", e);
                }
            }
            if (newWhitelist == null) {
                newWhitelist = new AWhitelistBO();
            }
            whitelist = newWhitelist;
            saveToFileAsync();
        } else {
            try {
                String json = Files.readString(MOD_WHITELIST_FILE);
                whitelist = gson.fromJson(json, AWhitelistBO.class);
            } catch (Exception e) {
                log.error("Failed to read awhitelist from file {}", MOD_WHITELIST_FILE.toAbsolutePath(), e);
                throw e;
            }
        }
    }

    public boolean isPlayerWhitelisted(Player player) {
        if (player == null) {
            return false;
        }
        String playerName = player.getGameProfile().getName();
        Map<String, AWhitelistInfoBO> whitelistInfo = whitelist.getWhitelistInfo();
        // lowercase player name for case-insensitive check
        AWhitelistInfoBO aWhitelistInfoBO = whitelistInfo.get(playerName.toLowerCase());
        if (aWhitelistInfoBO == null) {
            return false;
        }
        String playerUuid = player.getGameProfile().getId().toString();
        String whitelistUuid = aWhitelistInfoBO.getUuid();
        if (StringUtils.isNotBlank(whitelistUuid)) {
            return whitelistUuid.equalsIgnoreCase(playerUuid);
        } else {
            // update uuid in whitelist
            aWhitelistInfoBO.setUuid(playerUuid);
            saveToFileAsync();
            return true;
        }
    }

    public void reloadFromFile() throws IOException {
        try {
            String json = Files.readString(MOD_WHITELIST_FILE);
            whitelist = gson.fromJson(json, AWhitelistBO.class);
        } catch (Exception e) {
            log.error("Failed to read awhitelist from file {}", MOD_WHITELIST_FILE.toAbsolutePath(), e);
            throw e;
        }
    }

    /**
     * Add a player to whitelist by player name.
     * @return true if the player is added to whitelist, false if the player is already in whitelist.
     */
    public boolean addPlayerToWhitelist(String playerName) {
        if (StringUtils.isBlank(playerName)) {
            throw new IllegalArgumentException("playerName cannot be null or empty");
        }
        Map<String, AWhitelistInfoBO> whitelistInfo = whitelist.getWhitelistInfo();
        if (whitelistInfo.containsKey(playerName)) {
            return false;
        } else {
            // save lowercase player name key for case-insensitive check
            whitelistInfo.put(playerName.toLowerCase(), new AWhitelistInfoBO(playerName, null));
            saveToFileAsync();
            return true;
        }
    }

    public Collection<AWhitelistInfoBO> getAllWhitelistInfo() {
        return whitelist.getWhitelistInfo().values();
    }

    @SuppressWarnings("UnusedReturnValue")
    private CompletableFuture<Void> saveToFileAsync() {
        return CompletableFuture.runAsync(() -> {
            try {
                BufferedWriter writer = Files.newBufferedWriter(MOD_WHITELIST_FILE, StandardCharsets.UTF_8, StandardOpenOption.WRITE, StandardOpenOption.CREATE);
                gson.toJson(whitelist, writer);
                writer.flush();
            } catch (Exception e) {
                log.error("Failed to save awhitelist to file {}", MOD_WHITELIST_FILE.toAbsolutePath(), e);
            }
        }, saveExecutor);
    }

    @SuppressWarnings("SameParameterValue")
    private AWhitelistBO parseFromVanillaWhitelist(Path vanillaPath) throws IOException {
        List<VanillaWhitelistElementBO> vanillaWhitelist = gson.fromJson(Files.newBufferedReader(vanillaPath), new TypeToken<>() {
        });
        if (vanillaWhitelist == null || vanillaWhitelist.isEmpty()) {
            return new AWhitelistBO();
        }
        AWhitelistBO result = new AWhitelistBO();
        Map<String, AWhitelistInfoBO> whitelistInfo = result.getWhitelistInfo();
        for (VanillaWhitelistElementBO vanillaWhitelistElement : vanillaWhitelist) {
            String playerName = vanillaWhitelistElement.getName();
            if (playerName == null) {
                if (StringUtils.isNotEmpty(vanillaWhitelistElement.getUuid())) {
                    log.warn("Found a vanilla whitelist element with empty name but non-empty uuid {}, skipped", vanillaWhitelistElement.getUuid());
                } else {
                    log.warn("Found a vanilla whitelist element with empty name and empty uuid, skipped");
                }
                continue;
            }
            // save lowercase player name key for case-insensitive check
            whitelistInfo.put(playerName.toLowerCase(), new AWhitelistInfoBO(playerName, vanillaWhitelistElement.getUuid()));
        }
        return result;
    }
}
