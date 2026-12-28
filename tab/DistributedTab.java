package net.snackbag.orgacreative.tab;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public interface DistributedTab {
    boolean organized_creative$isSubtab();
    Set<ResourceLocation> organized_creative$getSubtabs();
}
