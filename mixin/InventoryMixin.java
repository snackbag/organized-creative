package net.snackbag.orgacreative.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.snackbag.orgacreative.tab.DistributedTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public class InventoryMixin {
    @WrapOperation(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/common/CreativeModeTabRegistry;getSortedCreativeModeTabs()Ljava/util/List;"
            )
    )
    private List<CreativeModeTab> organized_creative$showOnlyFullTabs(Operation<List<CreativeModeTab>> original) {
        List<CreativeModeTab> tabs = new ArrayList<>();
        List<CreativeModeTab> originalTabs = original.call();

        for (CreativeModeTab tab : originalTabs) {
            DistributedTab distTab = (DistributedTab) tab;
            if (!distTab.organized_creative$isSubtab()) {
                tabs.add(tab);
            }
        }

        return tabs;
    }
}
