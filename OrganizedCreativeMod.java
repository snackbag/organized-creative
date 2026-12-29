package net.snackbag.orgacreative;

import me.jxsnack.flattools.error.Errors;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.snackbag.orgacreative.tab.SubtabManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;

@Mod(value = OrganizedCreativeMod.MOD_ID)
@EventBusSubscriber
public class OrganizedCreativeMod {
    public static final String MOD_ID = "organized_creative";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OrganizedCreativeMod(IEventBus modEventBus) {
        SubtabManager.INSTANCE.set(new SubtabManager(MOD_ID));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(
                (pb, rm, pp, rp, bgx, gx)
                        -> CompletableFuture.runAsync(() -> {
                            var err = Errors.handle(() -> SubtabManager.INSTANCE.get().reload());
                            if (!err.isOk()) {
                                LOGGER.error("failed to reload config: %s".formatted(err.msg()));
                            }
                }, bgx).thenCompose(pb::wait)
        );
    }
}
