package net.snackbag.orgacreative.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.snackbag.orgacreative.OrganizedCreativeMod;
import net.snackbag.orgacreative.tab.DistributedTab;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class InventoryMixin {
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
    @Unique
    private static final ResourceLocation organized_creative$SELECTED_SIDE_TAB =
            OrganizedCreativeMod.id("creative/subtab_selected");
    @Unique
    private static final ResourceLocation organized_creative$UNSELECTED_SIDE_TAB =
            OrganizedCreativeMod.id("creative/subtab");

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/gui/CreativeTabsScreenPage;getVisibleTabs()Ljava/util/List;",
                    shift = At.Shift.BEFORE
            )
    )
    private void organized_creative$renderSubtabs(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        DistributedTab distTab = (DistributedTab) organized_creative$selectedFullTab;
        LinkedHashSet<ResourceLocation> subtabs = distTab.organized_creative$getSubtabs();

        if (subtabs.isEmpty()) return;

        subtabs.addFirst(CreativeModeTabRegistry.getName(selectedTab));
        ResourceLocation selectedTabId = CreativeModeTabRegistry.getName(selectedTab);

        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
        int left = accessor.organized_creative$getLeftPos()-32;
        int top = accessor.organized_creative$getTopPos()+14;

        int width = 35;
        int height = 23;

        int i = 0;
        for (ResourceLocation subtabLoc : subtabs) {
            int y = top+(24*i);
            int x = left;

            if (subtabLoc.equals(selectedTabId)) {
                guiGraphics.blitSprite(organized_creative$SELECTED_SIDE_TAB, x, y, width, height);
            } else {
                x += 2;
                guiGraphics.blitSprite(organized_creative$UNSELECTED_SIDE_TAB, x, y, width, height);
            }

            CreativeModeTab subtab = CreativeModeTabRegistry.getTab(subtabLoc);
            guiGraphics.renderItem(subtab.getIconItem(), x + width / 2 - 4, y + 23/2-8);
            i++;
        }
    }
}
