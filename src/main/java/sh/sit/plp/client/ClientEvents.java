package sh.sit.plp.client;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import sh.sit.plp.PlayerLocatorPlus;

public final class ClientEvents {
    private static final ResourceLocation PLAYER_LOCATOR_LAYER = ResourceLocation.fromNamespaceAndPath(
            PlayerLocatorPlus.RESOURCE_NAMESPACE,
            "player_locator_bar"
    );

    private static boolean initialized;

    private ClientEvents() {
    }

    public static void init(IEventBus modEventBus) {
        if (initialized) return;
        initialized = true;
        modEventBus.addListener(ClientEvents::registerGuiLayers);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_BAR, PLAYER_LOCATOR_LAYER, ClientState::render);

        wrapWithHudOffset(event, VanillaGuiLayers.PLAYER_HEALTH);
        wrapWithHudOffset(event, VanillaGuiLayers.ARMOR_LEVEL);
        wrapWithHudOffset(event, VanillaGuiLayers.FOOD_LEVEL);
        wrapWithHudOffset(event, VanillaGuiLayers.VEHICLE_HEALTH);
        wrapWithHudOffset(event, VanillaGuiLayers.AIR_LEVEL);
        wrapWithHudOffset(event, VanillaGuiLayers.EXPERIENCE_LEVEL);
        wrapWithHudOffset(event, VanillaGuiLayers.CHAT);
    }

    private static void wrapWithHudOffset(RegisterGuiLayersEvent event, ResourceLocation layerId) {
        event.wrapLayer(layerId, original -> (graphics, deltaTracker) -> {
            float offset = ClientState.currentHudOffset();
            if (offset <= 0.0F) {
                original.render(graphics, deltaTracker);
                return;
            }

            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, -offset, 0.0F);
            original.render(graphics, deltaTracker);
            graphics.pose().popPose();
        });
    }
}
