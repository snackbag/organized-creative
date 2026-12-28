package net.snackbag.orgacreative.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.snackbag.orgacreative.tab.DistributedTab;
import org.spongepowered.asm.mixin.Mixin;

import java.util.*;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin implements DistributedTab {
    @Override
    public boolean organized_creative$isSubtab() {
        return CreativeModeTabRegistry.getName((CreativeModeTab) (Object) this).getPath().equals("colored_blocks");
    }

    @Override
    public LinkedHashSet<ResourceLocation> organized_creative$getSubtabs() {
        return new LinkedHashSet<>(Set.of(CreativeModeTabs.COLORED_BLOCKS.location()));
    }
}
