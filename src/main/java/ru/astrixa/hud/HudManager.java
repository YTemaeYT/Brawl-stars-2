package ru.astrixa.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Скорборд, таб и action bar в стиле фото
public final class HudManager {

    private final AstrixaHUD plugin;
    private final Economy economy;
    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Integer> deaths = new HashMap<>();

    public HudManager(AstrixaHUD plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    public int kills(UUID id) { return kills.getOrDefault(id, 0); }
    public int deaths(UUID id) { return deaths.getOrDefault(id, 0); }
    public void addKill(UUID id) { kills.merge(id, 1, Integer::sum); }
    public void addDeath(UUID id) { deaths.merge(id, 1, Integer::sum); }

    public void refreshAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            updateActionBar(p);
            updateScoreboard(p);
            updateTab(p);
        }
    }

    // Нижняя строка: монеты | аметисты
    private void updateActionBar(Player p) {
        // полоса из пака, затем сдвиг назад и текст поверх неё
        p.sendActionBar(
                net.kyori.adventure.text.Component.text(
                        AstrixaHUD.BOTTOM_BAR + AstrixaHUD.BACK
                        + ChatColor.YELLOW + AstrixaHUD.COIN + " " + economy.get(p.getUniqueId(), "main")
                        + ChatColor.DARK_GRAY + "  |  "
                        + ChatColor.LIGHT_PURPLE + AstrixaHUD.AMETHYST + " " + economy.get(p.getUniqueId(), "credit")));
    }

    // Правая панель: ПРОФИЛЬ и СТАТИСТИКА
    private void updateScoreboard(Player p) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        UUID id = p.getUniqueId();
        Objective obj = board.registerNewObjective("astrixa", "dummy",
                ChatColor.GREEN + AstrixaHUD.CRYSTAL + " " + ChatColor.LIGHT_PURPLE + "ASTRIXA " + ChatColor.GREEN + AstrixaHUD.CRYSTAL);
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        int l = 14;
        obj.getScore(ChatColor.GREEN + "ПРОФИЛЬ").setScore(l--);
        obj.getScore(ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Ник: " + p.getName()).setScore(l--);
        obj.getScore(ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Ранг: " + ChatColor.GRAY + "[Игрок]").setScore(l--);
        obj.getScore(ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Экономика:").setScore(l--);
        obj.getScore(ChatColor.LIGHT_PURPLE + AstrixaHUD.AMETHYST + " Аметисты: " + ChatColor.LIGHT_PURPLE + economy.get(id, "credit")).setScore(l--);
        obj.getScore(ChatColor.YELLOW + AstrixaHUD.COIN + " Монеты: " + ChatColor.YELLOW + economy.get(id, "main")).setScore(l--);
        obj.getScore(" ").setScore(l--);
        obj.getScore(ChatColor.GREEN + "СТАТИСТИКА").setScore(l--);
        obj.getScore(ChatColor.GRAY + AstrixaHUD.SWORD + " Убийства: " + ChatColor.LIGHT_PURPLE + kills(id)).setScore(l--);
        obj.getScore(ChatColor.GRAY + AstrixaHUD.SKULL + " Смерти: " + ChatColor.LIGHT_PURPLE + deaths(id)).setScore(l--);
        obj.getScore("  ").setScore(l--);
        obj.getScore(ChatColor.GREEN + "astrixa.mcsh.gg").setScore(l);
        p.setScoreboard(board);
    }

    // Таб: шапка с онлайном и аметистами, подвал с адресом
    private void updateTab(Player p) {
        int online = Bukkit.getOnlinePlayers().size();
        Component header = Component.empty()
                .append(Component.text(AstrixaHUD.BANNER, NamedTextColor.WHITE))
                .append(Component.newline())
                .append(Component.text(AstrixaHUD.CRYSTAL + " ", NamedTextColor.GREEN))
                .append(Component.text("ASTRIXA", NamedTextColor.LIGHT_PURPLE).decorate(TextDecoration.BOLD))
                .append(Component.text(" " + AstrixaHUD.CRYSTAL, NamedTextColor.GREEN))
                .append(Component.newline())
                .append(Component.text("── АНАРХИЯ #1 ──", NamedTextColor.DARK_PURPLE))
                .append(Component.newline())
                .append(Component.text("Онлайн: ", NamedTextColor.WHITE))
                .append(Component.text(online, NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                .append(Component.text(AstrixaHUD.AMETHYST + " " + economy.get(p.getUniqueId(), "credit"), NamedTextColor.LIGHT_PURPLE));
        Component footer = Component.empty()
                .append(Component.text("✦ ДОБРО ПОЖАЛОВАТЬ ✦", NamedTextColor.GREEN).decorate(TextDecoration.BOLD))
                .append(Component.newline())
                .append(Component.text("astrixa.mcsh.gg", NamedTextColor.GREEN));
        p.sendPlayerListHeaderAndFooter(header, footer);
        p.playerListName(Component.text("✦ ", NamedTextColor.GREEN).append(Component.text(p.getName(), NamedTextColor.WHITE)));
    }
}
