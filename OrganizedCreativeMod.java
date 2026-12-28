package net.snackbag.orgacreative;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;

@Mod(value = OrganizedCreativeMod.MOD_ID)
@EventBusSubscriber
public class OrganizedCreativeMod {
    public static final String MOD_ID = "organized_creative";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

//    public static SutabConfig subtabs;

    public OrganizedCreativeMod(IEventBus modEventBus) {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(
                (pb, rm, pp, rp, bgx, gx)
                        -> CompletableFuture.runAsync(() -> {
                            LOGGER.info("YAY resource reload");
//                            subtabs = new SubtabConfig();
                        }, bgx
                ).thenCompose(pb::wait)
        );
    }
}
