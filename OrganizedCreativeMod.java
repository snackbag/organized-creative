package net.snackbag.orgacreative;

import me.jxsnack.flattools.neoforge.NeoforgeRegistrar;
import me.jxsnack.flattools.registry.Registrar;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.snackbag.orgacreative.util.SharedConstants.MOD_ID;

@Mod(value = MOD_ID)
public class OrganizedCreativeMod {
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OrganizedCreativeMod(IEventBus modEventBus) {
        Registrar r = new NeoforgeRegistrar(MOD_ID, modEventBus);
    }
}
