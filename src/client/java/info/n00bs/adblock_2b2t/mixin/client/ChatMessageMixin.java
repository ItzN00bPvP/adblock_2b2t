package info.n00bs.adblock_2b2t.mixin.client;

import info.n00bs.adblock_2b2t.client.config.FilterConfig;
import info.n00bs.adblock_2b2t.client.filter.MessageFilter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to intercept and filter chat messages.
 */
@Mixin(ChatComponent.class)
public class ChatMessageMixin {

    /**
     * Injects into the addPlayerMessage method to filter chat messages.
     *
     * @param message The chat message component
     * @param signature The message signature data
     * @param tag The gui message tag
     * @param ci The callback info
     */
    @Inject(method = "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onAddPlayerMessage(Component message, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        // Convert the Component to a string
        String messageString = message.getString();

        // Check if the message should be filtered
        if (MessageFilter.getInstance().shouldFilterMessage(messageString)) {
            // Get the filter configuration
            FilterConfig config = FilterConfig.getInstance();

            // If debug mode is enabled, show a notification with the blocked message on hover
            if (config.isDebugMode()) {
                // Get the filter type that matched this message
                String filterType = MessageFilter.getInstance().getMatchingFilterType(messageString);
                String filterName = filterType != null ?
                    (filterType.equals("CUSTOM") ? "Custom Filter" : "Remote Filter") :
                    "Unknown Filter";

                // Create a hover event with the original message
                HoverEvent hoverEvent = new HoverEvent.ShowText(
                    Component.literal("Filter: " + filterName + "\n").withStyle(ChatFormatting.GOLD)
                        .append(Component.literal("expression: " + MessageFilter.getInstance().getMatchingPattern(messageString) + "\n").withStyle(ChatFormatting.GOLD))
                        .append(Component.literal("Blocked message: ").withStyle(ChatFormatting.RED))
                        .append(Component.literal(messageString).withStyle(ChatFormatting.WHITE))
                );

                // Create the debug message with hover effect
                Component debugMessage = Component.literal("[AdBlock] ").withStyle(ChatFormatting.DARK_RED)
                    .append(Component.literal("Message blocked").withStyle(ChatFormatting.RED))
                    .withStyle(Style.EMPTY.withHoverEvent(hoverEvent));

                // Replace the original message with our debug message
                ((ChatComponent)(Object)this).addClientSystemMessage(debugMessage);
            }
            System.out.println("[AdBlock] Message blocked: \n" +
                    messageString + "\n" +
                    "Filter: " + MessageFilter.getInstance().getMatchingFilterType(messageString) + "\n" +
                    "Pattern: " + MessageFilter.getInstance().getMatchingPattern(messageString) );

            // Cancel the event to prevent the original message from being displayed
            ci.cancel();
        }
    }
}