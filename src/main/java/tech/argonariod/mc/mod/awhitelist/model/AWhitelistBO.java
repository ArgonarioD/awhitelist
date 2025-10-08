package tech.argonariod.mc.mod.awhitelist.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class AWhitelistBO {

    /**
     * key: playerName
     */
    public Map<String, AWhitelistInfoBO> whitelistInfo = new HashMap<>();
}
