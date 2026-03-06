package me.JJwheel13.antWar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class AntWarChangeTimerCommand implements CommandExecutor {

    private final AntWarGame game;

    public AntWarChangeTimerCommand(AntWarGame game) { this.game = game; }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if(game.isGameInProgress()) {
            commandSender.sendMessage(Component.text("[ANTWAR] IS ALREADY ACTIVE").decorate(TextDecoration.BOLD));
            return false;
        }
        if(args.length == 1) {
            try {
                int targetedTotalTime = Integer.parseInt(args[0]);
                if(targetedTotalTime < 0) {
                    game.setActiveTimer(false);
                    commandSender.sendMessage(Component.text("[ANTWAR] DISABLED TIMER").decorate(TextDecoration.BOLD));
                    return true;
                } else {
                    game.setActiveTimer(true);
                    game.setTotalTime(targetedTotalTime);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET TIME-LIMIT TO " + targetedTotalTime).decorate(TextDecoration.BOLD));
                    return true;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }
}
