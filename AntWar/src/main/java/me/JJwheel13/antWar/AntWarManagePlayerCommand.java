package me.JJwheel13.antWar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AntWarManagePlayerCommand implements CommandExecutor {

    private final AntWarGame game;

    public AntWarManagePlayerCommand(AntWarGame game) { this.game = game; }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if(game.isGameInProgress()) {
            commandSender.sendMessage(Component.text("[ANTWAR] IS ALREADY ACTIVE").decorate(TextDecoration.BOLD));
            return false;
        }
        if(args.length == 3) {
            Player targetedPlayer = Bukkit.getPlayer(args[0]);
            if(targetedPlayer != null) {
                switch(args[1].toLowerCase()) {
                    case "add":
                        switch(args[2].toLowerCase()) {
                            case "gold":
                                if(game.getFixedGoldPlayers().contains(targetedPlayer)) {
                                    commandSender.sendMessage(Component.text("[ANTWAR] " + targetedPlayer + " ALREADY EXISTS ON THE GOLD TEAM").decorate(TextDecoration.BOLD));
                                    return false;
                                } else {
                                    game.addGoldPlayer(targetedPlayer);
                                    commandSender.sendMessage(Component.text("[ANTWAR] PRE-ADDED " + targetedPlayer.getName() + " TO THE GOLD TEAM").decorate(TextDecoration.BOLD));
                                    return true;
                                }
                            case "purple":
                                if(game.getFixedPurplePlayers().contains(targetedPlayer)) {
                                    commandSender.sendMessage(Component.text("[ANTWAR] " + targetedPlayer + " ALREADY EXISTS ON THE PURPLE TEAM").decorate(TextDecoration.BOLD));
                                    return false;
                                } else {
                                    game.addPurplePlayer(targetedPlayer);
                                    commandSender.sendMessage(Component.text("[ANTWAR] PRE-ADDED " + targetedPlayer.getName() + " TO THE PURPLE TEAM").decorate(TextDecoration.BOLD));
                                    return true;
                                }
                            default:
                                return false;
                        }
                    case "remove":
                        switch(args[2].toLowerCase()) {
                            case "gold":
                                if(game.getFixedGoldPlayers().contains(targetedPlayer)) {
                                    game.removeGoldPlayer(targetedPlayer);
                                    commandSender.sendMessage(Component.text("[ANTWAR] REMOVED " + targetedPlayer.getName() + " FROM THE GOLD TEAM").decorate(TextDecoration.BOLD));
                                    return true;
                                } else {
                                    commandSender.sendMessage(Component.text("[ANTWAR] " + targetedPlayer + " ISN'T ON THE GOLD TEAM").decorate(TextDecoration.BOLD));
                                    return false;
                                }
                            case "purple":
                                if(game.getFixedPurplePlayers().contains(targetedPlayer)) {
                                    game.removePurplePlayer(targetedPlayer);
                                    commandSender.sendMessage(Component.text("[ANTWAR] REMOVED " + targetedPlayer.getName() + " FROM THE GOLD TEAM").decorate(TextDecoration.BOLD));
                                    return true;
                                } else {
                                    commandSender.sendMessage(Component.text("[ANTWAR] " + targetedPlayer + " ISN'T ON THE GOLD TEAM").decorate(TextDecoration.BOLD));
                                    return false;
                                }
                            default:
                                return false;
                        }
                    default:
                        return false;
                }
            }
        }
        return false;
    }
}
