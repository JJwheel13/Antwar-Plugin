package me.JJwheel13.antWar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class AntWarStartCommand implements CommandExecutor {

    private final AntWarGame game;

    public AntWarStartCommand(AntWarGame game) { this.game = game; }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if(game.isGameInProgress()) {
            commandSender.sendMessage(Component.text("[ANTWAR] IS ALREADY ACTIVE").decorate(TextDecoration.BOLD));
            return false;
        }
        ArrayList<Player> onlinePlayers = new ArrayList<Player>(Bukkit.getOnlinePlayers());
        if(onlinePlayers.size() > 1) {
            game.setPlayers(onlinePlayers);
            game.initializeGame();
            return true;
        }
        return false;
    }
}
