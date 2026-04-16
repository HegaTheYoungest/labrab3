package me.saveliy.collector.listener;

import me.saveliy.collector.CollectorPlugin;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class KillListener implements Listener {

    private final CollectorPlugin plugin;

    public KillListener(CollectorPlugin plugin) {
        this.plugin = plugin;
    }

    private final Set<EntityType> trackedMobs = new HashSet<>() {{
        add(EntityType.COW);
        add(EntityType.PIG);
        add(EntityType.CHICKEN);
        add(EntityType.SHEEP);
        add(EntityType.HORSE);

        add(EntityType.ZOMBIE);
        add(EntityType.SKELETON);
        add(EntityType.CREEPER);
        add(EntityType.ENDERMAN);
        add(EntityType.ZOMBIE_VILLAGER);

        add(EntityType.IRON_GOLEM);
        add(EntityType.WITCH);

        add(EntityType.ZOMBIFIED_PIGLIN);
        add(EntityType.WITHER_SKELETON);
        add(EntityType.BLAZE);
        add(EntityType.GHAST);

        add(EntityType.WITHER);
        add(EntityType.ENDER_DRAGON);
    }};

    private void addTotal(Player player, String key) {
        int total = plugin.getPlayerProgress(player.getUniqueId(), key) + 1;
        plugin.setPlayerProgress(player.getUniqueId(), key, total);
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;

        Player player = event.getEntity().getKiller();
        UUID id = player.getUniqueId();
        EntityType type = event.getEntityType();

        if (trackedMobs.contains(type)) {
            int totalAll = plugin.getPlayerProgress(id, "stats.totalMobKills") + 1;
            plugin.setPlayerProgress(id, "stats.totalMobKills", totalAll);
        }

        // УРОВЕНЬ 1
        switch (type) {
            case COW -> {
                addTotal(player, "totals.level1.cows");

                int count = Math.min(plugin.getPlayerProgress(id, "level1.cows") + 1, 10);
                plugin.setPlayerProgress(id, "level1.cows", count);
                player.sendMessage("§aКоровы: " + count + "/10");

                if (count >= 10 && !plugin.getPlayerFlag(id, "level1.cowRewardGiven")) {
                    plugin.setPlayerFlag(id, "level1.cowRewardGiven", true);

                    plugin.spawnRewardChest(player,
                            new ItemStack(Material.LEATHER, 6),
                            new ItemStack(Material.MILK_BUCKET, 3),
                            new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                            new ItemStack(Material.WHEAT, 8)
                    );

                    player.sendMessage("§6Подзадание выполнено: 10 коров!");
                }
            }

            case PIG -> {
                addTotal(player, "totals.level1.pigs");

                int count = Math.min(plugin.getPlayerProgress(id, "level1.pigs") + 1, 10);
                plugin.setPlayerProgress(id, "level1.pigs", count);
                player.sendMessage("§aСвиньи: " + count + "/10");

                if (count >= 10 && !plugin.getPlayerFlag(id, "level1.pigRewardGiven")) {
                    plugin.setPlayerFlag(id, "level1.pigRewardGiven", true);

                    plugin.spawnRewardChest(player,
                            new ItemStack(Material.CARROT, 6),
                            new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                            new ItemStack(Material.STONE_HOE, 1)
                    );

                    player.sendMessage("§6Подзадание выполнено: 10 свиней!");
                }
            }

            case CHICKEN -> {
                addTotal(player, "totals.level1.chickens");

                int count = Math.min(plugin.getPlayerProgress(id, "level1.chickens") + 1, 15);
                plugin.setPlayerProgress(id, "level1.chickens", count);
                player.sendMessage("§aКурицы: " + count + "/15");

                if (count >= 15 && !plugin.getPlayerFlag(id, "level1.chickenRewardGiven")) {
                    plugin.setPlayerFlag(id, "level1.chickenRewardGiven", true);

                    plugin.spawnRewardChest(player,
                            new ItemStack(Material.FEATHER, 8),
                            new ItemStack(Material.WHEAT_SEEDS, 6),
                            new ItemStack(Material.EGG, 6),
                            new ItemStack(Material.EXPERIENCE_BOTTLE, 6)
                    );

                    player.sendMessage("§6Подзадание выполнено: 15 куриц!");
                }
            }

            case SHEEP -> {
                addTotal(player, "totals.level1.sheep");

                int count = Math.min(plugin.getPlayerProgress(id, "level1.sheep") + 1, 10);
                plugin.setPlayerProgress(id, "level1.sheep", count);
                player.sendMessage("§aОвцы: " + count + "/10");

                if (count >= 10 && !plugin.getPlayerFlag(id, "level1.sheepRewardGiven")) {
                    plugin.setPlayerFlag(id, "level1.sheepRewardGiven", true);

                    plugin.spawnRewardChest(player,
                            new ItemStack(Material.PINK_WOOL, 3),
                            new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                            new ItemStack(Material.WHEAT, 8)
                    );

                    player.sendMessage("§6Подзадание выполнено: 10 овец!");
                }
            }

            case HORSE -> {
                addTotal(player, "totals.level1.horses");

                int count = Math.min(plugin.getPlayerProgress(id, "level1.horses") + 1, 5);
                plugin.setPlayerProgress(id, "level1.horses", count);
                player.sendMessage("§aЛошади: " + count + "/5");

                if (count >= 5 && !plugin.getPlayerFlag(id, "level1.horseRewardGiven")) {
                    plugin.setPlayerFlag(id, "level1.horseRewardGiven", true);

                    plugin.spawnRewardChest(player,
                            new ItemStack(Material.SADDLE, 1),
                            new ItemStack(Material.APPLE, 6),
                            new ItemStack(Material.EXPERIENCE_BOTTLE, 6),
                            new ItemStack(Material.HAY_BLOCK, 3)
                    );

                    player.sendMessage("§6Подзадание выполнено: 5 лошадей!");
                }
            }
        }

        plugin.checkLevel1Reward(player, id);

        // УРОВЕНЬ 2
        if (plugin.getPlayerFlag(id, "level2.unlocked")) {
            switch (type) {
                case ZOMBIE -> {
                    addTotal(player, "totals.level2.zombies");

                    int count = Math.min(plugin.getPlayerProgress(id, "level2.zombies") + 1, 15);
                    plugin.setPlayerProgress(id, "level2.zombies", count);
                    player.sendMessage("§bЗомби: " + count + "/15");

                    if (count >= 15 && !plugin.getPlayerFlag(id, "level2.zombieRewardGiven")) {
                        plugin.setPlayerFlag(id, "level2.zombieRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.SHIELD, 1),
                                new ItemStack(Material.IRON_SWORD, 1),
                                new ItemStack(Material.IRON_AXE, 1),
                                new ItemStack(Material.IRON_CHESTPLATE, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );

                        player.sendMessage("§6Подзадание выполнено: 15 зомби!");
                    }
                }

                case SKELETON -> {
                    addTotal(player, "totals.level2.skeletons");

                    int count = Math.min(plugin.getPlayerProgress(id, "level2.skeletons") + 1, 15);
                    plugin.setPlayerProgress(id, "level2.skeletons", count);
                    player.sendMessage("§bСкелеты: " + count + "/15");

                    if (count >= 15 && !plugin.getPlayerFlag(id, "level2.skeletonRewardGiven")) {
                        plugin.setPlayerFlag(id, "level2.skeletonRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.BOW, 1),
                                new ItemStack(Material.ARROW, 32),
                                new ItemStack(Material.IRON_LEGGINGS, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );

                        player.sendMessage("§6Подзадание выполнено: 15 скелетов!");
                    }
                }

                case CREEPER -> {
                    addTotal(player, "totals.level2.creepers");

                    int count = Math.min(plugin.getPlayerProgress(id, "level2.creepers") + 1, 10);
                    plugin.setPlayerProgress(id, "level2.creepers", count);
                    player.sendMessage("§bКриперы: " + count + "/10");

                    if (count >= 10 && !plugin.getPlayerFlag(id, "level2.creeperRewardGiven")) {
                        plugin.setPlayerFlag(id, "level2.creeperRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.TNT, 3),
                                new ItemStack(Material.GUNPOWDER, 8),
                                new ItemStack(Material.GREEN_DYE, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );

                        player.sendMessage("§6Подзадание выполнено: 10 криперов!");
                    }
                }

                case ENDERMAN -> {
                    addTotal(player, "totals.level2.endermen");

                    int count = Math.min(plugin.getPlayerProgress(id, "level2.endermen") + 1, 5);
                    plugin.setPlayerProgress(id, "level2.endermen", count);
                    player.sendMessage("§bЭндермены: " + count + "/5");

                    if (count >= 5 && !plugin.getPlayerFlag(id, "level2.endermanRewardGiven")) {
                        plugin.setPlayerFlag(id, "level2.endermanRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.ENDER_EYE, 3),
                                new ItemStack(Material.ENDER_PEARL, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );

                        player.sendMessage("§6Подзадание выполнено: 5 эндерменов!");
                    }
                }

                case ZOMBIE_VILLAGER -> {
                    addTotal(player, "totals.level2.zombieVillagers");

                    int count = Math.min(plugin.getPlayerProgress(id, "level2.zombieVillagers") + 1, 10);
                    plugin.setPlayerProgress(id, "level2.zombieVillagers", count);
                    player.sendMessage("§bЗомби-жители: " + count + "/10");

                    if (count >= 10 && !plugin.getPlayerFlag(id, "level2.zombieVillagerRewardGiven")) {
                        plugin.setPlayerFlag(id, "level2.zombieVillagerRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.EMERALD, 12),
                                new ItemStack(Material.ANVIL, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 12)
                        );

                        player.sendMessage("§6Подзадание выполнено: 10 зомби-жителей!");
                    }
                }
            }
            plugin.checkLevel2Reward(player, id);
        }

        // УРОВЕНЬ 3
        if (plugin.getPlayerFlag(id, "level3.unlocked")) {
            switch (type) {
                case IRON_GOLEM -> {
                    addTotal(player, "totals.level3.ironGolems");

                    int count = Math.min(plugin.getPlayerProgress(id, "level3.ironGolems") + 1, 5);
                    plugin.setPlayerProgress(id, "level3.ironGolems", count);
                    player.sendMessage("§eЖелезные големы: " + count + "/5");

                    if (count >= 5 && !plugin.getPlayerFlag(id, "level3.ironGolemRewardGiven")) {
                        plugin.setPlayerFlag(id, "level3.ironGolemRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.RED_DYE, 5),
                                new ItemStack(Material.PUMPKIN_SEEDS, 12),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 15),
                                new ItemStack(Material.GOLDEN_CARROT, 10)
                        );

                        player.sendMessage("§6Подзадание выполнено: 5 железных големов!");
                    }
                }

                case WITCH -> {
                    addTotal(player, "totals.level3.witches");

                    int count = Math.min(plugin.getPlayerProgress(id, "level3.witches") + 1, 3);
                    plugin.setPlayerProgress(id, "level3.witches", count);
                    player.sendMessage("§eВедьмы: " + count + "/3");

                    if (count >= 3 && !plugin.getPlayerFlag(id, "level3.witchRewardGiven")) {
                        plugin.setPlayerFlag(id, "level3.witchRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 15),
                                new ItemStack(Material.MILK_BUCKET, 3),
                                new ItemStack(Material.DIAMOND_LEGGINGS, 1)
                        );

                        player.sendMessage("§6Подзадание выполнено: 3 ведьмы!");
                    }
                }

                case ZOMBIE -> {
                    addTotal(player, "totals.level3.zombies");

                    int count = Math.min(plugin.getPlayerProgress(id, "level3.zombies") + 1, 100);
                    plugin.setPlayerProgress(id, "level3.zombies", count);
                    player.sendMessage("§eЗомби: " + count + "/100");

                    if (count >= 100 && !plugin.getPlayerFlag(id, "level3.zombieRewardGiven")) {
                        plugin.setPlayerFlag(id, "level3.zombieRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.EMERALD, 32),
                                new ItemStack(Material.GOLD_BLOCK, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 15)
                        );

                        player.sendMessage("§6Подзадание выполнено: 100 зомби!");
                    }
                }
            }
            plugin.checkLevel3Reward(player, id);
        }

        // УРОВЕНЬ 4
        if (plugin.getPlayerFlag(id, "level4.unlocked")) {
            switch (type) {
                case ZOMBIFIED_PIGLIN -> {
                    addTotal(player, "totals.level4.zombifiedPiglins");

                    int count = Math.min(plugin.getPlayerProgress(id, "level4.zombifiedPiglins") + 1, 10);
                    plugin.setPlayerProgress(id, "level4.zombifiedPiglins", count);
                    player.sendMessage("§6Зомбифицированные пиглины: " + count + "/10");

                    if (count >= 10 && !plugin.getPlayerFlag(id, "level4.zombifiedPiglinRewardGiven")) {
                        plugin.setPlayerFlag(id, "level4.zombifiedPiglinRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.GOLD_NUGGET, 64),
                                new ItemStack(Material.GOLDEN_APPLE, 3),
                                new ItemStack(Material.GOLDEN_HELMET, 1),
                                new ItemStack(Material.GOLDEN_CHESTPLATE, 1),
                                new ItemStack(Material.GOLDEN_LEGGINGS, 1),
                                new ItemStack(Material.DIAMOND_HOE, 1),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17)
                        );

                        player.sendMessage("§6Подзадание выполнено: 10 пиглинов!");
                    }
                }

                case WITHER_SKELETON -> {
                    addTotal(player, "totals.level4.witherSkeletons");

                    int count = Math.min(plugin.getPlayerProgress(id, "level4.witherSkeletons") + 1, 9);
                    plugin.setPlayerProgress(id, "level4.witherSkeletons", count);
                    player.sendMessage("§6Скелеты-иссушители: " + count + "/9");

                    if (count >= 9 && !plugin.getPlayerFlag(id, "level4.witherSkeletonRewardGiven")) {
                        plugin.setPlayerFlag(id, "level4.witherSkeletonRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.WITHER_SKELETON_SKULL, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17),
                                new ItemStack(Material.NETHERITE_SWORD, 1),
                                new ItemStack(Material.COAL_BLOCK, 6)
                        );

                        player.sendMessage("§6Подзадание выполнено: 9 скелетов-иссушителей!");
                    }
                }

                case BLAZE -> {
                    addTotal(player, "totals.level4.blazes");

                    int count = Math.min(plugin.getPlayerProgress(id, "level4.blazes") + 1, 12);
                    plugin.setPlayerProgress(id, "level4.blazes", count);
                    player.sendMessage("§6Ифриты: " + count + "/12");

                    if (count >= 12 && !plugin.getPlayerFlag(id, "level4.blazeRewardGiven")) {
                        plugin.setPlayerFlag(id, "level4.blazeRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.BLAZE_ROD, 6),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17),
                                new ItemStack(Material.NETHERITE_CHESTPLATE, 1),
                                new ItemStack(Material.LAVA_BUCKET, 1)
                        );

                        player.sendMessage("§6Подзадание выполнено: 12 ифритов!");
                    }
                }

                case GHAST -> {
                    addTotal(player, "totals.level4.ghasts");

                    int count = Math.min(plugin.getPlayerProgress(id, "level4.ghasts") + 1, 3);
                    plugin.setPlayerProgress(id, "level4.ghasts", count);
                    player.sendMessage("§6Гасты: " + count + "/3");

                    if (count >= 3 && !plugin.getPlayerFlag(id, "level4.ghastRewardGiven")) {
                        plugin.setPlayerFlag(id, "level4.ghastRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 17),
                                new ItemStack(Material.NETHERITE_HELMET, 1),
                                new ItemStack(Material.NETHERITE_LEGGINGS, 1)
                        );

                        player.sendMessage("§6Подзадание выполнено: 3 гаста!");
                    }
                }
            }
            plugin.checkLevel4Reward(player, id);
        }

        // УРОВЕНЬ 5
        if (plugin.getPlayerFlag(id, "level5.unlocked")) {
            switch (type) {
                case WITHER -> {
                    addTotal(player, "totals.level5.withers");

                    int count = Math.min(plugin.getPlayerProgress(id, "level5.withers") + 1, 1);
                    plugin.setPlayerProgress(id, "level5.withers", count);
                    player.sendMessage("§dИссушитель: " + count + "/1");

                    if (count >= 1 && !plugin.getPlayerFlag(id, "level5.witherRewardGiven")) {
                        plugin.setPlayerFlag(id, "level5.witherRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.ELYTRA, 1),
                                new ItemStack(Material.DIAMOND_BLOCK, 3),
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 19)
                        );

                        player.sendMessage("§6Подзадание выполнено: 1 иссушитель!");
                    }
                }

                case ENDER_DRAGON -> {
                    addTotal(player, "totals.level5.enderDragons");

                    int count = Math.min(plugin.getPlayerProgress(id, "level5.enderDragons") + 1, 1);
                    plugin.setPlayerProgress(id, "level5.enderDragons", count);
                    player.sendMessage("§dЭндер-дракон: " + count + "/1");

                    if (count >= 1 && !plugin.getPlayerFlag(id, "level5.dragonRewardGiven")) {
                        plugin.setPlayerFlag(id, "level5.dragonRewardGiven", true);

                        plugin.spawnRewardChest(player,
                                new ItemStack(Material.EXPERIENCE_BOTTLE, 64),
                                new ItemStack(Material.DRAGON_HEAD, 1),
                                new ItemStack(Material.DRAGON_EGG, 3)
                        );

                        player.sendMessage("§6Подзадание выполнено: 1 эндер-дракон!");
                    }
                }
            }
            plugin.checkLevel5Reward(player, id);
        }
    }
}