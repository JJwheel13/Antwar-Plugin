package me.JJwheel13.antWar;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class AntWar extends JavaPlugin {

    private AntWarGame game;

    @Override
    public void onEnable() {
        game = new AntWarGame(this);
        getServer().getPluginManager().registerEvents(game, this);
        Objects.requireNonNull(getCommand("AWstart")).setExecutor(new AntWarStartCommand(game));
        Objects.requireNonNull(getCommand("AWchangeBarrier")).setExecutor(new AntWarChangeBarrierCommand(game));
        Objects.requireNonNull(getCommand("AWchangeOres")).setExecutor(new AntWarChangeOresCommand(game));
        Objects.requireNonNull(getCommand("AWchangeTimeLimit")).setExecutor(new AntWarChangeTimerCommand(game));
        Objects.requireNonNull(getCommand("AWmanagePlayer")).setExecutor(new AntWarManagePlayerCommand(game));
        Objects.requireNonNull(getCommand("AWchangeQueenHealth")).setExecutor(new AntWarChangeQueenHealthCommand(game));
        Objects.requireNonNull(getCommand("AWtutorial")).setExecutor(new AntWarDisplayTutorialCommand(game));
    }
}
