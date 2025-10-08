package tech.argonariod.mc.mod.awhitelist;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

@Slf4j
@AllArgsConstructor
public class AWhitelistCommand {

    private static final int SUCCESS = 1;
    private static final int FAILED = 0;
    private static final int EXCEPTION = -1;
    private final AWhitelistManager whitelistManager;

    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("awhitelist")
                .requires(source -> source.hasPermission(4))
                .then(Commands.literal("add")
                        .then(Commands.argument("playerName", StringArgumentType.string())
                                .executes(this::addPlayerNameWhitelist))
                )
                .then(Commands.literal("reload")
                        .executes(this::reloadWhitelist)
                )
        );
    }

    private int addPlayerNameWhitelist(CommandContext<CommandSourceStack> ctx) {
        String playerName = StringArgumentType.getString(ctx, "playerName");
        try {
            boolean success = whitelistManager.addPlayerToWhitelist(playerName);
            if (success) {
                ctx.getSource().sendSuccess(() -> Locales.getLocaleLiteral("commands.awhitelist.add.success", playerName), true);
                return SUCCESS;
            } else {
                ctx.getSource().sendFailure(Locales.getLocaleLiteral("commands.awhitelist.add.duplicated", playerName));
                return FAILED;
            }
        } catch (Exception e) {
            log.error("Exception occurred when adding player to whitelist", e);
            ctx.getSource().sendFailure(Locales.getLocaleLiteral("commands.awhitelist.add.exception", playerName, e.getMessage()));
            return EXCEPTION;
        }
    }

    private int reloadWhitelist(CommandContext<CommandSourceStack> ctx) {
        try {
            whitelistManager.reloadFromFile();
            ctx.getSource().sendSuccess(() -> Locales.getLocaleLiteral("commands.awhitelist.reload.success"), true);
            return SUCCESS;
        } catch (Exception e) {
            log.error("Exception occurred when reloading whitelist", e);
            ctx.getSource().sendFailure(Locales.getLocaleLiteral("commands.awhitelist.reload.exception", e.getMessage()));
            return EXCEPTION;
        }
    }
}
