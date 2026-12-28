package net.snackbag.orgacreative.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.snackbag.orgacreative.tab.DistributedTab;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public class InventoryMixin {
    @Shadow
    private static CreativeModeTab selectedTab;

    @Unique
    private static CreativeModeTab organized_creative$selectedFullTab = selectedTab;

    // only show non-subtabs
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

    @WrapOperation(
            method = "*",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;selectedTab:Lnet/minecraft/world/item/CreativeModeTab;",
                    opcode = Opcodes.PUTSTATIC
            )
    )
    private void organized_creative$keepUpWithTab(CreativeModeTab value, Operation<Void> original) {
        DistributedTab distNew = (DistributedTab) value;
        if (!distNew.organized_creative$isSubtab()) {
            organized_creative$selectedFullTab = value;
        }

        original.call(value);
    }

    // render subtab access
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/gui/CreativeTabsScreenPage;getVisibleTabs()Ljava/util/List;"))
    private void organized_creative$renderSubtabs(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        DistributedTab distTab = (DistributedTab) organized_creative$selectedFullTab;
    }
}
