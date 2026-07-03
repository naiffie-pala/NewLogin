package me.naiffie.newlogin;

import org.bukkit.plugin.java.JavaPlugin;

public final class NewLogin extends JavaPlugin {

    private PlayerDataStore playerDataStore;
    private AuthManager authManager;
    private LangManager langManager;
    private PremiumRegistry premiumRegistry;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.playerDataStore = new PlayerDataStore(this);
        this.authManager = new AuthManager();
        this.langManager = new LangManager(this);
        this.premiumRegistry = new PremiumRegistry();

        RegisterDialog registerDialog = new RegisterDialog(this);
        LoginDialog loginDialog = new LoginDialog(this);
        AdminAccountsGui adminGui = new AdminAccountsGui(this);

        getServer().getPluginManager().registerEvents(
                new AuthListener(this, registerDialog, loginDialog), this);
        getServer().getPluginManager().registerEvents(
                new AdminGuiListener(this, adminGui), this);
        getServer().getPluginManager().registerEvents(
                new PremiumSkinListener(this), this);

        var newLoginCommand = getCommand("newlogin");
        if (newLoginCommand != null) {
            newLoginCommand.setExecutor(new NewLoginCommand(this, adminGui));
        }

        getLogger().info("NewLogin activé.");
    }

    @Override
    public void onDisable() {
        getLogger().info("NewLogin désactivé.");
    }

    public PlayerDataStore getPlayerDataStore() {
        return playerDataStore;
    }

    public AuthManager getAuthManager() {
        return authManager;
    }

    public LangManager getLangManager() {
        return langManager;
    }

    public PremiumRegistry getPremiumRegistry() {
        return premiumRegistry;
    }
}