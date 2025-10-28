package com.artillexstudios.axplayerwarps.hooks;

import com.artillexstudios.axapi.utils.StringUtils;
import com.artillexstudios.axintegrations.AxIntegrations;
import com.artillexstudios.axintegrations.integration.protection.ProtectionIntegration;
import com.artillexstudios.axintegrations.integration.protection.ProtectionIntegrations;
import com.artillexstudios.axplayerwarps.hooks.currency.AxQuestBoardHook;
import com.artillexstudios.axplayerwarps.hooks.currency.CurrencyHook;
import com.artillexstudios.axplayerwarps.hooks.currency.ExperienceHook;
import com.artillexstudios.axplayerwarps.hooks.currency.PlaceholderCurrencyHook;
import com.artillexstudios.axplayerwarps.hooks.currency.PlayerPointsHook;
import com.artillexstudios.axplayerwarps.hooks.currency.RedisEconomyHook;
import com.artillexstudios.axplayerwarps.hooks.currency.RoyaleEconomyHook;
import com.artillexstudios.axplayerwarps.hooks.currency.TokenManagerHook;
import com.artillexstudios.axplayerwarps.hooks.currency.VaultHook;
import com.artillexstudios.axplayerwarps.hooks.other.PlaceholderAPIHook;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.yusaki.lamDeathPenalties.api.LamDeathPenaltiesAPI;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

import static com.artillexstudios.axplayerwarps.AxPlayerWarps.CURRENCIES;
import static com.artillexstudios.axplayerwarps.AxPlayerWarps.CONFIG;
import static com.artillexstudios.axplayerwarps.AxPlayerWarps.HOOKS;
import static com.artillexstudios.axplayerwarps.AxPlayerWarps.MESSAGEUTILS;

public class HookManager {
    private static final ArrayList<CurrencyHook> currency = new ArrayList<>();
    private static LamDeathPenaltiesAPI lamDeathPenaltiesAPI = null;

    public static void setupHooks() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderAPIHook().register();
        }
        updateHooks();
    }

    public static void updateHooks() {
        currency.removeIf(currencyHook -> !currencyHook.isPersistent());

        ProtectionIntegrations.values().clear();
        AxIntegrations.INSTANCE.init();

        ProtectionIntegrations.values().removeIf(integration -> !HOOKS.getBoolean("hooks.protection." + integration.id(), false));
        boolean modified = false;
        for (ProtectionIntegration integration : ProtectionIntegrations.values()) {
            if (HOOKS.getString("hooks.protection." + integration.id(), null) == null) {
                modified = true;
                HOOKS.set("hooks.protection." + integration.id(), true);
            }
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into " + integration.id() + "!"));
        }
        if (modified) HOOKS.save();

        if (CURRENCIES.getBoolean("currencies.Experience.register", true))
            currency.add(new ExperienceHook());

        lamDeathPenaltiesAPI = null;
        if (CONFIG.getBoolean("lam-death-penalties.enabled", true) && Bukkit.getPluginManager().getPlugin("LamDeathPenalties") != null) {
            RegisteredServiceProvider<LamDeathPenaltiesAPI> provider = Bukkit.getServicesManager().getRegistration(LamDeathPenaltiesAPI.class);
            if (provider != null) {
                lamDeathPenaltiesAPI = provider.getProvider();
                Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into LamDeathPenalties!"));
            } else {
                Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#FF4444[AxPlayerWarps] Failed to hook into LamDeathPenalties! API provider missing."));
            }
        }

        if (CURRENCIES.getBoolean("currencies.Vault.register", true) && Bukkit.getPluginManager().getPlugin("Vault") != null) {
            currency.add(new VaultHook());
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into Vault!"));
        }

        if (CURRENCIES.getBoolean("currencies.PlayerPoints.register", true) && Bukkit.getPluginManager().getPlugin("PlayerPoints") != null) {
            currency.add(new PlayerPointsHook());
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into PlayerPoints!"));
        }

        if (CURRENCIES.getBoolean("currencies.RoyaleEconomy.register", true) && Bukkit.getPluginManager().getPlugin("RoyaleEconomy") != null) {
            currency.add(new RoyaleEconomyHook());
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into RoyaleEconomy!"));
        }

        if (CURRENCIES.getBoolean("currencies.TokenManager.register", true) && Bukkit.getPluginManager().getPlugin("TokenManager") != null) {
            currency.add(new TokenManagerHook());
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into TokenManager!"));
        }

        if (CURRENCIES.getBoolean("currencies.AxQuestBoard.register", true) && Bukkit.getPluginManager().getPlugin("AxQuestBoard") != null) {
            currency.add(new AxQuestBoardHook());
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into AxQuestBoard!"));
        }

        if (CURRENCIES.getBoolean("currencies.RedisEconomy.register", true) && Bukkit.getPluginManager().getPlugin("RedisEconomy") != null) {
            for (Map<Object, Object> curr : CURRENCIES.getMapList("currencies.RedisEconomy.enabled")) {
                currency.add(new RedisEconomyHook((String) curr.get("currency-name"), (String) curr.get("name")));
            }
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into RedisEconomy!"));
        }

        for (String str : CURRENCIES.getSection("placeholder-currencies").getRoutesAsStrings(false)) {
            if (!CURRENCIES.getBoolean("placeholder-currencies." + str + ".register", false)) continue;
            currency.add(new PlaceholderCurrencyHook(str, CURRENCIES.getSection("placeholder-currencies." + str)));
            Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Loaded placeholder currency " + str + "!"));
        }

        for (CurrencyHook hook : currency) hook.setup();
    }

    @SuppressWarnings("unused")
    public static void registerCurrencyHook(@NotNull Plugin plugin, @NotNull CurrencyHook currencyHook) {
        currency.add(currencyHook);
        Bukkit.getConsoleSender().sendMessage(StringUtils.formatToString("&#33FF33[AxPlayerWarps] Hooked into " + plugin.getName() + "! Note: You must set the currency provider to CUSTOM or it will be overridden after reloading!"));
    }

    @NotNull
    public static ArrayList<CurrencyHook> getCurrency() {
        return currency;
    }

    @Nullable
    public static CurrencyHook getCurrencyHook(@NotNull String name) {
        for (CurrencyHook hook : currency) {
            if (!hook.getName().equals(name)) continue;
            return hook;
        }

        return null;
    }

    public static boolean canBuild(Player player, Location location) {
        for (ProtectionIntegration integration : ProtectionIntegrations.values()) {
            if (integration.canBuild(player, location)) continue;
            return false;
        }
        return true;
    }

    public static void handleLamDeathPenalties(@NotNull Player player) {
        if (lamDeathPenaltiesAPI == null) return;

        int cost = Math.max(0, CONFIG.getInt("lam-death-penalties.warp-cost", 0));
        if (cost <= 0) return;

        UUID uuid = player.getUniqueId();
        int before = lamDeathPenaltiesAPI.getSoulPoints(uuid);
        if (before <= 0) return;

        lamDeathPenaltiesAPI.removeSoulPoints(uuid, cost);
        int deducted = Math.min(cost, before);

        if (deducted <= 0) return;
        if (!CONFIG.getBoolean("lam-death-penalties.send-message", true)) return;

        MESSAGEUTILS.sendLang(player, "lamdeathpenalties.spent", Map.of(
                "%points%", Integer.toString(deducted),
                "%remaining%", Integer.toString(Math.max(0, lamDeathPenaltiesAPI.getSoulPoints(uuid)))
        ));
    }
}
