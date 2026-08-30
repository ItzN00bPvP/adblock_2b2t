package info.n00bs.adblock_2b2t.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import info.n00bs.adblock_2b2t.client.config.FilterConfig;
import info.n00bs.adblock_2b2t.client.filter.MessageFilter;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Handles command registration and execution for the AdBlock mod.
 */
public class FilterCommands {

    /**
     * Registers all commands for the AdBlock mod.
     */
    public static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            registerAdBlockCommand(dispatcher);
        });
    }

    /**
     * Registers the main adblock command and its subcommands.
     * 
     * @param dispatcher The command dispatcher
     */
    private static void registerAdBlockCommand(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(
            ClientCommands.literal("adblock")
                .then(ClientCommands.literal("enable")
                    .executes(context -> executeEnable(context, true))
                )
                .then(ClientCommands.literal("disable")
                    .executes(context -> executeEnable(context, false))
                )
                .then(ClientCommands.literal("status")
                    .executes(FilterCommands::executeStatus)
                )
                .then(ClientCommands.literal("refresh")
                    .executes(FilterCommands::executeRefresh)
                )
                .then(ClientCommands.literal("remote")
                    .then(ClientCommands.literal("enable")
                        .executes(context -> executeRemoteEnable(context, true))
                    )
                    .then(ClientCommands.literal("disable")
                        .executes(context -> executeRemoteEnable(context, false))
                    )
                    .then(ClientCommands.literal("url")
                        .then(ClientCommands.argument("url", StringArgumentType.greedyString())
                            .executes(FilterCommands::executeSetRemoteUrl)
                        )
                    )
                )
                .then(ClientCommands.literal("custom")
                    .then(ClientCommands.literal("enable")
                        .executes(context -> executeCustomEnable(context, true))
                    )
                    .then(ClientCommands.literal("disable")
                        .executes(context -> executeCustomEnable(context, false))
                    )
                )
                .then(ClientCommands.literal("debug")
                    .then(ClientCommands.literal("enable")
                        .executes(context -> executeDebugEnable(context, true))
                    )
                    .then(ClientCommands.literal("disable")
                        .executes(context -> executeDebugEnable(context, false))
                    )
                )
                .then(ClientCommands.literal("autorefresh")
                    .then(ClientCommands.literal("enable")
                        .executes(context -> executeAutoRefreshEnable(context, true))
                    )
                    .then(ClientCommands.literal("disable")
                        .executes(context -> executeAutoRefreshEnable(context, false))
                    )
                    .then(ClientCommands.literal("delay")
                        .then(ClientCommands.argument("minutes", IntegerArgumentType.integer(1))
                            .executes(FilterCommands::executeSetAutoRefreshDelay)
                        )
                    )
                )
                .then(ClientCommands.literal("help")
                    .executes(FilterCommands::executeHelp)
                )
        );
    }

    /**
     * Executes the enable/disable command.
     * 
     * @param context The command context
     * @param enable Whether to enable or disable the filter
     * @return 1 for success
     */
    private static int executeEnable(CommandContext<FabricClientCommandSource> context, boolean enable) {
        FilterConfig.getInstance().setEnabled(enable);

        if (enable) {
            context.getSource().sendFeedback(Component.literal("AdBlock has been enabled").withStyle(ChatFormatting.GREEN));
        } else {
            context.getSource().sendFeedback(Component.literal("AdBlock has been disabled").withStyle(ChatFormatting.RED));
        }

        return 1;
    }

    /**
     * Executes the status command.
     * 
     * @param context The command context
     * @return 1 for success
     */
    private static int executeStatus(CommandContext<FabricClientCommandSource> context) {
        FilterConfig config = FilterConfig.getInstance();

        context.getSource().sendFeedback(Component.literal("=== AdBlock Status ===").withStyle(ChatFormatting.GOLD));
        context.getSource().sendFeedback(Component.literal("Enabled: " + config.isEnabled())
                .withStyle(config.isEnabled() ? ChatFormatting.GREEN : ChatFormatting.RED));

        context.getSource().sendFeedback(Component.literal("Remote filters: " + config.isUseRemoteFilters())
                .withStyle(config.isUseRemoteFilters() ? ChatFormatting.GREEN : ChatFormatting.RED));
        context.getSource().sendFeedback(Component.literal("Remote URL: " + config.getRemoteUrl())
                .withStyle(ChatFormatting.AQUA));
        context.getSource().sendFeedback(Component.literal("Auto-refresh: " + config.isAutoRefreshEnabled())
                .withStyle(config.isAutoRefreshEnabled() ? ChatFormatting.GREEN : ChatFormatting.RED));
        context.getSource().sendFeedback(Component.literal("Auto-refresh delay: " + config.getAutoRefreshDelay() + " minutes")
                .withStyle(ChatFormatting.AQUA));

        context.getSource().sendFeedback(Component.literal("Custom filters: " + config.isUseCustomFilters())
                .withStyle(config.isUseCustomFilters() ? ChatFormatting.GREEN : ChatFormatting.RED));
        context.getSource().sendFeedback(Component.literal("Debug mode: " + config.isDebugMode())
                .withStyle(config.isDebugMode() ? ChatFormatting.GREEN : ChatFormatting.RED));
        return 1;
    }

    /**
     * Executes the refresh command.
     * 
     * @param context The command context
     * @return 1 for success
     */
    private static int executeRefresh(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Component.literal("Refreshing filters...").withStyle(ChatFormatting.YELLOW));

        CompletableFuture<Void> future = MessageFilter.getInstance().refreshFilters();
        future.thenRun(() -> {
            context.getSource().sendFeedback(Component.literal("Filters refreshed successfully").withStyle(ChatFormatting.GREEN));
        });

        return 1;
    }

    /**
     * Executes the remote enable/disable command.
     * 
     * @param context The command context
     * @param enable Whether to enable or disable remote filters
     * @return 1 for success
     */
    private static int executeRemoteEnable(CommandContext<FabricClientCommandSource> context, boolean enable) {
        FilterConfig.getInstance().setUseRemoteFilters(enable);

        if (enable) {
            context.getSource().sendFeedback(Component.literal("Remote filters have been enabled").withStyle(ChatFormatting.GREEN));
            executeRefresh(context);
        } else {
            context.getSource().sendFeedback(Component.literal("Remote filters have been disabled").withStyle(ChatFormatting.RED));
        }

        return 1;
    }

    /**
     * Executes the set remote URL command.
     * 
     * @param context The command context
     * @return 1 for success
     */
    private static int executeSetRemoteUrl(CommandContext<FabricClientCommandSource> context) {
        String url = StringArgumentType.getString(context, "url");
        FilterConfig.getInstance().setRemoteUrl(url);

        context.getSource().sendFeedback(Component.literal("Remote URL set to: " + url).withStyle(ChatFormatting.GREEN));

        if (FilterConfig.getInstance().isUseRemoteFilters()) {
            executeRefresh(context);
        } else {
            context.getSource().sendFeedback(Component.literal("Note: Remote filters are currently disabled. Use /adblock remote enable to enable them.")
                    .withStyle(ChatFormatting.YELLOW));
        }

        return 1;
    }

    /**
     * Executes the custom enable/disable command.
     * 
     * @param context The command context
     * @param enable Whether to enable or disable custom filters
     * @return 1 for success
     */
    private static int executeCustomEnable(CommandContext<FabricClientCommandSource> context, boolean enable) {
        FilterConfig.getInstance().setUseCustomFilters(enable);

        if (enable) {
            context.getSource().sendFeedback(Component.literal("Custom filters have been enabled").withStyle(ChatFormatting.GREEN));
            executeRefresh(context);
        } else {
            context.getSource().sendFeedback(Component.literal("Custom filters have been disabled").withStyle(ChatFormatting.RED));
        }

        return 1;
    }

    /**
     * Executes the debug enable/disable command.
     * 
     * @param context The command context
     * @param enable Whether to enable or disable debug mode
     * @return 1 for success
     */
    private static int executeDebugEnable(CommandContext<FabricClientCommandSource> context, boolean enable) {
        FilterConfig.getInstance().setDebugMode(enable);

        if (enable) {
            context.getSource().sendFeedback(Component.literal("Debug mode has been enabled. Blocked messages will be shown with hover info.").withStyle(ChatFormatting.GREEN));
        } else {
            context.getSource().sendFeedback(Component.literal("Debug mode has been disabled. Blocked messages will be silently removed.").withStyle(ChatFormatting.RED));
        }

        return 1;
    }

    /**
     * Executes the autorefresh enable/disable command.
     * 
     * @param context The command context
     * @param enable Whether to enable or disable autorefresh
     * @return 1 for success
     */
    private static int executeAutoRefreshEnable(CommandContext<FabricClientCommandSource> context, boolean enable) {
        FilterConfig config = FilterConfig.getInstance();
        config.setAutoRefreshEnabled(enable);

        // Update the autorefresh scheduler
        MessageFilter.getInstance().startAutoRefreshIfEnabled();

        if (enable) {
            context.getSource().sendFeedback(Component.literal("Auto-refresh has been enabled. Remote filters will refresh every " 
                    + config.getAutoRefreshDelay() + " minutes.").withStyle(ChatFormatting.GREEN));
        } else {
            context.getSource().sendFeedback(Component.literal("Auto-refresh has been disabled.").withStyle(ChatFormatting.RED));
        }

        return 1;
    }

    /**
     * Executes the set autorefresh delay command.
     * 
     * @param context The command context
     * @return 1 for success
     */
    private static int executeSetAutoRefreshDelay(CommandContext<FabricClientCommandSource> context) {
        int minutes = IntegerArgumentType.getInteger(context, "minutes");
        FilterConfig config = FilterConfig.getInstance();
        config.setAutoRefreshDelay(minutes);

        // Update the autorefresh scheduler if enabled
        MessageFilter.getInstance().startAutoRefreshIfEnabled();

        context.getSource().sendFeedback(Component.literal("Auto-refresh delay set to " + minutes + " minutes.").withStyle(ChatFormatting.GREEN));

        if (!config.isAutoRefreshEnabled()) {
            context.getSource().sendFeedback(Component.literal("Note: Auto-refresh is currently disabled. Use /adblock autorefresh enable to enable it.")
                    .withStyle(ChatFormatting.YELLOW));
        }

        return 1;
    }

    /**
     * Executes the help command.
     * 
     * @param context The command context
     * @return 1 for success
     */
    private static int executeHelp(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Component.literal("=== AdBlock Commands ===").withStyle(ChatFormatting.GOLD));
        context.getSource().sendFeedback(Component.literal("/adblock enable").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Enable the AdBlock filter").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock disable").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Disable the AdBlock filter").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock status").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Show current filter status").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock refresh").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Refresh filter lists").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock remote enable|disable").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Enable/disable remote filters").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock remote url <url>").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Set remote filter URL").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock custom enable|disable").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Enable/disable custom filters").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock debug enable|disable").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Enable/disable debug mode (shows blocked messages with hover info)").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock autorefresh enable|disable").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Enable/disable automatic refreshing of remote filters").withStyle(ChatFormatting.WHITE)));
        context.getSource().sendFeedback(Component.literal("/adblock autorefresh delay <minutes>").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" - Set the delay between automatic refreshes (in minutes)").withStyle(ChatFormatting.WHITE)));

        return 1;
    }
}
