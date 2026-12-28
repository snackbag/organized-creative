package net.snackbag.orgacreative.tab;

import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;

public interface DistributedTab {
    boolean organized_creative$isSubtab();
    LinkedHashSet<ResourceLocation> organized_creative$getSubtabs();
}
