package net.snackbag.orgacreative.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.snackbag.orgacreative.tab.DistributedTab;
import net.snackbag.orgacreative.tab.SubtabManager;
import org.spongepowered.asm.mixin.Mixin;

import java.util.*;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin implements DistributedTab {
    @Override
    public boolean organized_creative$isSubtab() {
        return SubtabManager.INSTANCE.get().isSubtab(CreativeModeTabRegistry.getName((CreativeModeTab) (Object) this));
    }

    @Override
    public LinkedHashSet<ResourceLocation> organized_creative$getSubtabs() {
        return SubtabManager.INSTANCE.get().getSubtabs().getOrDefault(
                CreativeModeTabRegistry.getName((CreativeModeTab) (Object) this).toString(),
                new LinkedHashSet<>()
        );
    }
}
