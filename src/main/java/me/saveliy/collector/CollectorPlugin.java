package me.saveliy.collector;

import me.saveliy.collector.listener.BookListener;
import me.saveliy.collector.listener.KillListener;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;

public final class CollectorPlugin extends JavaPlugin {

    private File playerDataFile;
    private FileConfiguration playerData;

    @Override
    public void onEnable() {
        getLogger().info("Collector включен!");

        createPlayerDataFile();

        getServer().getPluginManager().registerEvents(new BookListener(this), this);
        getServer().getPluginManager().registerEvents(new KillListener(this), this);
    }

    @Override
    public void onDisable() {
        savePlayerData();
        getLogger().info("Collector выключен!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("collector")) {
            player.getInventory().addItem(createCollectorBook());
            player.getInventory().addItem(createCommandsBook());
            player.sendMessage("§aТебе выданы книги коллекционера и команд!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("collectorreset")) {
            resetPlayerData(player.getUniqueId());
            player.sendMessage("§cВесь прогресс коллекционера сброшен!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("collectorskip")) {
            if (args.length == 0) {
                player.sendMessage("§cИспользуй: /collectorskip <уровень|all>");
                return true;
            }

            if (args[0].equalsIgnoreCase("all")) {
                skipAllLevels(player);
                player.sendMessage("§aВсе уровни пропущены!");
                return true;
            }

            int level;
            try {
                level = Integer.parseInt(args[0]);
            } catch (Exception e) {
                player.sendMessage("§cНеверный уровень!");
                return true;
            }

            if (level < 1 || level > 5) {
                player.sendMessage("§cТакого уровня нет!");
                return true;
            }

            skipLevel(player, level);
            return true;
        }

        if (command.getName().equalsIgnoreCase("collectorskipmob")) {
            if (args.length < 2) {
                player.sendMessage("§cИспользуй: /collectorskipmob <уровень> <моб>");
                return true;
            }

            int level;
            try {
                level = Integer.parseInt(args[0]);
            } catch (Exception e) {
                player.sendMessage("§cНеверный уровень!");
                return true;
            }

            if (level < 1 || level > 5) {
                player.sendMessage("§cТакого уровня нет!");
                return true;
            }

            String mob = normalizeMobName(args[1]);
            skipMob(player, level, mob);
            return true;
        }

        return false;
    }

    public ItemStack createCollectorBook() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();

        if (meta != null) {
            meta.setTitle("Коллекционер");
            meta.setAuthor("Система");
            meta.setDisplayName("§6Коллекционер");
            meta.addPage(
                    "§6Коллекционер\n\n" +
                            "§fЭто твоя книга заданий.\n\n" +
                            "§7Нажми ПКМ, чтобы открыть меню."
            );
            book.setItemMeta(meta);
        }

        return book;
    }

    public ItemStack createCommandsBook() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();

        if (meta != null) {
            meta.setTitle("Команды");
            meta.setAuthor("Система");
            meta.setDisplayName("§bКоманды Коллекционера");

            meta.addPage(
                    "§bКоманды\n\n" +
                            "§a/collector §7или §a/col\n" +
                            "§7Выдать 2 книги.\n\n" +
                            "§a/collectorreset §7или §a/cr\n" +
                            "§7Сбросить весь прогресс.\n\n" +
                            "§a/collectorskip <уровень> §7или §a/cs <уровень>\n" +
                            "§7Пропустить уровень.\n\n" +
                            "§a/collectorskip all §7или §a/cs all\n" +
                            "§7Пропустить все уровни."
            );

            meta.addPage(
                    "§bПропуск моба\n\n" +
                            "§a/collectorskipmob <уровень> <моб>\n" +
                            "§7или §a/csm <уровень> <моб>\n\n" +
                            "§7Примеры:\n" +
                            "§a/csm 1 cows\n" +
                            "§a/csm 2 zombies\n" +
                            "§a/csm 4 blazes\n" +
                            "§a/csm 5 dragon"
            );

            meta.addPage(
                    "§bМобы уровня 1\n\n" +
                            "§acows §7- коровы\n" +
                            "§apigs §7- свиньи\n" +
                            "§achickens §7- курицы\n" +
                            "§asheep §7- овцы\n" +
                            "§ahorses §7- лошади"
            );

            meta.addPage(
                    "§bМобы уровня 2\n\n" +
                            "§azombies §7- зомби\n" +
                            "§askeletons §7- скелеты\n" +
                            "§acreepers §7- криперы\n" +
                            "§aendermen §7- эндермены\n" +
                            "§azombievillagers §7- зомби-жители"
            );

            meta.addPage(
                    "§bМобы уровня 3\n\n" +
                            "§airongolems §7- железные големы\n" +
                            "§awitches §7- ведьмы\n" +
                            "§azombies §7- зомби\n\n" +
                            "§bМобы уровня 4\n\n" +
                            "§azombifiedpiglins §7- пиглины\n" +
                            "§awitherskeletons §7- визер-скелеты\n" +
                            "§ablazes §7- ифриты\n" +
                            "§aghasts §7- гасты"
            );

            meta.addPage(
                    "§bМобы уровня 5\n\n" +
                            "§awither §7- иссушитель\n" +
                            "§adragon §7- эндер-дракон\n\n" +
                            "§7Счётчик всех квестовых мобов\n" +
                            "§7показывается в меню уровней."
            );

            book.setItemMeta(meta);
        }

        return book;
    }

    public boolean isCollectorBook(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.WRITTEN_BOOK) return false;
        if (!item.hasItemMeta()) return false;
        if (item.getItemMeta() == null) return false;
        if (!item.getItemMeta().hasDisplayName()) return false;

        String name = item.getItemMeta().getDisplayName();
        return name.equals("§6Коллекционер") || name.equals("§bКоманды Коллекционера");
    }

    public boolean isMainCollectorBook(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.WRITTEN_BOOK) return false;
        if (!item.hasItemMeta()) return false;
        if (item.getItemMeta() == null) return false;
        if (!item.getItemMeta().hasDisplayName()) return false;

        return item.getItemMeta().getDisplayName().equals("§6Коллекционер");
    }

    public void openMainMenu(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 18, "§8Коллекционер");
        UUID id = player.getUniqueId();

        inventory.setItem(0, createMenuItem(Material.LIME_WOOL, "§aУровень 1"));

        boolean level2Unlocked = getPlayerFlag(id, "level2.unlocked");
        inventory.setItem(1, createMenuItem(level2Unlocked ? Material.LIME_WOOL : Material.GRAY_WOOL,
                level2Unlocked ? "§aУровень 2" : "§7Уровень 2"));

        boolean level3Unlocked = getPlayerFlag(id, "level3.unlocked");
        inventory.setItem(2, createMenuItem(level3Unlocked ? Material.LIME_WOOL : Material.GRAY_WOOL,
                level3Unlocked ? "§aУровень 3" : "§7Уровень 3"));

        boolean level4Unlocked = getPlayerFlag(id, "level4.unlocked");
        inventory.setItem(3, createMenuItem(level4Unlocked ? Material.LIME_WOOL : Material.GRAY_WOOL,
                level4Unlocked ? "§aУровень 4" : "§7Уровень 4"));

        boolean level5Unlocked = getPlayerFlag(id, "level5.unlocked");
        inventory.setItem(4, createMenuItem(level5Unlocked ? Material.LIME_WOOL : Material.GRAY_WOOL,
                level5Unlocked ? "§aУровень 5" : "§7Уровень 5"));

        int totalKills = getPlayerProgress(id, "stats.totalMobKills");
        inventory.setItem(13, createMenuItem(Material.NETHER_STAR, "§eВсего квестовых мобов: §f" + totalKills));

        player.openInventory(inventory);
    }

    public void openLevelMenu(Player player, int level) {
        Inventory inventory = Bukkit.createInventory(null, 27, "§8Уровень " + level);
        UUID id = player.getUniqueId();

        switch (level) {
            case 1 -> {
                inventory.setItem(10, createProgressItem(Material.COW_SPAWN_EGG, "§aКоровы", getPlayerProgress(id, "level1.cows"), 10, getPlayerProgress(id, "totals.level1.cows")));
                inventory.setItem(11, createProgressItem(Material.PIG_SPAWN_EGG, "§aСвиньи", getPlayerProgress(id, "level1.pigs"), 10, getPlayerProgress(id, "totals.level1.pigs")));
                inventory.setItem(12, createProgressItem(Material.CHICKEN_SPAWN_EGG, "§aКурицы", getPlayerProgress(id, "level1.chickens"), 15, getPlayerProgress(id, "totals.level1.chickens")));
                inventory.setItem(13, createProgressItem(Material.SHEEP_SPAWN_EGG, "§aОвцы", getPlayerProgress(id, "level1.sheep"), 10, getPlayerProgress(id, "totals.level1.sheep")));
                inventory.setItem(14, createProgressItem(Material.HORSE_SPAWN_EGG, "§aЛошади", getPlayerProgress(id, "level1.horses"), 5, getPlayerProgress(id, "totals.level1.horses")));
            }
            case 2 -> {
                inventory.setItem(10, createProgressItem(Material.ZOMBIE_SPAWN_EGG, "§bЗомби", getPlayerProgress(id, "level2.zombies"), 15, getPlayerProgress(id, "totals.level2.zombies")));
                inventory.setItem(11, createProgressItem(Material.SKELETON_SPAWN_EGG, "§bСкелеты", getPlayerProgress(id, "level2.skeletons"), 15, getPlayerProgress(id, "totals.level2.skeletons")));
                inventory.setItem(12, createProgressItem(Material.CREEPER_SPAWN_EGG, "§bКриперы", getPlayerProgress(id, "level2.creepers"), 10, getPlayerProgress(id, "totals.level2.creepers")));
                inventory.setItem(13, createProgressItem(Material.ENDERMAN_SPAWN_EGG, "§bЭндермены", getPlayerProgress(id, "level2.endermen"), 5, getPlayerProgress(id, "totals.level2.endermen")));
                inventory.setItem(14, createProgressItem(Material.ZOMBIE_VILLAGER_SPAWN_EGG, "§bЗомби-жители", getPlayerProgress(id, "level2.zombieVillagers"), 10, getPlayerProgress(id, "totals.level2.zombieVillagers")));
            }
            case 3 -> {
                inventory.setItem(10, createProgressItem(Material.IRON_GOLEM_SPAWN_EGG, "§eЖелезные големы", getPlayerProgress(id, "level3.ironGolems"), 5, getPlayerProgress(id, "totals.level3.ironGolems")));
                inventory.setItem(11, createProgressItem(Material.WITCH_SPAWN_EGG, "§eВедьмы", getPlayerProgress(id, "level3.witches"), 3, getPlayerProgress(id, "totals.level3.witches")));
                inventory.setItem(12, createProgressItem(Material.ZOMBIE_SPAWN_EGG, "§eЗомби", getPlayerProgress(id, "level3.zombies"), 100, getPlayerProgress(id, "totals.level3.zombies")));
            }
            case 4 -> {
                inventory.setItem(10, createProgressItem(Material.ZOMBIFIED_PIGLIN_SPAWN_EGG, "§6Зомбифицированные пиглины", getPlayerProgress(id, "level4.zombifiedPiglins"), 10, getPlayerProgress(id, "totals.level4.zombifiedPiglins")));
                inventory.setItem(11, createProgressItem(Material.WITHER_SKELETON_SPAWN_EGG, "§6Скелеты-иссушители", getPlayerProgress(id, "level4.witherSkeletons"), 9, getPlayerProgress(id, "totals.level4.witherSkeletons")));
                inventory.setItem(12, createProgressItem(Material.BLAZE_SPAWN_EGG, "§6Ифриты", getPlayerProgress(id, "level4.blazes"), 12, getPlayerProgress(id, "totals.level4.blazes")));
                inventory.setItem(13, createProgressItem(Material.GHAST_SPAWN_EGG, "§6Гасты", getPlayerProgress(id, "level4.ghasts"), 3, getPlayerProgress(id, "totals.level4.ghasts")));
            }
            case 5 -> {
                inventory.setItem(11, createProgressItem(Material.NETHER_STAR, "§dИссушитель", getPlayerProgress(id, "level5.withers"), 1, getPlayerProgress(id, "totals.level5.withers")));
                inventory.setItem(13, createProgressItem(Material.DRAGON_HEAD, "§dЭндер-дракон", getPlayerProgress(id, "level5.enderDragons"), 1, getPlayerProgress(id, "totals.level5.enderDragons")));
            }
        }

        inventory.setItem(22, createMenuItem(Material.ARROW, "§fНазад"));
        player.openInventory(inventory);
    }

    private ItemStack createMenuItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }

        return item;
    }

    private ItemStack createProgressItem(Material material, String name, int current, int required, int totalKilled) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name + " §7(" + current + "/" + required + ")");
            meta.setLore(Arrays.asList(
                    "§fНужно убить: §a" + required,
                    "§fУже убито всего: §e" + totalKilled
            ));
            item.setItemMeta(meta);
        }

        return item;
    }

    private String normalizeMobName(String mob) {
        return switch (mob.toLowerCase()) {
            case "cow", "коровы", "корова" -> "cows";
            case "pig", "свиньи", "свинья" -> "pigs";
            case "chicken", "курицы", "курица" -> "chickens";
            case "sheep", "овцы", "овца" -> "sheep";
            case "horse", "лошади", "лошадь" -> "horses";

            case "zombie", "зомби" -> "zombies";
            case "skeleton", "скелеты", "скелет" -> "skeletons";
            case "creeper", "криперы", "крипер" -> "creepers";
            case "enderman", "эндермены", "эндермен" -> "endermen";
            case "zombievillager", "зомбижители", "зомбижитель", "зомби-жители" -> "zombievillagers";

            case "irongolem", "големы", "голем", "железныйголем" -> "irongolems";
            case "witch", "ведьмы", "ведьма" -> "witches";

            case "zombifiedpiglin", "piglin", "пиглины", "пиглин" -> "zombifiedpiglins";
            case "witherskeleton", "визерскелеты", "визерскелет", "скелет-иссушитель" -> "witherskeletons";
            case "blaze", "ифриты", "ифрит" -> "blazes";
            case "ghast", "гасты", "гаст" -> "ghasts";

            case "wither", "иссушитель" -> "wither";
            case "dragon", "дракон", "эндердракон", "эндер-дракон" -> "dragon";

            default -> mob.toLowerCase();
        };
    }

    private void skipAllLevels(Player player) {
        for (int level = 1; level <= 5; level++) {
            skipLevel(player, level);
        }
    }

    private void skipLevel(Player player, int level) {
        switch (level) {
            case 1 -> {
                skipMob(player, 1, "cows");
                skipMob(player, 1, "pigs");
                skipMob(player, 1, "chickens");
                skipMob(player, 1, "sheep");
                skipMob(player, 1, "horses");
                checkLevel1Reward(player, player.getUniqueId());
            }
            case 2 -> {
                setPlayerFlag(player.getUniqueId(), "level2.unlocked", true);
                skipMob(player, 2, "zombies");
                skipMob(player, 2, "skeletons");
                skipMob(player, 2, "creepers");
                skipMob(player, 2, "endermen");
                skipMob(player, 2, "zombievillagers");
                checkLevel2Reward(player, player.getUniqueId());
            }
            case 3 -> {
                setPlayerFlag(player.getUniqueId(), "level3.unlocked", true);
                skipMob(player, 3, "irongolems");
                skipMob(player, 3, "witches");
                skipMob(player, 3, "zombies");
                checkLevel3Reward(player, player.getUniqueId());
            }
            case 4 -> {
                setPlayerFlag(player.getUniqueId(), "level4.unlocked", true);
                skipMob(player, 4, "zombifiedpiglins");
                skipMob(player, 4, "witherskeletons");
                skipMob(player, 4, "blazes");
                skipMob(player, 4, "ghasts");
                checkLevel4Reward(player, player.getUniqueId());
            }
            case 5 -> {
                setPlayerFlag(player.getUniqueId(), "level5.unlocked", true);
                skipMob(player, 5, "wither");
                skipMob(player, 5, "dragon");
                checkLevel5Reward(player, player.getUniqueId());
            }
        }

        player.sendMessage("§aУровень " + level + " пропущен!");
    }

    private void skipMob(Player player, int level, String mob) {
        UUID id = player.getUniqueId();

        switch (level) {
            case 1 -> {
                switch (mob) {
                    case "cows" -> {
                        if (getPlayerFlag(id, "level1.cowRewardGiven")) {
                            player.sendMessage("§eКоровы уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level1.cows", 10);
                        setPlayerFlag(id, "level1.cowRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.LEATHER, 6),
                                new ItemStack(Material.MILK_BUCKET, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                                new ItemStack(Material.WHEAT, 8)
                        );
                        player.sendMessage("§aПропущено: коровы.");
                    }
                    case "pigs" -> {
                        if (getPlayerFlag(id, "level1.pigRewardGiven")) {
                            player.sendMessage("§eСвиньи уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level1.pigs", 10);
                        setPlayerFlag(id, "level1.pigRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.CARROT, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                                new ItemStack(Material.STONE_HOE, 1)
                        );
                        player.sendMessage("§aПропущено: свиньи.");
                    }
                    case "chickens" -> {
                        if (getPlayerFlag(id, "level1.chickenRewardGiven")) {
                            player.sendMessage("§eКурицы уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level1.chickens", 15);
                        setPlayerFlag(id, "level1.chickenRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.FEATHER, 8),
                                new ItemStack(Material.WHEAT_SEEDS, 6),
                                new ItemStack(Material.EGG, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 6)
                        );
                        player.sendMessage("§aПропущено: курицы.");
                    }
                    case "sheep" -> {
                        if (getPlayerFlag(id, "level1.sheepRewardGiven")) {
                            player.sendMessage("§eОвцы уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level1.sheep", 10);
                        setPlayerFlag(id, "level1.sheepRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.PINK_WOOL, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                                new ItemStack(Material.WHEAT, 8)
                        );
                        player.sendMessage("§aПропущено: овцы.");
                    }
                    case "horses" -> {
                        if (getPlayerFlag(id, "level1.horseRewardGiven")) {
                            player.sendMessage("§eЛошади уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level1.horses", 5);
                        setPlayerFlag(id, "level1.horseRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.SADDLE, 1),
                                new ItemStack(Material.APPLE, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                                new ItemStack(Material.HAY_BLOCK, 3)
                        );
                        player.sendMessage("§aПропущено: лошади.");
                    }
                    default -> player.sendMessage("§cНеизвестный моб для 1 уровня.");
                }
                checkLevel1Reward(player, id);
            }

            case 2 -> {
                setPlayerFlag(id, "level2.unlocked", true);

                switch (mob) {
                    case "zombies" -> {
                        if (getPlayerFlag(id, "level2.zombieRewardGiven")) {
                            player.sendMessage("§eЗомби уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level2.zombies", 15);
                        setPlayerFlag(id, "level2.zombieRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.SHIELD, 1),
                                new ItemStack(Material.IRON_SWORD, 1),
                                new ItemStack(Material.IRON_AXE, 1),
                                new ItemStack(Material.IRON_CHESTPLATE, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );
                        player.sendMessage("§aПропущено: зомби.");
                    }
                    case "skeletons" -> {
                        if (getPlayerFlag(id, "level2.skeletonRewardGiven")) {
                            player.sendMessage("§eСкелеты уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level2.skeletons", 15);
                        setPlayerFlag(id, "level2.skeletonRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.BOW, 1),
                                new ItemStack(Material.ARROW, 32),
                                new ItemStack(Material.IRON_LEGGINGS, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );
                        player.sendMessage("§aПропущено: скелеты.");
                    }
                    case "creepers" -> {
                        if (getPlayerFlag(id, "level2.creeperRewardGiven")) {
                            player.sendMessage("§eКриперы уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level2.creepers", 10);
                        setPlayerFlag(id, "level2.creeperRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.TNT, 3),
                                new ItemStack(Material.GUNPOWDER, 8),
                                new ItemStack(Material.GREEN_DYE, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );
                        player.sendMessage("§aПропущено: криперы.");
                    }
                    case "endermen" -> {
                        if (getPlayerFlag(id, "level2.endermanRewardGiven")) {
                            player.sendMessage("§eЭндермены уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level2.endermen", 5);
                        setPlayerFlag(id, "level2.endermanRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.ENDER_EYE, 3),
                                new ItemStack(Material.ENDER_PEARL, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );
                        player.sendMessage("§aПропущено: эндермены.");
                    }
                    case "zombievillagers" -> {
                        if (getPlayerFlag(id, "level2.zombieVillagerRewardGiven")) {
                            player.sendMessage("§eЗомби-жители уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level2.zombieVillagers", 10);
                        setPlayerFlag(id, "level2.zombieVillagerRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.EMERALD, 12),
                                new ItemStack(Material.ANVIL, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );
                        player.sendMessage("§aПропущено: зомби-жители.");
                    }
                    default -> player.sendMessage("§cНеизвестный моб для 2 уровня.");
                }
                checkLevel2Reward(player, id);
            }

            case 3 -> {
                setPlayerFlag(id, "level3.unlocked", true);

                switch (mob) {
                    case "irongolems" -> {
                        if (getPlayerFlag(id, "level3.ironGolemRewardGiven")) {
                            player.sendMessage("§eЖелезные големы уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level3.ironGolems", 5);
                        setPlayerFlag(id, "level3.ironGolemRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.RED_DYE, 5),
                                new ItemStack(Material.PUMPKIN_SEEDS, 12),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 15),
                                new ItemStack(Material.GOLDEN_CARROT, 10)
                        );
                        player.sendMessage("§aПропущено: железные големы.");
                    }
                    case "witches" -> {
                        if (getPlayerFlag(id, "level3.witchRewardGiven")) {
                            player.sendMessage("§eВедьмы уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level3.witches", 3);
                        setPlayerFlag(id, "level3.witchRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 15),
                                new ItemStack(Material.MILK_BUCKET, 3),
                                new ItemStack(Material.DIAMOND_LEGGINGS, 1)
                        );
                        player.sendMessage("§aПропущено: ведьмы.");
                    }
                    case "zombies" -> {
                        if (getPlayerFlag(id, "level3.zombieRewardGiven")) {
                            player.sendMessage("§eЗомби уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level3.zombies", 100);
                        setPlayerFlag(id, "level3.zombieRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.EMERALD, 32),
                                new ItemStack(Material.GOLD_BLOCK, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 15)
                        );
                        player.sendMessage("§aПропущено: зомби.");
                    }
                    default -> player.sendMessage("§cНеизвестный моб для 3 уровня.");
                }
                checkLevel3Reward(player, id);
            }

            case 4 -> {
                setPlayerFlag(id, "level4.unlocked", true);

                switch (mob) {
                    case "zombifiedpiglins" -> {
                        if (getPlayerFlag(id, "level4.zombifiedPiglinRewardGiven")) {
                            player.sendMessage("§eЗомбифицированные пиглины уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level4.zombifiedPiglins", 10);
                        setPlayerFlag(id, "level4.zombifiedPiglinRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.GOLD_NUGGET, 64),
                                new ItemStack(Material.GOLDEN_APPLE, 3),
                                new ItemStack(Material.GOLDEN_HELMET, 1),
                                new ItemStack(Material.GOLDEN_CHESTPLATE, 1),
                                new ItemStack(Material.GOLDEN_LEGGINGS, 1),
                                new ItemStack(Material.DIAMOND_HOE, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17)
                        );
                        player.sendMessage("§aПропущено: зомбифицированные пиглины.");
                    }
                    case "witherskeletons" -> {
                        if (getPlayerFlag(id, "level4.witherSkeletonRewardGiven")) {
                            player.sendMessage("§eСкелеты-иссушители уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level4.witherSkeletons", 9);
                        setPlayerFlag(id, "level4.witherSkeletonRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.WITHER_SKELETON_SKULL, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17),
                                new ItemStack(Material.NETHERITE_SWORD, 1),
                                new ItemStack(Material.COAL_BLOCK, 6)
                        );
                        player.sendMessage("§aПропущено: скелеты-иссушители.");
                    }
                    case "blazes" -> {
                        if (getPlayerFlag(id, "level4.blazeRewardGiven")) {
                            player.sendMessage("§eИфриты уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level4.blazes", 12);
                        setPlayerFlag(id, "level4.blazeRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.BLAZE_ROD, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17),
                                new ItemStack(Material.NETHERITE_CHESTPLATE, 1),
                                new ItemStack(Material.LAVA_BUCKET, 1)
                        );
                        player.sendMessage("§aПропущено: ифриты.");
                    }
                    case "ghasts" -> {
                        if (getPlayerFlag(id, "level4.ghastRewardGiven")) {
                            player.sendMessage("§eГасты уже завершены.");
                            return;
                        }
                        setPlayerProgress(id, "level4.ghasts", 3);
                        setPlayerFlag(id, "level4.ghastRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17),
                                new ItemStack(Material.NETHERITE_HELMET, 1),
                                new ItemStack(Material.NETHERITE_LEGGINGS, 1)
                        );
                        player.sendMessage("§aПропущено: гасты.");
                    }
                    default -> player.sendMessage("§cНеизвестный моб для 4 уровня.");
                }
                checkLevel4Reward(player, id);
            }

            case 5 -> {
                setPlayerFlag(id, "level5.unlocked", true);

                switch (mob) {
                    case "wither" -> {
                        if (getPlayerFlag(id, "level5.witherRewardGiven")) {
                            player.sendMessage("§eИссушитель уже завершён.");
                            return;
                        }
                        setPlayerProgress(id, "level5.withers", 1);
                        setPlayerFlag(id, "level5.witherRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.ELYTRA, 1),
                                new ItemStack(Material.DIAMOND_BLOCK, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 19)
                        );
                        player.sendMessage("§aПропущено: иссушитель.");
                    }
                    case "dragon" -> {
                        if (getPlayerFlag(id, "level5.dragonRewardGiven")) {
                            player.sendMessage("§eЭндер-дракон уже завершён.");
                            return;
                        }
                        setPlayerProgress(id, "level5.enderDragons", 1);
                        setPlayerFlag(id, "level5.dragonRewardGiven", true);
                        spawnRewardChest(player,
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 64),
                                new ItemStack(Material.DRAGON_HEAD, 1),
                                new ItemStack(Material.DRAGON_EGG, 3)
                        );
                        player.sendMessage("§aПропущено: эндер-дракон.");
                    }
                    default -> player.sendMessage("§cНеизвестный моб для 5 уровня.");
                }
                checkLevel5Reward(player, id);
            }
        }
    }

    public void checkLevel1Reward(Player player, UUID id) {
        boolean cowsDone = getPlayerProgress(id, "level1.cows") >= 10;
        boolean pigsDone = getPlayerProgress(id, "level1.pigs") >= 10;
        boolean chickensDone = getPlayerProgress(id, "level1.chickens") >= 15;
        boolean sheepDone = getPlayerProgress(id, "level1.sheep") >= 10;
        boolean horsesDone = getPlayerProgress(id, "level1.horses") >= 5;

        if (cowsDone && pigsDone && chickensDone && sheepDone && horsesDone
                && !getPlayerFlag(id, "level1.levelRewardGiven")) {

            setPlayerFlag(id, "level1.levelRewardGiven", true);
            setPlayerFlag(id, "level2.unlocked", true);

            spawnRewardChest(player,
                    new ItemStack(Material.DIAMOND_HOE, 1),
                    new ItemStack(Material.DIAMOND_BLOCK, 1),
                    new ItemStack(Material.SHEARS, 1),
                    new ItemStack(Material.COOKED_BEEF, 10),
                    new ItemStack(Material.GOLDEN_APPLE, 3),
                    new ItemStack(Material.EXPERIENCE_BOTTLE, 16)
            );

            player.sendMessage("§bУровень 1 полностью пройден!");
            player.sendMessage("§aУровень 2 разблокирован!");
        }
    }

    public void checkLevel2Reward(Player player, UUID id) {
        boolean zombiesDone = getPlayerProgress(id, "level2.zombies") >= 15;
        boolean skeletonsDone = getPlayerProgress(id, "level2.skeletons") >= 15;
        boolean creepersDone = getPlayerProgress(id, "level2.creepers") >= 10;
        boolean endermenDone = getPlayerProgress(id, "level2.endermen") >= 5;
        boolean zombieVillagersDone = getPlayerProgress(id, "level2.zombieVillagers") >= 10;

        if (zombiesDone && skeletonsDone && creepersDone && endermenDone && zombieVillagersDone
                && !getPlayerFlag(id, "level2.levelRewardGiven")) {

            setPlayerFlag(id, "level2.levelRewardGiven", true);
            setPlayerFlag(id, "level3.unlocked", true);

            spawnRewardChest(player,
                    new ItemStack(Material.DIAMOND_SWORD, 1),
                    new ItemStack(Material.DIAMOND_AXE, 1),
                    new ItemStack(Material.DIAMOND_CHESTPLATE, 1),
                    new ItemStack(Material.ENCHANTING_TABLE, 1),
                    new ItemStack(Material.EXPERIENCE_BOTTLE, 22)
            );

            player.sendMessage("§bУровень 2 полностью пройден!");
            player.sendMessage("§aУровень 3 разблокирован!");
        }
    }

    public void checkLevel3Reward(Player player, UUID id) {
        boolean ironGolemsDone = getPlayerProgress(id, "level3.ironGolems") >= 5;
        boolean witchesDone = getPlayerProgress(id, "level3.witches") >= 3;
        boolean zombiesDone = getPlayerProgress(id, "level3.zombies") >= 100;

        if (ironGolemsDone && witchesDone && zombiesDone
                && !getPlayerFlag(id, "level3.levelRewardGiven")) {

            setPlayerFlag(id, "level3.levelRewardGiven", true);
            setPlayerFlag(id, "level4.unlocked", true);

            spawnRewardChest(player,
                    new ItemStack(Material.OBSIDIAN, 10),
                    new ItemStack(Material.FLINT_AND_STEEL, 1),
                    new ItemStack(Material.DIAMOND_LEGGINGS, 1),
                    new ItemStack(Material.DIAMOND_HELMET, 1),
                    new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 6),
                    new ItemStack(Material.EXPERIENCE_BOTTLE, 22)
            );

            player.sendMessage("§bУровень 3 полностью пройден!");
            player.sendMessage("§aУровень 4 разблокирован!");
        }
    }

    public void checkLevel4Reward(Player player, UUID id) {
        boolean piglinsDone = getPlayerProgress(id, "level4.zombifiedPiglins") >= 10;
        boolean withersDone = getPlayerProgress(id, "level4.witherSkeletons") >= 9;
        boolean blazesDone = getPlayerProgress(id, "level4.blazes") >= 12;
        boolean ghastsDone = getPlayerProgress(id, "level4.ghasts") >= 3;

        if (piglinsDone && withersDone && blazesDone && ghastsDone
                && !getPlayerFlag(id, "level4.levelRewardGiven")) {

            setPlayerFlag(id, "level4.levelRewardGiven", true);
            setPlayerFlag(id, "level5.unlocked", true);

            spawnRewardChest(player,
                    new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 12),
                    new ItemStack(Material.NETHERITE_LEGGINGS, 1),
                    new ItemStack(Material.EXPERIENCE_BOTTLE, 20),
                    new ItemStack(Material.BOOKSHELF, 22),
                    new ItemStack(Material.ENDER_EYE, 9),
                    new ItemStack(Material.LAPIS_LAZULI, 64)
            );

            player.sendMessage("§bУровень 4 полностью пройден!");
            player.sendMessage("§aУровень 5 разблокирован!");
        }
    }

    public void checkLevel5Reward(Player player, UUID id) {
        boolean witherDone = getPlayerProgress(id, "level5.withers") >= 1;
        boolean dragonDone = getPlayerProgress(id, "level5.enderDragons") >= 1;

        if (witherDone && dragonDone
                && !getPlayerFlag(id, "level5.levelRewardGiven")) {

            setPlayerFlag(id, "level5.levelRewardGiven", true);

            spawnRewardChest(player,
                    new ItemStack(Material.EXPERIENCE_BOTTLE, 64),
                    new ItemStack(Material.DIAMOND_BLOCK, 64),
                    new ItemStack(Material.IRON_BLOCK, 64),
                    new ItemStack(Material.NETHERITE_BLOCK, 64),
                    new ItemStack(Material.COAL_BLOCK, 64),
                    new ItemStack(Material.LAPIS_BLOCK, 64),
                    new ItemStack(Material.COPPER_BLOCK, 64),
                    new ItemStack(Material.REDSTONE_BLOCK, 64),
                    new ItemStack(Material.GOLD_BLOCK, 63)
            );

            player.sendMessage("§dФинальный уровень полностью пройден!");
        }
    }

    public void spawnRewardChest(Player player, ItemStack... items) {
        Location base = player.getLocation();

        Location[] positions = new Location[] {
                base.clone().add(1, 0, 0),
                base.clone().add(-1, 0, 0),
                base.clone().add(0, 0, 1),
                base.clone().add(0, 0, -1)
        };

        for (Location loc : positions) {
            if (loc.getBlock().getType() == Material.AIR) {
                loc.getBlock().setType(Material.CHEST);

                if (loc.getBlock().getState() instanceof Chest chest) {
                    for (ItemStack item : items) {
                        chest.getBlockInventory().addItem(item);
                    }
                    player.sendMessage("§6Рядом появился сундук с наградой!");
                    return;
                }
            }
        }

        for (ItemStack item : items) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }
        player.sendMessage("§cНе удалось поставить сундук, награда выброшена рядом.");
    }

    private void createPlayerDataFile() {
        playerDataFile = new File(getDataFolder(), "playerdata.yml");

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        if (!playerDataFile.exists()) {
            try {
                playerDataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        playerData = YamlConfiguration.loadConfiguration(playerDataFile);
    }

    public void savePlayerData() {
        try {
            playerData.save(playerDataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getPlayerProgress(UUID uuid, String key) {
        return playerData.getInt("players." + uuid + "." + key, 0);
    }

    public void setPlayerProgress(UUID uuid, String key, int value) {
        playerData.set("players." + uuid + "." + key, value);
        savePlayerData();
    }

    public boolean getPlayerFlag(UUID uuid, String key) {
        return playerData.getBoolean("players." + uuid + "." + key, false);
    }

    public void setPlayerFlag(UUID uuid, String key, boolean value) {
        playerData.set("players." + uuid + "." + key, value);
        savePlayerData();
    }

    public void resetPlayerData(UUID uuid) {
        playerData.set("players." + uuid, null);
        savePlayerData();
    }
}