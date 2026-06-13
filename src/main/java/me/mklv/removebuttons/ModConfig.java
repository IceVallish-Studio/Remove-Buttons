package me.mklv.removebuttons;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "removebuttons.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ModConfig INSTANCE = new ModConfig();

    // Main Menu Buttons
    public boolean hideMainMenuFriends = true;
    public boolean hideMainMenuSingleplayer = false;
    public boolean hideMainMenuMultiplayer = false;
    public boolean hideMainMenuRealms = false;
    public boolean hideMainMenuOptions = false;
    public boolean hideMainMenuQuit = false;
    public boolean hideMainMenuAccessibility = false;
    public boolean hideMainMenuLanguage = false;
    public boolean hideMainMenuModMenu = false;

    // Pause Menu Buttons
    public boolean hidePauseMenuFriends = true;
    public boolean hidePauseMenuReturnToGame = false;
    public boolean hidePauseMenuAdvancements = false;
    public boolean hidePauseMenuStats = false;
    public boolean hidePauseMenuSendFeedback = true;
    public boolean hidePauseMenuReportBugs = true;
    public boolean hidePauseMenuShareToLan = false;
    public boolean hidePauseMenuDisconnect = false;
    public boolean hidePauseMenuOptions = false;
    public boolean hidePauseMenuModMenu = false;
    public boolean hidePauseMenuReportPlayers = true;

    public static void load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                INSTANCE = GSON.fromJson(reader, ModConfig.class);
                if (INSTANCE == null) {
                    INSTANCE = new ModConfig();
                }
            } catch (Exception e) {
                RemoveButtonsMod.LOGGER.error("Failed to load config", e);
                INSTANCE = new ModConfig();
            }
        } else {
            INSTANCE.save();
        }
    }

    public void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            RemoveButtonsMod.LOGGER.error("Failed to save config", e);
        }
    }
}
