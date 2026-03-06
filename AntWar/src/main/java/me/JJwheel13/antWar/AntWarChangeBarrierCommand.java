package me.JJwheel13.antWar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class AntWarChangeBarrierCommand implements CommandExecutor {

    private final AntWarGame game;

    public AntWarChangeBarrierCommand(AntWarGame game) { this.game = game; }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (game.isGameInProgress()) {
            commandSender.sendMessage(Component.text("[ANTWAR] IS ALREADY ACTIVE").decorate(TextDecoration.BOLD));
            return false;
        }
        if (args.length == 1) {
            switch (args[0].toLowerCase()) {
                case "true":
                    game.setActiveBarrier(true);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET BARRIER TO TRUE").decorate(TextDecoration.BOLD));
                    return true;
                case "false":
                    game.setActiveBarrier(false);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET BARRIER TO FALSE").decorate(TextDecoration.BOLD));
                    return true;
                default:
                    return false;
            }
        }
        return false;
    }
}
