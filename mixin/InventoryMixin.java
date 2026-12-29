package net.snackbag.orgacreative.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.snackbag.orgacreative.OrganizedCreativeMod;
import net.snackbag.orgacreative.tab.DistributedTab;
import net.snackbag.orgacreative.tab.SubtabManager;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class InventoryMixin {
    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    protected abstract void selectTab(CreativeModeTab tab);

    @Shadow
    private CreativeTabsScreenPage currentPage;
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



    // RENDERING
    // render subtab buttons

    @Unique
    private static final ResourceLocation organized_creative$SELECTED_SIDE_TAB =
            OrganizedCreativeMod.id("creative/subtab_selected");
    @Unique
    private static final ResourceLocation organized_creative$UNSELECTED_SIDE_TAB =
            OrganizedCreativeMod.id("creative/subtab");

    @Unique
    private static final int organized_creative$subtabWidth = 31;
    @Unique
    private static final int organized_creative$subtabHeight = 26;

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

        subtabs.addFirst(CreativeModeTabRegistry.getName(organized_creative$selectedFullTab));
        ResourceLocation selectedTabId = CreativeModeTabRegistry.getName(selectedTab);

        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
        int left = accessor.organized_creative$getLeftPos() - organized_creative$subtabWidth + 3;
        int top = accessor.organized_creative$getTopPos();

        int y = top;
        int x = left + 1;
        for (ResourceLocation subtabLoc : subtabs) {
            if (subtabLoc.equals(selectedTabId)) {
                guiGraphics.blitSprite(organized_creative$SELECTED_SIDE_TAB, x, y, organized_creative$subtabWidth, organized_creative$subtabHeight);
            } else {
                guiGraphics.blitSprite(organized_creative$UNSELECTED_SIDE_TAB, x, y, organized_creative$subtabWidth, organized_creative$subtabHeight);
            }

            CreativeModeTab subtab = CreativeModeTabRegistry.getTab(subtabLoc);
            guiGraphics.renderItem(subtab.getIconItem(), x + organized_creative$subtabWidth / 2 - 7, y + organized_creative$subtabHeight / 2 - 8);

            y += organized_creative$subtabHeight + 1;
        }
    }

    // render full tab button even while in a subtab
    @ModifyVariable(
            method = "renderTabButton",
            at = @At(value = "STORE"),
            name = "flag"
    )
    private boolean organized_creative$subtabSelection(boolean original, @Local(argsOnly = true) CreativeModeTab creativeModeTab) {
        return original || creativeModeTab == organized_creative$selectedFullTab;
    }

    @ModifyExpressionValue(
            method = "renderBg",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;contains(Ljava/lang/Object;)Z"
            )
    )
    private boolean organized_creative$containsFullTab(boolean original) {
        return currentPage.getVisibleTabs().contains(organized_creative$selectedFullTab);
    }

    @ModifyArg(
            method = "renderBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;renderTabButton(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/CreativeModeTab;)V",
                    ordinal = 1
            ),
            index = 1
    )
    private CreativeModeTab organized_creative$onlyRenderFullTab(CreativeModeTab creativeModeTab) {
        return organized_creative$selectedFullTab;
    }


    // INPUT
    // handle clicking

    @WrapOperation(
            method = "mouseClicked",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/EffectRenderingInventoryScreen;mouseClicked(DDI)Z"
            )
    )
    private boolean organized_creative$handleSubtabSwitch(CreativeModeInventoryScreen instance, double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (button == 0) {
            // if in box
            CreativeModeTab tab = organized_creative$getSubtabAtY((int) mouseX, (int) mouseY);
            if (tab != null) {
                selectTab(tab);
                return true;
            }
        }

        return original.call(instance, mouseX, mouseY, button);
    }

    // tooltips
    @ModifyExpressionValue(
            method = "checkTabHovering",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;isHovering(IIIIDD)Z"
            )
    )
    private boolean organized_creative$checkSubtabHovering(
            boolean original,
            @Local(argsOnly = true) CreativeModeTab creativeModeTab,
            @Local(ordinal = 0, argsOnly = true) int mouseX,
            @Local(ordinal = 1, argsOnly = true) int mouseY
    ) {
        DistributedTab distTab = (DistributedTab) creativeModeTab;
        if (distTab.organized_creative$isSubtab() && original) original = false; // fix game thinking the tab is at its original position
        return original || organized_creative$getSubtabAtY(mouseX, mouseY) == creativeModeTab;
    }

    @ModifyExpressionValue(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/gui/CreativeTabsScreenPage;getVisibleTabs()Ljava/util/List;"
            )
    )
    private List<CreativeModeTab> organized_creative$addSubtabs(List<CreativeModeTab> original) {
        List<CreativeModeTab> tabs = new ArrayList<>(original);

        for (CreativeModeTab tab : original) {
            DistributedTab distTab = (DistributedTab) tab;
            tabs.addAll(distTab.organized_creative$getSubtabs().stream()
                    .map(CreativeModeTabRegistry::getTab)
                    .toList());
        }

        return tabs;
    }

    // tab QOL
    @Unique
    private CreativeModeTab organized_creative$getSubtabAtY(int mouseX, int mouseY) {
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
        int leftStart = accessor.organized_creative$getLeftPos() - organized_creative$subtabWidth + 3;
        int leftEnd = accessor.organized_creative$getLeftPos();
        int topStart = accessor.organized_creative$getTopPos();

        if (!(mouseX >= leftStart && mouseX <= leftEnd && mouseY >= topStart)) {
            return null;
        }

        DistributedTab distTab = (DistributedTab) organized_creative$selectedFullTab;
        LinkedHashSet<ResourceLocation> subtabs = distTab.organized_creative$getSubtabs();

        if (subtabs.isEmpty()) return organized_creative$selectedFullTab;
        subtabs.addFirst(CreativeModeTabRegistry.getName(organized_creative$selectedFullTab));

        int y = mouseY - topStart;
        int yBuf = 0;
        for (ResourceLocation subtabLoc : subtabs) {
            if (y > yBuf && y < yBuf + organized_creative$subtabHeight) {
                return CreativeModeTabRegistry.getTab(subtabLoc);
            }

            yBuf += organized_creative$subtabHeight + 1;
        }

        return null;
    }


    // FIX INVENTORY OPENING
    @ModifyExpressionValue(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;contains(Ljava/lang/Object;)Z"
            )
    )
    private boolean original_tabs$containsFullTab(boolean original) {
        return currentPage.getVisibleTabs().contains(organized_creative$selectedFullTab);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void original_tabs$fixFullTab(CallbackInfo ci) {
        if (organized_creative$selectedFullTab == null) {
            organized_creative$selectedFullTab = selectedTab;
        }

        organized_creative$selectedFullTab = SubtabManager.INSTANCE.get().findFullTab(CreativeModeTabRegistry.getName(selectedTab));
    }
}
