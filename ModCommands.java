package net.snackbag.orgacreative;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;

import java.util.stream.Collectors;

@EventBusSubscriber
public class ModCommands {
    @SubscribeEvent
    public static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("orgacreative").then(Commands.literal("dumpTabs").executes((ctx) -> {
                    ctx.getSource().sendSystemMessage(Component.literal(
                            String.join(", ",
                                    CreativeModeTabRegistry.getSortedCreativeModeTabs().stream()
                                            .map(tab -> CreativeModeTabRegistry.getName(tab).toString())
                                            .collect(Collectors.toUnmodifiableList())
                            )
                    ));
                    return 1;
                }))
        );
    }
}
