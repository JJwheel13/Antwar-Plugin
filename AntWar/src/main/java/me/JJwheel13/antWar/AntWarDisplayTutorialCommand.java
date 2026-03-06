package me.JJwheel13.antWar;

import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class AntWarDisplayTutorialCommand implements CommandExecutor {

    private final AntWarGame game;

    public AntWarDisplayTutorialCommand(AntWarGame game) { this.game = game; }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if(game.isGameInProgress() && args.length == 0) {
            commandSender.sendMessage(Component.text("━─━────༺ ANTWAR ༻────━─━"));
            commandSender.sendMessage(Component.text("The goal is to defeat the opposing colonies queen."));
            commandSender.sendMessage(Component.text("The arena is filled with materials that you can craft materials with."));
            commandSender.sendMessage(Component.text("You can also exchange certain materials with your queen."));
            commandSender.sendMessage(Component.text("Outplay your opponents in offensive and defensive strategies to win!"));
            commandSender.sendMessage(Component.text("The goal is to defeat the opposing colonies queen"));
            commandSender.sendMessage(Component.text("───────────────────"));
            return true;
        }
        return false;
    }
}