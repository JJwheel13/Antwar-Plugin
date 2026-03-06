package me.JJwheel13.antWar;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import java.time.Duration;
import java.util.*;

public class AntWarGame implements Listener {

    private final AntWar plugin;
    private boolean gameInProgress = false;
    private boolean activeTimer = true;
    private boolean activeBarrier = true;
    private int timedIntroduction = 13;
    private int remainingTime;
    private int totalTime = 2160;
    private int queenHealth = 200;
    private int materialLevel = 1;
    private ArrayList<Player> players;
    private ArrayList<Player> fixedGoldPlayers = new ArrayList<Player>();
    private ArrayList<Player> fixedPurplePlayers = new ArrayList<Player>();
    private BukkitTask gameLoop;
    private BossBar timerGUI;
    private ScoreboardManager scoreboardManager = Bukkit.getScoreboardManager();
    private Scoreboard scoreboard = scoreboardManager.getMainScoreboard();
    private Team goldTeam;
    private Team purpleTeam;

    public AntWarGame(AntWar plugin) { this.plugin = plugin; }

    public boolean isGameInProgress() { return gameInProgress; }

    public boolean isTimer() { return activeTimer; }

    public ArrayList<Player> getFixedGoldPlayers() {
        return fixedGoldPlayers;
    }

    public ArrayList<Player> getFixedPurplePlayers() {
        return fixedPurplePlayers;
    }

    public void setActiveTimer(boolean activeTimer) { this.activeTimer = activeTimer; }

    public void setTotalTime(int totalTime) { this.totalTime = totalTime; }

    public void setMaterialLevel(int materialLevel) { this.materialLevel = materialLevel; }

    public void setActiveBarrier(boolean activeBarrier) { this.activeBarrier = activeBarrier; }

    public void setQueenHealth(int queenHealth) { this.queenHealth = queenHealth; }

    public void setPlayers(ArrayList<Player> players) { this.players = players; }

    public void addGoldPlayer(Player goldPlayer) {
        fixedGoldPlayers.add(goldPlayer);
    }

    public void addPurplePlayer(Player purplePlayer) {
        fixedPurplePlayers.add(purplePlayer);
    }

    public void removeGoldPlayer(Player goldPlayer) {
        fixedGoldPlayers.remove(goldPlayer);
    }

    public void removePurplePlayer(Player purplePlayer) {
        fixedPurplePlayers.remove(purplePlayer);
    }

    public void fillBlocks(int x1, int y1, int z1, int x2, int y2, int z2, Material[] materials) {
        World world = Bukkit.getWorld("world");
        Random random = new Random();
        if(world != null) {
            int minX = Math.min(x1, x2);
            int maxX = Math.max(x1, x2);
            int minY = Math.min(y1, y2);
            int maxY = Math.max(y1, y2);
            int minZ = Math.min(z1, z2);
            int maxZ = Math.max(z1, z2);
            for(int x = minX; x <= maxX; x++) {
                for(int y = minY; y <= maxY; y++) {
                    for(int z = minZ; z <= maxZ; z++) {
                        Block block = world.getBlockAt(x, y, z);
                        Material type = materials[random.nextInt(materials.length)];
                        if(type != null) {
                            block.setType(type, false);
                        }
                    }
                }
            }
        }
    }

    public void establishTeams() {
        if(scoreboard.getTeam("Gold") != null) {
            Objects.requireNonNull(scoreboard.getTeam("Gold")).unregister();
        }
        if(scoreboard.getTeam("Purple") != null) {
            Objects.requireNonNull(scoreboard.getTeam("Purple")).unregister();
        }
        goldTeam = scoreboard.registerNewTeam("Gold");
        goldTeam.color(NamedTextColor.GOLD);
        goldTeam.prefix(Component.text("[GOLD] ").decorate(TextDecoration.BOLD));
        goldTeam.setAllowFriendlyFire(false);
        goldTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.FOR_OTHER_TEAMS);
        purpleTeam = scoreboard.registerNewTeam("Purple");
        purpleTeam.color(NamedTextColor.DARK_PURPLE);
        purpleTeam.prefix(Component.text("[PURPLE] ").decorate(TextDecoration.BOLD));
        purpleTeam.setAllowFriendlyFire(false);
        purpleTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.FOR_OTHER_TEAMS);

        ArrayList<Player> filteredPlayers = new ArrayList<Player>(players);
        for(Player player : players) {
            if(fixedGoldPlayers.contains(player)) {
                goldTeam.addEntry(player.getName());
                filteredPlayers.remove(player);
            } else if(fixedPurplePlayers.contains(player)) {
                purpleTeam.addEntry(player.getName());
                filteredPlayers.remove(player);
            }
        }
        Collections.shuffle(filteredPlayers);
        for(Player player : filteredPlayers) {
            if(purpleTeam.getSize() > goldTeam.getSize()) {
                goldTeam.addEntry(player.getName());
            } else if(goldTeam.getSize() > purpleTeam.getSize()) {
                purpleTeam.addEntry(player.getName());
            } else {
                goldTeam.addEntry(player.getName());
            }
        }
    }

    public void establishArena() {
        Material[] materials = new Material[300];
        Material[] colony = new Material[3];
        Arrays.fill(colony, 0, 2, Material.OBSIDIAN);
        colony[2] = Material.CRYING_OBSIDIAN;
        Material[] iron = new Material[400];
        iron[398] = Material.STRIPPED_JUNGLE_LOG;
        iron[399] = Material.IRON_ORE;
        Material[] diamond = new Material[800];
        diamond[799] = Material.DIAMOND_ORE;
        diamond[798] = Material.DIAMOND_ORE;
        diamond[797] = Material.DIAMOND_ORE;
        diamond[796] = Material.STRIPPED_JUNGLE_LOG;
        Material[] netherite = new Material[400];
        netherite[398] = Material.STRIPPED_JUNGLE_LOG;
        netherite[399] = Material.ANCIENT_DEBRIS;
        Material[] air = {Material.AIR};
        Material[] glass = {Material.GLASS};
        Material[] dirt = {Material.DIRT, Material.ROOTED_DIRT, Material.COARSE_DIRT};
        switch(materialLevel) {
            case 0:
                Arrays.fill(materials, 0, 99, Material.COARSE_DIRT);
                Arrays.fill(materials, 99, 198, Material.ROOTED_DIRT);
                Arrays.fill(materials, 198, 297, Material.DIRT);
                Arrays.fill(materials, 297, 299, Material.JUNGLE_PLANKS);
                materials[299] = Material.STONE;
                break;
            case 1:
                Arrays.fill(materials, 0, 96, Material.COARSE_DIRT);
                Arrays.fill(materials, 96, 192, Material.ROOTED_DIRT);
                Arrays.fill(materials, 192, 288, Material.DIRT);
                Arrays.fill(materials, 288, 294, Material.JUNGLE_PLANKS); //6
                Arrays.fill(materials, 294, 298, Material.STONE); //8
                materials[298] = Material.IRON_ORE;
                materials[299] = Material.GOLD_ORE;
                break;
            case 2:
                Arrays.fill(materials, 0, 95, Material.COARSE_DIRT);
                Arrays.fill(materials, 95, 190, Material.ROOTED_DIRT);
                Arrays.fill(materials, 190, 285, Material.DIRT);
                Arrays.fill(materials, 285, 293, Material.JUNGLE_PLANKS);
                Arrays.fill(materials, 293, 298, Material.STONE);
                materials[298] = Material.IRON_ORE;
                materials[299] = Material.GOLD_ORE;
                break;
            case 3:
                Arrays.fill(materials, 0, 92, Material.COARSE_DIRT);
                Arrays.fill(materials, 92, 184, Material.ROOTED_DIRT);
                Arrays.fill(materials, 184, 276, Material.DIRT);
                Arrays.fill(materials, 276, 286, Material.JUNGLE_PLANKS);
                Arrays.fill(materials, 286, 294, Material.STONE);
                Arrays.fill(materials, 294, 297, Material.IRON_ORE);
                Arrays.fill(materials, 297, 299, Material.GOLD_ORE);
                materials[299] = Material.DIAMOND_ORE;
                break;
        }

        fillBlocks(-71, -13, -23, 23, 13, 23, materials);
        fillBlocks(4, -5, -5, 14, 5, 5, colony);
        fillBlocks(-52, -5, -5, -62, 5, 5, colony);
        fillBlocks(8, -5, -1, 10, 5, 1, dirt);
        fillBlocks(8, -1, -5, 10, 1, 5, dirt);
        fillBlocks(14, -1, -1, 4, 1, 1, dirt);
        fillBlocks(-56, 5, -1, -58, -5, 1, dirt);
        fillBlocks(-58, -1, -5, -56, 1, 5, dirt);
        fillBlocks(-52, -1, -1, -62, 1, 1, dirt);
        fillBlocks(5, -4, -4, 13, 4, 4, air);
        fillBlocks(-61, -4, -4, -53, 4, 4, air);
        fillBlocks(-55, -2, -2, -59, 2, 2, glass);
        fillBlocks(-58, 1, 1, -56, -1, -1, air);
        fillBlocks(7, -2, -2, 11, 2, 2, glass);
        fillBlocks(8, -1, -1, 10, 1, 1, air);

        World world = Bukkit.getWorld("world");
        if(world != null) {
            Block GoldTeamRespawnBlock = world.getBlockAt(13, -5, 0);
            Block PurpleTeamRespawnBlock = world.getBlockAt(-61, -5, 0);
            GoldTeamRespawnBlock.setType(Material.BEDROCK);
            PurpleTeamRespawnBlock.setType(Material.BEDROCK);
        }

        switch(materialLevel) {
            case 0:
                fillBlocks(-31, -13, -23, -17, 13, 23, iron);
                break;
            case 1:
                fillBlocks(-31, -13, -23, -17, 13, 23, diamond);
                break;
            case 2:
                fillBlocks(-31, -13, -23, -17, 13, 23, netherite);
        }
        if(activeBarrier) {
            fillBlocks(-23, -13, -23, -25, 13, 23, colony);
        }
    }

    public void spawnQueens() {
        ArrayList<MerchantRecipe> trades = new ArrayList<MerchantRecipe>();
        trades.add(createAppleTrade());
        trades.add(createWoodTrade());
        trades.add(createStoneTrade());
        trades.add(createIronTrade());
        trades.add(createGoldTrade());
        if(materialLevel == 2) {
            trades.add(createUpgradeTrade());
        }

        Location goldQueenSpawnLocation = new Location(Bukkit.getWorld("world"), 9.5, 0.0, 0.5);
        Villager goldQueen = (Villager) goldQueenSpawnLocation.getWorld().spawnEntity(goldQueenSpawnLocation, EntityType.VILLAGER);
        goldQueen.setGravity(false);
        goldQueen.setAI(false);
        Objects.requireNonNull(goldQueen.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(queenHealth);
        goldQueen.setHealth(queenHealth);
        goldQueen.customName(Component.text("QUEEN").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED));
        goldQueen.setCustomNameVisible(true);
        goldQueen.setProfession(Villager.Profession.CLERIC);
        goldQueen.setVillagerType(Villager.Type.JUNGLE);
        goldQueen.setVillagerLevel(5);
        goldQueen.setMetadata("goldQueen", new FixedMetadataValue(plugin, goldQueen));
        goldQueen.setRecipes(trades);

        Location purpleQueenSpawnLocation = new Location(Bukkit.getWorld("world"), -56.5, 0.0, 0.5);
        Villager purpleQueen = (Villager) purpleQueenSpawnLocation.getWorld().spawnEntity(purpleQueenSpawnLocation, EntityType.VILLAGER);
        purpleQueen.setGravity(false);
        purpleQueen.setAI(false);
        Objects.requireNonNull(purpleQueen.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(queenHealth);
        purpleQueen.setHealth(queenHealth);
        purpleQueen.customName(Component.text("QUEEN").color(NamedTextColor.DARK_PURPLE).decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED));
        purpleQueen.setCustomNameVisible(true);
        purpleQueen.setProfession(Villager.Profession.CLERIC);
        purpleQueen.setVillagerType(Villager.Type.JUNGLE);
        purpleQueen.setVillagerLevel(5);
        purpleQueen.setMetadata("purpleQueen", new FixedMetadataValue(plugin, purpleQueen));
        purpleQueen.setRecipes(trades);
    }

    public MerchantRecipe createAppleTrade() {
        ItemStack apple = new ItemStack(Material.APPLE);

        ItemStack dirtRequirement = new ItemStack(Material.DIRT, 15);
        MerchantRecipe leafRecipe = new MerchantRecipe(apple, Integer.MAX_VALUE);
        leafRecipe.addIngredient(dirtRequirement);

        leafRecipe.setExperienceReward(true);

        return leafRecipe;
    }

    public MerchantRecipe createUpgradeTrade() {
        ItemStack netheriteUpgrade = new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE);

        MerchantRecipe upgradeRecipe = new MerchantRecipe(netheriteUpgrade, Integer.MAX_VALUE);
        upgradeRecipe.addIngredient(new ItemStack(Material.IRON_INGOT));

        return upgradeRecipe;
    }

    public MerchantRecipe createGoldTrade() {
        ItemStack gold = new ItemStack(Material.GOLD_INGOT, 1);

        MerchantRecipe goldRecipe = new MerchantRecipe(gold, Integer.MAX_VALUE);
        goldRecipe.addIngredient(new ItemStack(Material.IRON_INGOT, 2));

        return goldRecipe;
    }

    public MerchantRecipe createIronTrade() {
        ItemStack iron = new ItemStack(Material.IRON_INGOT, 1);

        MerchantRecipe ironRecipe = new MerchantRecipe(iron, Integer.MAX_VALUE);
        ironRecipe.addIngredient(new ItemStack(Material.GOLD_INGOT, 2));

        return ironRecipe;
    }

    public MerchantRecipe createWoodTrade() {
        ItemStack wood = new ItemStack(Material.JUNGLE_PLANKS, 1);

        MerchantRecipe woodRecipe = new MerchantRecipe(wood, Integer.MAX_VALUE);
        woodRecipe.addIngredient(new ItemStack(Material.COBBLESTONE, 2));

        return woodRecipe;
    }

    public MerchantRecipe createStoneTrade() {
        ItemStack stone = new ItemStack(Material.COBBLESTONE, 1);

        MerchantRecipe stoneRecipe = new MerchantRecipe(stone, Integer.MAX_VALUE);
        stoneRecipe.addIngredient(new ItemStack(Material.JUNGLE_PLANKS, 2));

        return stoneRecipe;
    }

    public void initializeGame() {
        gameInProgress = true;
        timedIntroduction = 13;
        timerGUI = BossBar.bossBar(Component.text("TIME LEFT").decorate(TextDecoration.BOLD), 1.0f, BossBar.Color.RED, BossBar.Overlay.NOTCHED_12);
        establishArena();
        establishTeams();
        new BukkitRunnable() {
            @Override
            public void run() {
                if(timedIntroduction <= -1) {
                    cancel();
                }
                Material[] air = {Material.AIR};
                for(String entry : goldTeam.getEntries()) {
                    Player player = Bukkit.getPlayer(entry);
                    if(player != null && player.isOnline()) {
                        switch(timedIntroduction) {
                            case 13:
                                player.teleport(new Location(Bukkit.getWorld("world"), 9.0, 0.0, 0.0));
                                player.setHealth(20.0);
                                player.setFoodLevel(20);
                                player.setGameMode(GameMode.SURVIVAL);
                                player.sendMessage(Component.text("[ANTWAR] You joined the GOLD team!").decorate(TextDecoration.BOLD));
                                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, true, false));
                                player.getInventory().clear();
                                player.getInventory().setArmorContents(null);
                                break;
                            case 10:
                                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.1f);
                                player.showTitle(Title.title(Component.text("ANTWAR").color(TextColor.color(168, 66, 45)).decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("Defeat the opposing colonies queen!"), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                                break;
                            case 5:
                                player.showTitle(Title.title(Component.text(">>>>> 5 <<<<<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 4:
                                player.showTitle(Title.title(Component.text(">>>> 4 <<<<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 3:
                                player.showTitle(Title.title(Component.text(">>> 3 <<<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 2:
                                player.showTitle(Title.title(Component.text(">> 2 <<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 1:
                                player.showTitle(Title.title(Component.text("> 1 <").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 0:
                                player.showTitle(Title.title(Component.text("GO!").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 2.0f);
                                player.sendMessage(Component.text("[ANTWAR] For how to play, use /tutorial").decorate(TextDecoration.BOLD));
                                if(activeTimer) {
                                    player.showBossBar(timerGUI);
                                }
                                fillBlocks(7, -2, -2, 11, 2, 2, air);
                                break;
                        }
                    }
                }
                for(String entry : purpleTeam.getEntries()) {
                    Player player = Bukkit.getPlayer(entry);
                    if(player != null && player.isOnline()) {
                        switch(timedIntroduction) {
                            case 13:
                                player.teleport(new Location(Bukkit.getWorld("world"), -57.0, 0.0, 0.0));
                                player.setGameMode(GameMode.SURVIVAL);
                                player.setHealth(20.0);
                                player.setFoodLevel(20);
                                player.sendMessage(Component.text("[ANTWAR] You joined the PURPLE team!").decorate(TextDecoration.BOLD));
                                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, true, false));
                                player.getInventory().clear();
                                player.getInventory().setArmorContents(null);
                                break;
                            case 10:
                                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.1f);
                                player.showTitle(Title.title(Component.text("ANTWAR").color(TextColor.color(168, 66, 45)).decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("Defeat the opposing colonies queen!"), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                                break;
                            case 5:
                                player.showTitle(Title.title(Component.text(">>>>> 5 <<<<<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 4:
                                player.showTitle(Title.title(Component.text(">>>> 4 <<<<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 3:
                                player.showTitle(Title.title(Component.text(">>> 3 <<<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 2:
                                player.showTitle(Title.title(Component.text(">> 2 <<").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 1:
                                player.showTitle(Title.title(Component.text("> 1 <").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                                break;
                            case 0:
                                player.showTitle(Title.title(Component.text("GO!").decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 2.0f);
                                player.sendMessage(Component.text("[ANTWAR] For how to play, use /tutorial").decorate(TextDecoration.BOLD));
                                if(activeTimer) {
                                    player.showBossBar(timerGUI);
                                }
                                fillBlocks(-55, -2, -2, -59, 2, 2, air);
                                spawnQueens();
                                if(activeTimer) {
                                    gameLoop();
                                }
                                break;
                        }
                    }
                }
                timedIntroduction--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public void gameLoop() {
        remainingTime = totalTime;
        gameLoop = new BukkitRunnable() {
            @Override
            public void run() {
                if(remainingTime <= 0) {
                    tieGame();
                }
                timerGUI.progress((float) remainingTime / totalTime);
                remainingTime--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public void goldWin() {
        for(String entry : goldTeam.getEntries()) {
            Player player = Bukkit.getPlayer(entry);
            if (player != null && player.isOnline()) {
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 0.6f, 1.5f);
                player.showTitle(Title.title(Component.text("GAME OVER").decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("The GOLD colony has won!").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                player.setGameMode(GameMode.SPECTATOR);
                if(activeTimer) {
                    player.hideBossBar(timerGUI);
                }
            }
        }
        for(String entry : purpleTeam.getEntries()) {
            Player player = Bukkit.getPlayer(entry);
            if (player != null && player.isOnline()) {
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 0.6f, 1.5f);
                player.showTitle(Title.title(Component.text("GAME OVER").decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("The GOLD colony has won!").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                player.setGameMode(GameMode.SPECTATOR);
                if(activeTimer) {
                    player.hideBossBar(timerGUI);
                }
            }
        }
        stopGame();
    }

    public void purpleWin() {
        for(String entry : goldTeam.getEntries()) {
            Player player = Bukkit.getPlayer(entry);
            if (player != null && player.isOnline()) {
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 0.6f, 1.5f);
                player.showTitle(Title.title(Component.text("GAME OVER").decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("The PURPLE colony has won!").color(NamedTextColor.DARK_PURPLE).decorate(TextDecoration.BOLD), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                player.setGameMode(GameMode.SPECTATOR);
                if(activeTimer) {
                    player.hideBossBar(timerGUI);
                }
            }
        }
        for(String entry : purpleTeam.getEntries()) {
            Player player = Bukkit.getPlayer(entry);
            if (player != null && player.isOnline()) {
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 0.6f, 1.5f);
                player.showTitle(Title.title(Component.text("GAME OVER").decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("The PURPLE colony has won!").color(NamedTextColor.DARK_PURPLE).decorate(TextDecoration.BOLD), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                player.setGameMode(GameMode.SPECTATOR);
                if(activeTimer) {
                    player.hideBossBar(timerGUI);
                }
            }
        }
        stopGame();
    }

    public void tieGame() {
        for(String entry : goldTeam.getEntries()) {
            Player player = Bukkit.getPlayer(entry);
            if (player != null && player.isOnline()) {
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 0.6f, 1.5f);
                player.showTitle(Title.title(Component.text("GAME OVER").decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("The game was a tie!").decorate(TextDecoration.BOLD), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                player.setGameMode(GameMode.SPECTATOR);
                if(activeTimer) {
                    player.hideBossBar(timerGUI);
                }
            }
        }
        for(String entry : purpleTeam.getEntries()) {
            Player player = Bukkit.getPlayer(entry);
            if (player != null && player.isOnline()) {
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 0.6f, 1.5f);
                player.showTitle(Title.title(Component.text("GAME OVER").decorate(TextDecoration.BOLD, TextDecoration.UNDERLINED), Component.text("The game was a tie!").decorate(TextDecoration.BOLD), Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                player.setGameMode(GameMode.SPECTATOR);
                if(activeTimer) {
                    player.hideBossBar(timerGUI);
                }
            }
        }
        stopGame();
    }

    public void stopGame() {
        gameInProgress = false;
        gameLoop.cancel();
        if(scoreboard.getTeam("Gold") != null) {
            Objects.requireNonNull(scoreboard.getTeam("Gold")).unregister();
        }
        if(scoreboard.getTeam("Purple") != null) {
            Objects.requireNonNull(scoreboard.getTeam("Purple")).unregister();
        }
        players.clear();
        fixedGoldPlayers.clear();
        fixedPurplePlayers.clear();
        for(World world : Bukkit.getWorlds()) {
            for(Villager villager : world.getEntitiesByClass(Villager.class)) {
                villager.remove();
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if(gameInProgress) {
            Player player = event.getPlayer();
            Block block = event.getBlock();
            if(block.getType() == Material.ROOTED_DIRT || block.getType() == Material.COARSE_DIRT) {
                event.setDropItems(false);
                block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.DIRT));
            } else if(block.getType() == Material.ANCIENT_DEBRIS) {
                event.setDropItems(false);
                block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.NETHERITE_SCRAP, 2));
            } else if(block.getType() == Material.GLASS) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if(gameInProgress) {
            Player player = event.getPlayer();
            Location location = event.getBlockPlaced().getLocation();
            if(location.equals(new Location(Bukkit.getWorld("world"), -61, -4, 0)) || location.equals(new Location(Bukkit.getWorld("world"), -61, -3, 0)) || location.equals(new Location(Bukkit.getWorld("world"), 13, -4, 0)) || location.equals(new Location(Bukkit.getWorld("world"), 13, -3, 0))) {
                event.setCancelled(true);
                player.sendMessage(Component.text("[ANTWAR] You can't obstruct player spawnpoints!").decorate(TextDecoration.BOLD));
            }
        }
    }

    @EventHandler
    public void onQueenPunch(EntityDamageByEntityEvent event) {
        if(gameInProgress) {
            if(!(event.getDamager() instanceof Player damager)) return;
            if(!(event.getEntity() instanceof Villager target)) return;
            if(goldTeam.getEntries().contains(damager.getName()) && target.hasMetadata("goldQueen")) {
                event.setCancelled(true);
                damager.sendMessage(Component.text("[ANTWAR] You can't damage your own queen!").decorate(TextDecoration.BOLD));
            } else if(purpleTeam.getEntries().contains(damager.getName()) && target.hasMetadata("purpleQueen")) {
                event.setCancelled(true);
                damager.sendMessage(Component.text("[ANTWAR] You can't damage your own queen!").decorate(TextDecoration.BOLD));
            }
        }
    }

    @EventHandler
    public void onQueenDeath(EntityDeathEvent event) {
        if(gameInProgress) {
            if(!(event.getEntity() instanceof Villager queen)) return;
            if(queen.hasMetadata("purpleQueen")) {
                goldWin();
            } else if(queen.hasMetadata("goldQueen")) {
                purpleWin();
            }
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Player player = event.getPlayer();
                if(gameInProgress) {
                    if(goldTeam.getEntries().contains(player.getName())) {
                        player.teleport(new Location(Bukkit.getWorld("world"), 13.5, -4, 0.5, 90, 0));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, true, false));
                    } else if(purpleTeam.getEntries().contains(player.getName())) {
                        player.teleport(new Location(Bukkit.getWorld("world"), -60.5, -4, 0.5, -90, 0));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, true, false));
                    } else {
                        player.teleport(new Location(Bukkit.getWorld("world"), -24, -10, -51, 0, -10));
                    }
                } else {
                    player.teleport(new Location(Bukkit.getWorld("world"), -23.5, -10, -50.5, 0, -10));
                }
            }
        }.runTaskLater(plugin, 1L);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Player player = event.getPlayer();
                if(gameInProgress && !goldTeam.getEntries().contains(player.getName()) && !purpleTeam.getEntries().contains(player.getName())) {
                    player.teleport(new Location(Bukkit.getWorld("world"), -23.5, -10, -50.5, 0, -10));
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                } else {
                    player.teleport(new Location(Bukkit.getWorld("world"), -23.5, -10, -50.5, 0, -10));
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                }
            }
        }.runTaskLater(plugin, 1L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if(gameInProgress) {
            Player quittingPlayer = event.getPlayer();

            boolean isGoldTeamOnline = false;
            for(String entry : goldTeam.getEntries()) {
                Player player = Bukkit.getPlayer(entry);
                if(player != null && player.isOnline() && !player.equals(quittingPlayer)) {
                    isGoldTeamOnline = true;
                    break;
                }
            }
            if(!isGoldTeamOnline) {
                purpleWin();
                return;
            }

            boolean isPurpleTeamOnline = false;
            for(String entry : purpleTeam.getEntries()) {
                Player player = Bukkit.getPlayer(entry);
                if(player != null && player.isOnline() && !player.equals(quittingPlayer)) {
                    isPurpleTeamOnline = true;
                    break;
                }
            }
            if(!isPurpleTeamOnline) {
                goldWin();
            }
        }
    }
}