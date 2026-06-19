package me.mklv.removebuttons.client.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.jspecify.annotations.Nullable;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;

import me.mklv.removebuttons.ModConfig;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = TitleScreen.class, priority = 10000)
public abstract class TitleScreenMixin extends Screen {

    @Shadow @Nullable private RealmsNotificationsScreen realmsNotificationsScreen;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        ModConfig config = ModConfig.INSTANCE;
        
        // 1. Hide Realms Notification Screen if realms is hidden
        if (config.hideMainMenuRealms) {
            this.realmsNotificationsScreen = null;
        }

        // 2. Identify and remove hidden widgets
        List<GuiEventListener> toRemove = new ArrayList<>();

        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget widget) {
                // Never remove widgets from external mods (e.g. Essential)
                if (isExternalModWidget(widget)) continue;

                // Check if it's the FriendsButton
                if (widget instanceof FriendsButton && config.hideMainMenuFriends) {
                    toRemove.add(widget);
                    continue;
                }

                // Check other buttons by translation key
                Component msg = widget.getMessage();
                if (msg != null && msg.getContents() instanceof TranslatableContents translatable) {
                    String key = translatable.getKey();
                    if (key != null) {
                        if (config.hideMainMenuSingleplayer && key.equals("menu.singleplayer")) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuMultiplayer && key.equals("menu.multiplayer")) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuRealms && key.equals("menu.online")) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuOptions && key.equals("menu.options")) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuQuit && key.equals("menu.quit")) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuAccessibility && (key.equals("options.accessibility") || key.equals("narrator.button.accessibility"))) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuLanguage && key.equals("options.language")) {
                            toRemove.add(widget);
                        } else if (config.hideMainMenuModMenu && key.equals("modmenu.title")) {
                            toRemove.add(widget);
                        }
                    }
                }
            }
        }

        for (GuiEventListener widget : toRemove) {
            this.removeWidget(widget);
        }

        // 3. Rearrange remaining widgets
        AbstractWidget singleplayer = null;
        AbstractWidget multiplayer = null;
        AbstractWidget realms = null;
        AbstractWidget options = null;
        AbstractWidget quit = null;
        List<AbstractWidget> smallButtons = new ArrayList<>();
        AbstractWidget modMenuBig = null;

        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget widget) {
                // Skip widgets from external mods (e.g. Essential) during rearrangement
                if (isExternalModWidget(widget)) continue;

                if (widget instanceof FriendsButton) {
                    smallButtons.add(widget);
                    continue;
                }

                Component msg = widget.getMessage();
                if (msg != null && msg.getContents() instanceof TranslatableContents translatable) {
                    String key = translatable.getKey();
                    if (key != null) {
                        if (key.equals("menu.singleplayer")) {
                            singleplayer = widget;
                        } else if (key.equals("menu.multiplayer")) {
                            multiplayer = widget;
                        } else if (key.equals("menu.online")) {
                            realms = widget;
                        } else if (key.equals("menu.options")) {
                            options = widget;
                        } else if (key.equals("menu.quit")) {
                            quit = widget;
                        } else if (key.equals("options.language")) {
                            smallButtons.add(widget);
                        } else if (key.equals("options.accessibility") || key.equals("narrator.button.accessibility")) {
                            smallButtons.add(widget);
                        } else if (key.equals("modmenu.title")) {
                            if (widget.getWidth() < 50) {
                                smallButtons.add(widget);
                            } else {
                                modMenuBig = widget;
                            }
                        }
                    }
                }
            }
        }

        int y = this.height / 4 + 48;

        if (singleplayer != null) {
            singleplayer.setPosition(this.width / 2 - 100, y);
            singleplayer.setWidth(200);
            y += 24;
        }

        if (multiplayer != null) {
            multiplayer.setPosition(this.width / 2 - 100, y);
            multiplayer.setWidth(200);
            y += 24;
        }

        if (realms != null) {
            realms.setPosition(this.width / 2 - 100, y);
            realms.setWidth(200);
            y += 24;
        }

        if (modMenuBig != null) {
            modMenuBig.setPosition(this.width / 2 - 100, y);
            modMenuBig.setWidth(200);
            y += 24;
        }

        AbstractWidget lastRowLeft = null;
        AbstractWidget lastRowRight = null;

        if (options != null && quit != null) {
            options.setPosition(this.width / 2 - 100, y);
            options.setWidth(98);
            quit.setPosition(this.width / 2 + 2, y);
            quit.setWidth(98);
            lastRowLeft = options;
            lastRowRight = quit;
        } else if (options != null) {
            options.setPosition(this.width / 2 - 100, y);
            options.setWidth(200);
            lastRowLeft = options;
        } else if (quit != null) {
            quit.setPosition(this.width / 2 - 100, y);
            quit.setWidth(200);
            lastRowLeft = quit;
        }

        int numSmall = smallButtons.size();
        if (numSmall > 0) {
            if (numSmall <= 2 && lastRowLeft != null) {
                if (numSmall == 1) {
                    smallButtons.get(0).setPosition(this.width / 2 - 100 - 24, lastRowLeft.getY());
                } else {
                    smallButtons.get(0).setPosition(this.width / 2 - 100 - 24, lastRowLeft.getY());
                    smallButtons.get(1).setPosition(this.width / 2 + 100 + 4, lastRowLeft.getY());
                }
                y += 24;
            } else {
                int smallRowY = y;
                y += 24;

                if (options != null && quit != null) {
                    options.setPosition(this.width / 2 - 100, y);
                    quit.setPosition(this.width / 2 + 2, y);
                } else if (options != null) {
                    options.setPosition(this.width / 2 - 100, y);
                } else if (quit != null) {
                    quit.setPosition(this.width / 2 - 100, y);
                }

                for (int i = 0; i < numSmall; i++) {
                    smallButtons.get(i).setPosition(getMyHorizontalPosition(i + 1, numSmall, 20), smallRowY);
                }
                y += 24;
            }
        } else {
            if (lastRowLeft != null) {
                y += 24;
            }
        }
    }

    private int getMyHorizontalPosition(int currentButton, int numberOfButtons, int buttonWidth) {
        int totalWidth = numberOfButtons * buttonWidth + (numberOfButtons - 1) * 4;
        return this.width / 2 - totalWidth / 2 + (currentButton - 1) * (buttonWidth + 4);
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
