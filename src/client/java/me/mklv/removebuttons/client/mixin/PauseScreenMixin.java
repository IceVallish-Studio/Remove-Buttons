package me.mklv.removebuttons.client.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.mklv.removebuttons.ModConfig;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = PauseScreen.class, priority = 10000)
public abstract class PauseScreenMixin extends Screen {

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        // Only rearrange if pause menu is shown
        PauseScreen pauseScreen = (PauseScreen) (Object) this;
        if (!pauseScreen.showsPauseMenu()) {
            return;
        }

        ModConfig config = ModConfig.INSTANCE;

        // 1. Identify existing buttons
        AbstractWidget returnToGame = null;
        AbstractWidget advancements = null;
        AbstractWidget stats = null;
        AbstractWidget options = null;
        AbstractWidget lan = null;
        AbstractWidget disconnect = null;
        List<AbstractWidget> smallButtons = new ArrayList<>();
        AbstractWidget modMenuBig = null;
        List<AbstractWidget> otherBigButtons = new ArrayList<>();
        // Collect Essential (and other unknown-mod) widgets to preserve them untouched
        List<AbstractWidget> externalModWidgets = new ArrayList<>();

        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget widget) {
                // Ignore StringWidget instances (text labels, e.g. "Game Menu" title)
                if (widget instanceof net.minecraft.client.gui.components.StringWidget) {
                    continue;
                }

                // Skip widgets injected by Essential or other external mods so we
                // don't disturb their positioning. We identify them by package name.
                if (isExternalModWidget(widget)) {
                    externalModWidgets.add(widget);
                    continue;
                }

                // If it's FriendsButton
                if (widget instanceof FriendsButton) {
                    if (config.hidePauseMenuFriends) {
                        continue;
                    }
                    smallButtons.add(widget);
                    continue;
                }

                Component msg = widget.getMessage();
                if (msg != null && msg.getContents() instanceof TranslatableContents translatable) {
                    String key = translatable.getKey();
                    if (key != null) {
                        if (key.equals("menu.returnToGame")) {
                            if (config.hidePauseMenuReturnToGame) continue;
                            returnToGame = widget;
                        } else if (key.equals("gui.advancements") || key.equals("menu.advancements")) {
                            if (config.hidePauseMenuAdvancements) continue;
                            advancements = widget;
                        } else if (key.equals("gui.stats") || key.equals("menu.stats")) {
                            if (config.hidePauseMenuStats) continue;
                            stats = widget;
                        } else if (key.equals("menu.options")) {
                            if (config.hidePauseMenuOptions) continue;
                            options = widget;
                        } else if (key.equals("menu.multiplayerOptions.button") || key.equals("menu.shareToLan")) {
                            if (config.hidePauseMenuShareToLan) continue;
                            lan = widget;
                        } else if (key.equals("menu.disconnect") || key.equals("menu.returnToMenu")) {
                            if (config.hidePauseMenuDisconnect) continue;
                            disconnect = widget;
                        } else if (key.equals("menu.reportBugs")) {
                            if (config.hidePauseMenuReportBugs) continue;
                            smallButtons.add(widget);
                        } else if (key.equals("menu.sendFeedback")) {
                            if (config.hidePauseMenuSendFeedback) continue;
                            smallButtons.add(widget);
                        } else if (key.equals("menu.playerReporting")) {
                            if (config.hidePauseMenuReportPlayers) continue;
                            smallButtons.add(widget);
                        } else if (key.equals("modmenu.title")) {
                            if (config.hidePauseMenuModMenu) continue;
                            if (widget.getWidth() < 50) {
                                smallButtons.add(widget);
                            } else {
                                modMenuBig = widget;
                            }
                        } else {
                            if (widget.getWidth() >= 98) {
                                otherBigButtons.add(widget);
                            } else {
                                smallButtons.add(widget);
                            }
                        }
                    } else {
                        if (widget.getWidth() >= 98) {
                            otherBigButtons.add(widget);
                        } else {
                            smallButtons.add(widget);
                        }
                    }
                } else {
                    if (widget.getWidth() >= 98) {
                        otherBigButtons.add(widget);
                    } else {
                        smallButtons.add(widget);
                    }
                }
            }
        }

        // 2. Clear all widgets and rebuild layout
        this.clearWidgets();

        // 3. Add title back
        int textWidth = this.font.width(this.title);
        this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(
                this.width / 2 - textWidth / 2, 
                40, 
                textWidth, 
                9, 
                this.title, 
                this.font
        ));

        // 4. Construct GridLayout
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().padding(4, 4, 4, 0);
        GridLayout.RowHelper helper = gridLayout.createRowHelper(2);

        if (returnToGame != null) {
            helper.addChild(returnToGame, 2, gridLayout.newCellSettings().paddingTop(50));
        }

        if (advancements != null && stats != null) {
            advancements.setWidth(98);
            stats.setWidth(98);
            helper.addChild(advancements);
            helper.addChild(stats);
        } else if (advancements != null) {
            advancements.setWidth(204);
            helper.addChild(advancements, 2);
        } else if (stats != null) {
            stats.setWidth(204);
            helper.addChild(stats, 2);
        }

        if (options != null && lan != null) {
            options.setWidth(98);
            lan.setWidth(98);
            helper.addChild(options);
            helper.addChild(lan);
        } else if (options != null) {
            options.setWidth(204);
            helper.addChild(options, 2);
        } else if (lan != null) {
            lan.setWidth(204);
            helper.addChild(lan, 2);
        }

        if (modMenuBig != null) {
            modMenuBig.setWidth(204);
            helper.addChild(modMenuBig, 2);
        }

        for (AbstractWidget widget : otherBigButtons) {
            widget.setWidth(204);
            helper.addChild(widget, 2);
        }

        int numSmall = smallButtons.size();
        if (numSmall > 2) {
            LinearLayout iconButtonRow = LinearLayout.horizontal().spacing(4);
            for (AbstractWidget widget : smallButtons) {
                iconButtonRow.addChild(widget);
            }
            helper.addChild(iconButtonRow, 2, gridLayout.newCellSettings().alignHorizontallyCenter());
        }

        if (disconnect != null) {
            disconnect.setWidth(204);
            helper.addChild(disconnect, 2);
        }

        gridLayout.arrangeElements();
        net.minecraft.client.gui.layouts.FrameLayout.alignInRectangle(gridLayout, 0, 0, this.width, this.height, 0.5F, 0.25F);
        gridLayout.visitWidgets(this::addRenderableWidget);

        // Re-add External mod widgets (e.g. Essential) after our layout rebuild
        // so they retain their original positions.
        for (AbstractWidget externalWidget : externalModWidgets) {
            this.addRenderableWidget(externalWidget);
        }

        // 5. Position small buttons next to bottom big button if <= 2
        if (numSmall > 0 && numSmall <= 2) {
            AbstractWidget targetButton = null;
            int maxY = -1;
            for (GuiEventListener child : this.children()) {
                if (child instanceof AbstractWidget widget && widget.getWidth() >= 98) {
                    if (widget.getY() > maxY) {
                        maxY = widget.getY();
                        targetButton = widget;
                    }
                }
            }

            if (targetButton != null) {
                if (numSmall == 1) {
                    AbstractWidget small = smallButtons.get(0);
                    small.setPosition(targetButton.getX() - 24, targetButton.getY());
                    this.addRenderableWidget(small);
                } else {
                    AbstractWidget small1 = smallButtons.get(0);
                    AbstractWidget small2 = smallButtons.get(1);
                    small1.setPosition(targetButton.getX() - 24, targetButton.getY());
                    small2.setPosition(targetButton.getX() + targetButton.getWidth() + 4, targetButton.getY());
                    this.addRenderableWidget(small1);
                    this.addRenderableWidget(small2);
                }
            } else {
                int smallRowY = this.height / 2;
                for (int i = 0; i < numSmall; i++) {
                    AbstractWidget small = smallButtons.get(i);
                    small.setPosition(this.width / 2 - (numSmall * 20 + (numSmall - 1) * 4) / 2 + i * 24, smallRowY);
                    this.addRenderableWidget(small);
                }
            }
        }
    }

    /**
     * Returns true if this widget was injected by an external mod (e.g. Essential)
     * rather than by vanilla Minecraft or this mod itself.
     * We identify external widgets by checking whether their class package does NOT
     * start with "net.minecraft" or known safe mod packages.
     */
    private static boolean isExternalModWidget(AbstractWidget widget) {
        String className = widget.getClass().getName();
        // Allow vanilla Minecraft widgets
        if (className.startsWith("net.minecraft.")) return false;
        // Allow our own mod widgets (none currently, but future-proof)
        if (className.startsWith("me.mklv.removebuttons.")) return false;
        // Allow ModMenu widgets
        if (className.startsWith("com.terraformersmc.modmenu.")) return false;
        // Everything else (e.g. gg.essential.*, com.example.somemod.*) is treated
        // as external and left untouched.
        return true;
    }
}
