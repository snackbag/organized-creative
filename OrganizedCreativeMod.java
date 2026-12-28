package net.snackbag.orgacreative;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = OrganizedCreativeMod.MOD_ID)
public class OrganizedCreativeMod {
    public static final String MOD_ID = "organized_creative";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OrganizedCreativeMod(IEventBus modEventBus) {
    }
}
