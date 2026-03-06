package me.JJwheel13.antWar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class AntWarChangeOresCommand implements CommandExecutor {

    private final AntWarGame game;

    public AntWarChangeOresCommand(AntWarGame game) { this.game = game; }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (game.isGameInProgress()) {
            commandSender.sendMessage(Component.text("[ANTWAR] IS ALREADY ACTIVE").decorate(TextDecoration.BOLD));
            return false;
        }
        if (args.length == 1) {
            switch (args[0].toLowerCase()) {
                case "up":
                    game.setMaterialLevel(0);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET MATERIAL LEVEL TO 'Under-Powered'").decorate(TextDecoration.BOLD));
                    return true;
                case "rp":
                    game.setMaterialLevel(1);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET MATERIAL LEVEL TO 'Regular-Powered'").decorate(TextDecoration.BOLD));
                    return true;
                case "rp+":
                    game.setMaterialLevel(2);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET MATERIAL LEVEL TO 'Regular-Powered +'").decorate(TextDecoration.BOLD));
                    return true;
                case "op":
                    game.setMaterialLevel(3);
                    commandSender.sendMessage(Component.text("[ANTWAR] SET MATERIAL LEVEL TO 'Over-Powered'").decorate(TextDecoration.BOLD));
                    return true;
                default:
                    return false;
            }
        }
        return false;
    }
}
