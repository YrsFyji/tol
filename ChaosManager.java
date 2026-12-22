package com.tolerantcraft;

import com.tolerantcraft.entity.EcoActivistEntity;
import com.tolerantcraft.entity.HrInspectorEntity;
import com.tolerantcraft.entity.TwitterMobEntity;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.*;

public class ChaosManager {
    public static final String BODY_POS_CREEPER_TAG = "body_positive_creeper";
    private static final Map<UUID, PlayerState> STATES = new HashMap<>();

    private static final Block[] RAINBOW_WOOL = new Block[] {
        Blocks.RED_WOOL, Blocks.ORANGE_WOOL, Blocks.YELLOW_WOOL,
        Blocks.LIME_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.PURPLE_WOOL
    };

    public enum OrderType {
        NONE, PLANT_TREE, APOLOGIZE_BOW, YOGA_SQUATS, JUMP_FOR_EQUALITY,
        HUG_NATURE, MEDITATION, NO_VIOLENCE, RECYCLE_DROP
    }

    public static class PlayerState {
        public RegistryKey<World> lastDimension = null;
        public int playTicks = 0;
        public int forcedPhase = 0;
        public int lastAnnouncedPhase = 1;
        public int directorCooldown = 460; // Первое событие через 23 сек
        public Queue<EventDirector.ChaosEvent> eventBag = new LinkedList<>();

        public int carbonFootprint = 0; // 0..100
        public int cancelIndex = 0;     // 0..100

        public int orderCooldown = 950;
        public OrderType activeOrder = OrderType.NONE;
        public int orderTimer = 0;
        public int orderProgress = 0;
        public Vec3d meditationPos = Vec3d.ZERO;
        public boolean wasSneaking = false;
        public boolean wasOnGround = true;
        public int lastItemCount = -1;

        public int noMeatTicks = 0;
        public int safeBubbleTicks = 0;
        public int rainbowRoadTicks = 0;
        public int therapyTicks = 0;
        public int glitterDanceTicks = 0;
        public int scandalTicks = 0;
        public int scandalBowTicks = 0;

        // Энд-босс (100% безопасно без крашей)
        public int endDragonCooldown = 200;
        public BlockPos endBeaconPos = null;
        public int endBeaconFuse = 0;
    }

    public static PlayerState getState(ServerPlayerEntity player) {
        return STATES.computeIfAbsent(player.getUuid(), id -> new PlayerState());
    }

    public static void addCarbon(ServerPlayerEntity player, int delta) {
        PlayerState s = getState(player);
        s.carbonFootprint = Math.max(0, Math.min(100, s.carbonFootprint + delta));
    }

    public static void addCancel(ServerPlayerEntity player, int delta) {
        PlayerState s = getState(player);
        s.cancelIndex = Math.max(0, Math.min(100, s.cancelIndex + delta));
    }

    // Полная зачистка позиционных данных при переходе в Незер/Энд — исключает любые краши!
    public static void onDimensionChanged(ServerPlayerEntity player, ServerWorld newWorld) {
        PlayerState s = getState(player);
        s.lastDimension = newWorld.getRegistryKey();
        s.endBeaconPos = null;
        s.endBeaconFuse = 0;
        s.meditationPos = player.getPos();
        if (s.activeOrder == OrderType.PLANT_TREE || s.activeOrder == OrderType.HUG_NATURE) {
            s.activeOrder = OrderType.NONE;
        }
        if (newWorld.getRegistryKey() == World.END) {
            player.sendMessage(Text.literal("[ЭНД-ПРАЙД] Дракон перешёл в режим Инклюзивного Босса! Уворачивайся от радужных лучей и Отменятелей!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
        }
    }

    public static void recordApologyVideo(ServerPlayerEntity player) {
        PlayerState s = getState(player);
        ServerWorld sw = player.getServerWorld();
        s.cancelIndex = 0;
        s.scandalTicks = 0;
        player.removeStatusEffect(StatusEffects.WEAKNESS);
        player.removeStatusEffect(StatusEffects.GLOWING);
        player.removeStatusEffect(StatusEffects.MINING_FATIGUE);

        int dismissed = 0;
        for (TwitterMobEntity tm : sw.getEntitiesByType(ModEntities.CANCEL_MOB, player.getBoundingBox().expand(28.0), e -> true)) {
            sw.spawnParticles(ParticleTypes.HEART, tm.getX(), tm.getY() + 0.5, tm.getZ(), 5, 0.3, 0.3, 0.3, 0.03);
            tm.discard();
            dismissed++;
        }
        for (HrInspectorEntity hr : sw.getEntitiesByType(ModEntities.HR_INSPECTOR, player.getBoundingBox().expand(24.0), e -> true)) {
            hr.setTarget(null);
        }
        sw.spawnParticles(ParticleTypes.FALLING_WATER, player.getX(), player.getEyeY(), player.getZ(), 18, 0.4, 0.3, 0.4, 0.05);
        sw.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.3f);
        player.sendMessage(Text.literal("[ВИДЕО С ИЗВИНЕНИЯМИ] «Я был неправ...» — Отмена обнулена! Разогнано хейтеров: " + dismissed).formatted(Formatting.AQUA, Formatting.BOLD), false);
    }

    public static void resetCarbonWithCertificate(ServerPlayerEntity player) {
        PlayerState s = getState(player);
        ServerWorld sw = player.getServerWorld();
        s.carbonFootprint = 0;
        for (EcoActivistEntity eco : sw.getEntitiesByType(ModEntities.ECO_ACTIVIST, player.getBoundingBox().expand(24.0), e -> true)) {
            eco.setTarget(null);
            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, eco.getX(), eco.getY() + 1.5, eco.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
        }
        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.4f);
        player.sendMessage(Text.literal("[СЕРТИФИКАТ] Углеродный след официально обнулён до 0%! Активисты довольны.").formatted(Formatting.GREEN, Formatting.BOLD), false);
    }

    public static void triggerGlitterDance(ServerPlayerEntity player, ServerWorld sw) {
        getState(player).glitterDanceTicks = 160;
        sw.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.4f, 1.4f);
        player.sendMessage(Text.literal("[БЛЁСТКОМЁТ!] Все враги вокруг ослеплены глиттером и пустились в пляс на 8 сек!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
    }

    public static boolean isNearSafeSpace(ServerWorld world, BlockPos center) {
        for (int dx = -5; dx <= 5; dx += 2) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -5; dz <= 5; dz += 2) {
                    BlockPos p = center.add(dx, dy, dz);
                    if (world.isInBuildLimit(p) && world.isChunkLoaded(p) && world.getBlockState(p).isOf(ModBlocks.SAFE_SPACE_BLOCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static BlockPos findSafeSpawnPos(ServerWorld world, BlockPos origin, double radius) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = world.random.nextDouble() * Math.PI * 2;
            int x = origin.getX() + (int) Math.round(Math.cos(ang) * radius);
            int z = origin.getZ() + (int) Math.round(Math.sin(ang) * radius);
            if (!world.isChunkLoaded(new BlockPos(x, origin.getY(), z))) continue;

            if (world.getRegistryKey() == World.NETHER) {
                BlockPos cand = new BlockPos(x, origin.getY(), z);
                if (world.isInBuildLimit(cand) && world.isAir(cand) && world.isAir(cand.up())) return cand;
            } else {
                int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (topY > world.getBottomY() + 2 && topY < world.getTopY() - 3) {
                    return new BlockPos(x, topY, z);
                }
            }
        }
        return origin.add(2, 0, 2);
    }

    public static BlockPos findSafeChestPos(ServerWorld world, BlockPos origin) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int dx = (world.random.nextBoolean() ? 1 : -1) * (10 + world.random.nextInt(14));
            int dz = (world.random.nextBoolean() ? 1 : -1) * (10 + world.random.nextInt(14));
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            if (!world.isChunkLoaded(new BlockPos(x, origin.getY(), z))) continue;
            if (world.getRegistryKey() == World.NETHER) {
                BlockPos p = origin.add(dx / 3, 0, dz / 3);
                if (world.isInBuildLimit(p) && world.isAir(p)) return p;
            } else {
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y > world.getBottomY() + 3 && y < world.getTopY() - 3) {
                    return new BlockPos(x, y, z);
                }
            }
        }
        BlockPos fallback = origin.add(2, 0, 2);
        return (world.isInBuildLimit(fallback) && world.isChunkLoaded(fallback)) ? fallback : null;
    }

    public static <T extends Entity> void spawnCustomEntity(EntityType<T> type, ServerPlayerEntity player, ServerWorld world, double radius) {
        try {
            T entity = type.create(world);
            if (entity == null) return;
            BlockPos pos = findSafeSpawnPos(world, player.getBlockPos(), radius);
            double y = (type == ModEntities.CANCEL_MOB) ? player.getY() + 4.0 : pos.getY();
            entity.refreshPositionAndAngles(pos.getX() + 0.5, y, pos.getZ() + 0.5, world.random.nextFloat() * 360f, 0);
            world.spawnEntity(entity);
        } catch (Exception e) {
            TolerantCraftMod.LOGGER.error("Ошибка спавна сущности " + type, e);
        }
    }

    public static void onServerTick(MinecraftServer server) {
        // Копия списка игроков защищает от ConcurrentModificationException при телепортах/смерти/смене мира
        List<ServerPlayerEntity> players = new ArrayList<>(server.getPlayerManager().getPlayerList());
        for (ServerPlayerEntity player : players) {
            if (player == null || player.isRemoved() || !player.isAlive()) continue;
            if (player.isCreative() || player.isSpectator()) continue;

            try {
                ServerWorld world = player.getServerWorld();
                PlayerState state = getState(player);

                // Страховка на случай, если смена мира не прошла через колбэк
                if (state.lastDimension != world.getRegistryKey()) {
                    onDimensionChanged(player, world);
                }

                EventDirector.tickDirector(player, world, state);
                tickPassiveBlocksAndStats(player, world, state);
                tickActiveStatuses(player, world, state);
                tickBodyPositiveCreepers(player, world);
                tickOrders(player, world, state);
                tickSafeEndBoss(player, world, state);
            } catch (Exception e) {
                TolerantCraftMod.LOGGER.error("Безопасно перехвачена ошибка в тике TolerantCraft для " + player.getName().getString(), e);
            }
        }
    }

    private static void tickPassiveBlocksAndStats(ServerPlayerEntity player, ServerWorld world, PlayerState state) {
        // Каждые 5 сек: пассивная работа Солнечной панели рядом и мягкий спад карбона
        if (player.age % 100 == 0) {
            BlockPos origin = player.getBlockPos();
            boolean nearSolar = false;
            for (int dx = -6; dx <= 6 && !nearSolar; dx += 2) {
                for (int dz = -6; dz <= 6 && !nearSolar; dz += 2) {
                    for (int dy = -2; dy <= 2 && !nearSolar; dy++) {
                        BlockPos p = origin.add(dx, dy, dz);
                        if (world.isInBuildLimit(p) && world.isChunkLoaded(p) && world.getBlockState(p).isOf(ModBlocks.SOLAR_PANEL)) {
                            nearSolar = true;
                        }
                    }
                }
            }
            if (nearSolar && world.isDay()) {
                addCarbon(player, -4);
            }
            // Если углерод достиг 100% — эффект глобального потепления!
            if (state.carbonFootprint >= 100) {
                state.carbonFootprint = 75;
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 160, 1));
                spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 7.0);
                player.sendMessage(Text.literal("[ЭКО-КАТАСТРОФА!] Углеродный след 100%! На тебя выдвинулся эко-патруль!").formatted(Formatting.RED, Formatting.BOLD), false);
            }
        }

        // Информативный ActionBar-индикатор при высоких показателях (раз в 3 сек, не мешает важным сообщениям)
        if (player.age % 60 == 0 && (state.carbonFootprint >= 30 || state.cancelIndex >= 25) && state.activeOrder == OrderType.NONE) {
            player.sendMessage(
                Text.literal("[Эко-след: " + state.carbonFootprint + "% | Отмена: " + state.cancelIndex + "% | Фаза " + EventDirector.getPhase(player, state) + "]")
                    .formatted(state.carbonFootprint >= 70 || state.cancelIndex >= 50 ? Formatting.RED : Formatting.YELLOW),
                true
            );
        }
    }

    private static void tickActiveStatuses(ServerPlayerEntity player, ServerWorld world, PlayerState state) {
        if (state.noMeatTicks > 0) state.noMeatTicks--;
        if (state.therapyTicks > 0) {
            state.therapyTicks--;
            if (state.therapyTicks % 15 == 0) {
                world.spawnParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.8, player.getZ(), 3, 0.5, 0.3, 0.5, 0.02);
            }
        }

        if (state.safeBubbleTicks > 0) {
            state.safeBubbleTicks--;
            if (state.safeBubbleTicks % 10 == 0) {
                world.spawnParticles(new DustParticleEffect(new Vector3f(0.85f, 0.65f, 0.98f), 1.6f),
                    player.getX(), player.getY() + 1.0, player.getZ(), 10, 2.5, 1.0, 2.5, 0.02);
                for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(9.0),
                    m -> !(m instanceof EnderDragonEntity))) {
                    mob.setTarget(null);
                }
            }
        }

        if (state.glitterDanceTicks > 0) {
            state.glitterDanceTicks--;
            if (state.glitterDanceTicks % 10 == 0) {
                for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(13.0),
                    m -> !(m instanceof EnderDragonEntity))) {
                    mob.setTarget(null);
                    if (mob.isOnGround()) {
                        mob.setVelocity(mob.getVelocity().x, 0.52, mob.getVelocity().z);
                        mob.velocityModified = true;
                    }
                    world.spawnParticles(ParticleTypes.HEART, mob.getX(), mob.getY() + 1.7, mob.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
                }
            }
        }

        if (state.rainbowRoadTicks > 0) {
            state.rainbowRoadTicks--;
            if (state.rainbowRoadTicks % 4 == 0 && player.isOnGround()) {
                BlockPos below = player.getBlockPos().down();
                if (world.isInBuildLimit(below) && world.isChunkLoaded(below)) {
                    if (world.getBlockState(below).isOf(Blocks.GRASS_BLOCK) || world.getBlockState(below).isOf(Blocks.DIRT) || world.getBlockState(below).isOf(Blocks.STONE)) {
                        Block wool = RAINBOW_WOOL[(state.rainbowRoadTicks / 4) % RAINBOW_WOOL.length];
                        world.setBlockState(below, wool.getDefaultState());
                    }
                }
            }
        }

        if (state.scandalTicks > 0) {
            state.scandalTicks--;
            if (player.getPitch() >= 70.0f) {
                state.scandalBowTicks++;
                if (state.scandalBowTicks >= 50) {
                    state.scandalTicks = 0;
                    player.removeStatusEffect(StatusEffects.WEAKNESS);
                    player.removeStatusEffect(StatusEffects.GLOWING);
                    player.sendMessage(Text.literal("[ПОКАЯНИЕ ПРИНЯТО!] Твиттер простил твой пост 2014 года!").formatted(Formatting.GREEN, Formatting.BOLD), false);
                }
            }
        }
    }

    private static void tickBodyPositiveCreepers(ServerPlayerEntity player, ServerWorld world) {
        for (CreeperEntity c : world.getEntitiesByType(EntityType.CREEPER, player.getBoundingBox().expand(24.0),
            e -> e.getCommandTags().contains(BODY_POS_CREEPER_TAG))) {
            if (c.distanceTo(player) < 2.8f) {
                world.spawnParticles(ParticleTypes.HEART, c.getX(), c.getY() + 1.0, c.getZ(), 25, 1.5, 1.5, 1.5, 0.1);
                world.playSound(null, c.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE, SoundCategory.HOSTILE, 1.4f, 1.2f);
                player.addVelocity(0, 1.15, 0);
                player.velocityModified = true;
                player.sendMessage(Text.literal("[БОДИПОЗИТИВ!] Крипер лопнул облаком любви и подкинул тебя в стратосферу!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), true);
                c.discard();
            }
        }
    }

    // --- 8 ИНКЛЮЗИВНЫХ ПРИКАЗОВ ---
    private static void tickOrders(ServerPlayerEntity player, ServerWorld world, PlayerState state) {
        if (state.activeOrder == OrderType.NONE) {
            state.orderCooldown--;
            if (state.orderCooldown <= 0) {
                state.orderCooldown = 1300 + world.random.nextInt(650);
                issueOrder(player, world, state);
            }
            return;
        }

        state.orderTimer--;
        boolean done = false;

        switch (state.activeOrder) {
            case YOGA_SQUATS -> {
                if (player.isSneaking() && !state.wasSneaking) state.orderProgress++;
                if (state.orderProgress >= 8) done = true;
            }
            case JUMP_FOR_EQUALITY -> {
                if (!player.isOnGround() && state.wasOnGround && player.getVelocity().y > 0.1) state.orderProgress++;
                if (state.orderProgress >= 7) done = true;
            }
            case APOLOGIZE_BOW -> {
                if (player.getPitch() >= 72.0f) state.orderProgress++;
                if (state.orderProgress >= 55) done = true;
            }
            case MEDITATION -> {
                if (player.getPos().squaredDistanceTo(state.meditationPos) < 0.25) state.orderProgress++;
                else { state.orderProgress = 0; state.meditationPos = player.getPos(); }
                if (state.orderProgress >= 90) done = true; // 4.5 сек покоя
            }
            case NO_VIOLENCE -> {
                if (state.orderTimer <= 2) done = true; // выдержал таймер без драк!
            }
            case HUG_NATURE -> {
                BlockPos pos = player.getBlockPos();
                for (int dx = -2; dx <= 2 && !done; dx++) {
                    for (int dy = -1; dy <= 2 && !done; dy++) {
                        for (int dz = -2; dz <= 2 && !done; dz++) {
                            BlockPos p = pos.add(dx, dy, dz);
                            if (world.isInBuildLimit(p) && world.isChunkLoaded(p)) {
                                if (world.getBlockState(p).isIn(BlockTags.LEAVES) || world.getBlockState(p).isIn(BlockTags.LOGS) || world.getBlockState(p).isOf(Blocks.GRASS_BLOCK)) {
                                    done = true;
                                }
                            }
                        }
                    }
                }
            }
            case PLANT_TREE -> {
                BlockPos pos = player.getBlockPos();
                for (int dx = -4; dx <= 4 && !done; dx++) {
                    for (int dy = -2; dy <= 2 && !done; dy++) {
                        for (int dz = -4; dz <= 4 && !done; dz++) {
                            BlockPos p = pos.add(dx, dy, dz);
                            if (world.isInBuildLimit(p) && world.isChunkLoaded(p) && world.getBlockState(p).isIn(BlockTags.SAPLINGS)) {
                                done = true;
                            }
                        }
                    }
                }
            }
            case RECYCLE_DROP -> {
                if (!world.getEntitiesByType(EntityType.ITEM, player.getBoundingBox().expand(5.0), e -> e.age < 15).isEmpty()) {
                    done = true;
                }
            }
            default -> {}
        }

        state.wasSneaking = player.isSneaking();
        state.wasOnGround = player.isOnGround();

        if (done) {
            state.activeOrder = OrderType.NONE;
            addCarbon(player, -10);
            addCancel(player, -10);
            ItemStack reward = switch (world.random.nextInt(5)) {
                case 0 -> new ItemStack(ModItems.SOY_LATTE, 1);
                case 1 -> new ItemStack(ModItems.RAINBOW_GRENADE, 2);
                case 2 -> new ItemStack(ModItems.ECO_COIN, 2);
                case 3 -> new ItemStack(ModItems.CARBON_CERTIFICATE, 1);
                default -> new ItemStack(ModItems.TOFU_STEAK, 3);
            };
            player.getInventory().offerOrDrop(reward);
            player.sendMessage(Text.literal("[ЭКО-ШТАБ] Инклюзивный приказ выполнен! Награда: " + reward.getName().getString()).formatted(Formatting.GREEN, Formatting.BOLD), false);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.3f);
        } else if (state.orderTimer <= 0) {
            state.activeOrder = OrderType.NONE;
            addCancel(player, 18);
            player.sendMessage(Text.literal("[ОТМЕНА!] Приказ провален! Вылетает Отменятель и идёт HR-инспектор!").formatted(Formatting.RED, Formatting.BOLD), false);
            spawnCustomEntity(ModEntities.CANCEL_MOB, player, world, 7.0);
            spawnCustomEntity(ModEntities.HR_INSPECTOR, player, world, 8.0);
        }
    }

    public static void issueOrder(ServerPlayerEntity player, ServerWorld world, PlayerState state) {
        state.orderProgress = 0;
        boolean isOverworld = world.getRegistryKey() == World.OVERWORLD;
        int roll = world.random.nextInt(isOverworld ? 8 : 6);

        switch (roll) {
            case 0 -> { state.activeOrder = OrderType.YOGA_SQUATS; state.orderTimer = 300;
                player.sendMessage(Text.literal("[HR-ПРИКАЗ] Йога-разминка! Присядь 8 раз за 15 сек!").formatted(Formatting.AQUA, Formatting.BOLD), false); }
            case 1 -> { state.activeOrder = OrderType.JUMP_FOR_EQUALITY; state.orderTimer = 300;
                player.sendMessage(Text.literal("[ПРАЙД-ПРИКАЗ] Прыжки за равноправие! Подпрыгни 7 раз за 15 сек!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false); }
            case 2 -> { state.activeOrder = OrderType.APOLOGIZE_BOW; state.orderTimer = 260;
                player.sendMessage(Text.literal("[ТВИТТЕР-ПРИКАЗ] Покаяние! Смотри строго ВНИЗ 3 секунды!").formatted(Formatting.AQUA, Formatting.BOLD), false); }
            case 3 -> { state.activeOrder = OrderType.MEDITATION; state.orderTimer = 300; state.meditationPos = player.getPos();
                player.sendMessage(Text.literal("[РЕТРИТ] Минутка осознанности! Не двигайся 4.5 секунды!").formatted(Formatting.GREEN, Formatting.BOLD), false); }
            case 4 -> { state.activeOrder = OrderType.NO_VIOLENCE; state.orderTimer = 240;
                player.sendMessage(Text.literal("[МИРОТВОРЕЦ] 12 секунд БЕЗ НАСИЛИЯ — не бей ни одного моба!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false); }
            case 5 -> { state.activeOrder = OrderType.RECYCLE_DROP; state.orderTimer = 280;
                player.sendMessage(Text.literal("[РАЗДЕЛЬНЫЙ СБОР] Сдай любой 1 предмет (выброси на Q) за 14 сек!").formatted(Formatting.GREEN, Formatting.BOLD), false); }
            case 6 -> { state.activeOrder = OrderType.HUG_NATURE; state.orderTimer = 300;
                player.sendMessage(Text.literal("[ЭКО-ПРИКАЗ] Обними природу! Встань рядом с деревом/листвой/травой за 15 сек!").formatted(Formatting.GREEN, Formatting.BOLD), false); }
            default -> { state.activeOrder = OrderType.PLANT_TREE; state.orderTimer = 360;
                player.getInventory().offerOrDrop(new ItemStack(Items.OAK_SAPLING, 2));
                player.sendMessage(Text.literal("[ОЗЕЛЕНЕНИЕ] Мы выдали 2 саженца — посади хотя бы 1 за 18 сек!").formatted(Formatting.GREEN, Formatting.BOLD), false); }
        }
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.3f, 1.3f);
    }

    // --- 100% БЕЗОПАСНЫЙ ИНКЛЮЗИВНЫЙ ЭНД-БОСС (БЕЗ КРАШЕЙ!) ---
    private static void tickSafeEndBoss(ServerPlayerEntity player, ServerWorld world, PlayerState state) {
        if (world.getRegistryKey() != World.END) return;

        // Радужный луч с телеграфом (безопасный урон, без ломания обсидиана/портала и без вылетов)
        if (state.endBeaconFuse > 0 && state.endBeaconPos != null) {
            state.endBeaconFuse--;
            BlockPos bp = state.endBeaconPos;
            if (world.isInBuildLimit(bp) && world.isChunkLoaded(bp)) {
                world.spawnParticles(new DustParticleEffect(new Vector3f(1.0f, 0.3f, 0.85f), 2.5f),
                    bp.getX() + 0.5, bp.getY() + 1.5, bp.getZ() + 0.5, 12, 0.7, 2.5, 0.7, 0.03);
                if (state.endBeaconFuse == 0) {
                    world.playSound(null, bp, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, SoundCategory.HOSTILE, 2.0f, 0.9f);
                    world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, bp.getX() + 0.5, bp.getY() + 1.0, bp.getZ() + 0.5, 1, 0, 0, 0, 0);
                    if (player.getBlockPos().isWithinDistance(bp, 3.8)) {
                        player.damage(world.getDamageSources().magic(), 6.0f);
                        player.addVelocity(0, 0.85, 0);
                        player.velocityModified = true;
                        player.sendMessage(Text.literal("[РАДУЖНЫЙ УДАР ДРАКОНА!] Попал под праздничный залп!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), true);
                    }
                    state.endBeaconPos = null;
                }
            } else {
                state.endBeaconFuse = 0;
                state.endBeaconPos = null;
            }
        }

        state.endDragonCooldown--;
        if (state.endDragonCooldown > 0) return;
        state.endDragonCooldown = 210;

        // Используем встроенный безопасный метод ServerWorld.getAliveEnderDragons()!
        List<? extends EnderDragonEntity> dragons = world.getAliveEnderDragons();
        if (dragons == null || dragons.isEmpty()) return;

        if (world.random.nextBoolean()) {
            state.endBeaconPos = player.getBlockPos();
            state.endBeaconFuse = 45; // 2.25 сек на уклонение
            player.sendMessage(Text.literal("[ДРАКОН-ПРАЙД] Навёл радужный прожектор — уйди с точки (2 сек)!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), true);
        } else {
            spawnCustomEntity(ModEntities.CANCEL_MOB, player, world, 8.0);
            player.sendMessage(Text.literal("[ДРАКОН-ПРАЙД] Выпустил Твиттерного отменятеля!").formatted(Formatting.AQUA, Formatting.BOLD), true);
        }
    }
}
