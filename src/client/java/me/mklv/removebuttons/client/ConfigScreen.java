package me.mklv.removebuttons.client;

import me.mklv.removebuttons.ModConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
    private MenuTabBar tabNavigationBar;

    public ConfigScreen(Screen parent) {
        super(Component.literal("RemoveButtons Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Build tab bar
        this.tabNavigationBar = MenuTabBar.builder(this.tabManager, this.width)
                .addTabs(new MainMenuTab(this.font), new PauseMenuTab(this.font))
                .build();
        this.addRenderableWidget(this.tabNavigationBar);

        // Add Save/Done button to footer
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("gui.done"), btn -> {
            ModConfig.INSTANCE.save();
            this.minecraft.setScreenAndShow(this.parent);
        }).width(200).build());

        // Visit footer widgets and register them
        this.layout.visitWidgets(button -> {
            button.setTabOrderGroup(1);
            this.addRenderableWidget(button);
        });

        // Select the first tab
        this.tabNavigationBar.selectTab(0, false);
        this.repositionElements();
    }

    @Override
    protected void repositionElements() {
        if (this.tabNavigationBar != null) {
            this.tabNavigationBar.arrangeElements(this.width);
            int tabAreaTop = this.tabNavigationBar.getRectangle().bottom();
            ScreenRectangle tabArea = new ScreenRectangle(0, tabAreaTop, this.width, this.height - this.layout.getFooterHeight() - tabAreaTop);
            this.tabManager.setTabArea(tabArea);
            this.layout.setHeaderHeight(tabAreaTop);
            this.layout.arrangeElements();
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(this.parent);
    }

    public static class MainMenuTab extends GridLayoutTab {
        public MainMenuTab(net.minecraft.client.gui.Font font) {
            super(Component.literal("Main Menu"));
            GridLayout.RowHelper rowHelper = this.layout.createRowHelper(2);
            rowHelper.defaultCellSetting().padding(4, 8);
            ModConfig config = ModConfig.INSTANCE;

            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Friends"), font)
                    .selected(config.hideMainMenuFriends)
                    .onValueChange((box, val) -> config.hideMainMenuFriends = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Singleplayer"), font)
                    .selected(config.hideMainMenuSingleplayer)
                    .onValueChange((box, val) -> config.hideMainMenuSingleplayer = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Multiplayer"), font)
                    .selected(config.hideMainMenuMultiplayer)
                    .onValueChange((box, val) -> config.hideMainMenuMultiplayer = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Realms"), font)
                    .selected(config.hideMainMenuRealms)
                    .onValueChange((box, val) -> config.hideMainMenuRealms = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Options"), font)
                    .selected(config.hideMainMenuOptions)
                    .onValueChange((box, val) -> config.hideMainMenuOptions = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Quit"), font)
                    .selected(config.hideMainMenuQuit)
                    .onValueChange((box, val) -> config.hideMainMenuQuit = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Accessibility"), font)
                    .selected(config.hideMainMenuAccessibility)
                    .onValueChange((box, val) -> config.hideMainMenuAccessibility = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Language"), font)
                    .selected(config.hideMainMenuLanguage)
                    .onValueChange((box, val) -> config.hideMainMenuLanguage = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Mod Menu"), font)
                    .selected(config.hideMainMenuModMenu)
                    .onValueChange((box, val) -> config.hideMainMenuModMenu = val)
                    .build());
        }
    }

    public static class PauseMenuTab extends GridLayoutTab {
        public PauseMenuTab(net.minecraft.client.gui.Font font) {
            super(Component.literal("Pause Menu"));
            GridLayout.RowHelper rowHelper = this.layout.createRowHelper(2);
            rowHelper.defaultCellSetting().padding(4, 8);
            ModConfig config = ModConfig.INSTANCE;

            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Friends"), font)
                    .selected(config.hidePauseMenuFriends)
                    .onValueChange((box, val) -> config.hidePauseMenuFriends = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Return To Game"), font)
                    .selected(config.hidePauseMenuReturnToGame)
                    .onValueChange((box, val) -> config.hidePauseMenuReturnToGame = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Advancements"), font)
                    .selected(config.hidePauseMenuAdvancements)
                    .onValueChange((box, val) -> config.hidePauseMenuAdvancements = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Statistics"), font)
                    .selected(config.hidePauseMenuStats)
                    .onValueChange((box, val) -> config.hidePauseMenuStats = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Send Feedback"), font)
                    .selected(config.hidePauseMenuSendFeedback)
                    .onValueChange((box, val) -> config.hidePauseMenuSendFeedback = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Report Bugs"), font)
                    .selected(config.hidePauseMenuReportBugs)
                    .onValueChange((box, val) -> config.hidePauseMenuReportBugs = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Open to LAN"), font)
                    .selected(config.hidePauseMenuShareToLan)
                    .onValueChange((box, val) -> config.hidePauseMenuShareToLan = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Disconnect"), font)
                    .selected(config.hidePauseMenuDisconnect)
                    .onValueChange((box, val) -> config.hidePauseMenuDisconnect = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Options"), font)
                    .selected(config.hidePauseMenuOptions)
                    .onValueChange((box, val) -> config.hidePauseMenuOptions = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Mod Menu"), font)
                    .selected(config.hidePauseMenuModMenu)
                    .onValueChange((box, val) -> config.hidePauseMenuModMenu = val)
                    .build());
            rowHelper.addChild(Checkbox.builder(Component.literal("Hide Report Players"), font)
                    .selected(config.hidePauseMenuReportPlayers)
                    .onValueChange((box, val) -> config.hidePauseMenuReportPlayers = val)
                    .build());
        }
    }
}
