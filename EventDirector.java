package com.tolerantcraft;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.*;

public class EventDirector {

    public enum ChaosEvent {
        // Фаза 1 (0–15 мин)
        GAY_PARADE,
        ECO_PROTEST,
        TWITTER_CANCEL,
        HR_AUDIT,
        BODY_POSITIVE_CREEPERS,
        GREENWASHING_AIRDROP,
        RAINBOW_ROAD,
        THERAPY_SESSION,

        // Фаза 2 (15–40 мин)
        TOFU_GOLEM_PATROL,
        GENDER_REVEAL_DISASTER,
        VEGAN_POLICE,
        CARBON_TAX_COLLECTOR,
        MUSEUM_SOUP_ATTACK,
        CORPORATE_REBRANDING,
        PLASTIC_STRAW_BAN,
        NO_MEAT_MONDAY,
        INFLUENCER_APOLOGY,
        SAFE_SPACE_BUBBLE,

        // Фаза 3 (40+ мин или Незер/Энд)
        MEGA_PARADE_RUSH,
        CANCEL_STORM,
        CLIMATE_HEATWAVE,
        DIVERSITY_QUOTA_SQUAD,
        ECO_SCOOTER_RUSH,
        PRONOUN_EMERGENCY
    }

    public static int getPhase(ServerPlayerEntity player, ChaosManager.PlayerState state) {
        if (state.forcedPhase > 0) return state.forcedPhase;
        if (player.getWorld().getRegistryKey() != World.OVERWORLD || state.playTicks >= 48000) return 3;
        if (state.playTicks >= 18000) return 2;
        return 1;
    }

    public static void tickDirector(ServerPlayerEntity player, ServerWorld world, ChaosManager.PlayerState state) {
        state.playTicks++;
        int phase = getPhase(player, state);

        if (phase > state.lastAnnouncedPhase) {
            state.lastAnnouncedPhase = phase;
            if (phase == 2) {
                player.sendMessage(Text.literal("=== [ФАЗА 2: МАКСИМАЛЬНАЯ ИНКЛЮЗИВНОСТЬ] Тофу-Голем, Веган-полиция и Гендер-пати! ===").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
                world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.HOSTILE, 1.3f, 1.1f);
            } else if (phase == 3) {
                player.sendMessage(Text.literal("=== [ФАЗА 3: ГЛОБАЛЬНАЯ ОТМЕНА] Мега-парады, шторм Твиттера и климатический кризис! ===").formatted(Formatting.RED, Formatting.BOLD), false);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.0f, 1.4f);
            }
        }

        state.directorCooldown--;
        if (state.directorCooldown > 0) return;

        state.directorCooldown = switch (phase) {
            case 1 -> 1100 + world.random.nextInt(450); // ~55–77 сек
            case 2 -> 850 + world.random.nextInt(400);  // ~42–62 сек
            default -> 650 + world.random.nextInt(350); // ~32–50 сек
        };

        if (state.eventBag.isEmpty()) refillBag(state.eventBag, phase);
        ChaosEvent next = state.eventBag.poll();
        if (next != null) runEvent(next, player, world, state);
    }

    private static void refillBag(Queue<ChaosEvent> bag, int phase) {
        List<ChaosEvent> pool = new ArrayList<>();
        pool.addAll(List.of(
            ChaosEvent.GAY_PARADE, ChaosEvent.ECO_PROTEST, ChaosEvent.TWITTER_CANCEL,
            ChaosEvent.HR_AUDIT, ChaosEvent.BODY_POSITIVE_CREEPERS, ChaosEvent.GREENWASHING_AIRDROP,
            ChaosEvent.RAINBOW_ROAD, ChaosEvent.THERAPY_SESSION
        ));
        if (phase >= 2) {
            pool.addAll(List.of(
                ChaosEvent.TOFU_GOLEM_PATROL, ChaosEvent.GENDER_REVEAL_DISASTER, ChaosEvent.VEGAN_POLICE,
                ChaosEvent.CARBON_TAX_COLLECTOR, ChaosEvent.MUSEUM_SOUP_ATTACK, ChaosEvent.CORPORATE_REBRANDING,
                ChaosEvent.PLASTIC_STRAW_BAN, ChaosEvent.NO_MEAT_MONDAY, ChaosEvent.INFLUENCER_APOLOGY,
                ChaosEvent.SAFE_SPACE_BUBBLE
            ));
        }
        if (phase >= 3) {
            pool.addAll(List.of(
                ChaosEvent.MEGA_PARADE_RUSH, ChaosEvent.CANCEL_STORM, ChaosEvent.CLIMATE_HEATWAVE,
                ChaosEvent.DIVERSITY_QUOTA_SQUAD, ChaosEvent.ECO_SCOOTER_RUSH, ChaosEvent.PRONOUN_EMERGENCY
            ));
        }
        Collections.shuffle(pool);
        bag.addAll(pool);
    }

    public static void runEvent(ChaosEvent event, ServerPlayerEntity player, ServerWorld world, ChaosManager.PlayerState state) {
        switch (event) {
            case GAY_PARADE -> {
                ChaosManager.spawnCustomEntity(ModEntities.PRIDE_FLOAT, player, world, 8.0);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.RECORDS, 1.4f, 1.2f);
                player.sendMessage(Text.literal("[ПРАЙД-ПАРАД!] В твой биом въехал 3D Радужный Парадомобиль! Все мобы идут танцевать!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
            }
            case ECO_PROTEST -> {
                ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 7.0);
                ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 9.0);
                player.sendMessage(Text.literal("[ЭКО-ПРОТЕСТ!] Прибежали Эко-активисты с плакатами и банками томатного супа!").formatted(Formatting.GREEN, Formatting.BOLD), false);
            }
            case TWITTER_CANCEL -> {
                ChaosManager.spawnCustomEntity(ModEntities.CANCEL_MOB, player, world, 6.0);
                ChaosManager.spawnCustomEntity(ModEntities.CANCEL_MOB, player, world, 8.0);
                player.sendMessage(Text.literal("[ТВИТТЕР-НАЛЁТ!] Над тобой кружат Отменятели с мегафонами! Доставай Камеру извинений!").formatted(Formatting.AQUA, Formatting.BOLD), false);
            }
            case HR_AUDIT -> {
                ChaosManager.spawnCustomEntity(ModEntities.HR_INSPECTOR, player, world, 7.0);
                player.sendMessage(Text.literal("[HR-ПРОВЕРКА!] Идёт корпоративный HR-инспектор! Покажи Значок местоимений или беги!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
            }
            case BODY_POSITIVE_CREEPERS -> {
                for (int i = 0; i < 2; i++) {
                    CreeperEntity c = EntityType.CREEPER.create(world);
                    if (c != null) {
                        BlockPos pos = ChaosManager.findSafeSpawnPos(world, player.getBlockPos(), 7.0);
                        c.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                        c.addCommandTag(ChaosManager.BODY_POS_CREEPER_TAG);
                        c.setCustomName(Text.literal("Бодипозитивный Крипер").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD));
                        c.setCustomNameVisible(true);
                        c.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 600, 1));
                        world.spawnEntity(c);
                    }
                }
                player.sendMessage(Text.literal("[БОДИПОЗИТИВ] Рядом криперы, которые «принимают себя такими» — взрываются сердечками и подкидывают в небо!").formatted(Formatting.LIGHT_PURPLE), false);
            }
            case GREENWASHING_AIRDROP -> {
                BlockPos target = ChaosManager.findSafeChestPos(world, player.getBlockPos());
                if (target != null && world.isInBuildLimit(target) && world.isChunkLoaded(target)) {
                    world.setBlockState(target, Blocks.CHEST.getDefaultState());
                    if (world.getBlockEntity(target) instanceof ChestBlockEntity chest) {
                        if (world.random.nextFloat() < 0.72f) {
                            chest.setStack(0, new ItemStack(ModItems.APOLOGY_CAMERA, 1));
                            chest.setStack(1, new ItemStack(ModItems.RAINBOW_GRENADE, 3));
                            chest.setStack(2, new ItemStack(ModItems.SOY_LATTE, 2));
                            chest.setStack(3, new ItemStack(ModItems.CARBON_CERTIFICATE, 1));
                            chest.setStack(4, new ItemStack(ModItems.ORGANIC_AVOCADO, 1));
                            chest.setStack(5, new ItemStack(ModItems.GLITTER_CANNON, 1));
                        } else {
                            chest.setStack(0, new ItemStack(Items.OAK_SAPLING, 64));
                            ItemStack paper = new ItemStack(Items.PAPER);
                            paper.setCustomName(Text.literal("«Мы посадили дерево вместо подарка»").formatted(Formatting.GREEN));
                            chest.setStack(1, paper);
                            chest.setStack(2, new ItemStack(ModItems.THERAPY_PLUSHIE, 1));
                        }
                    }
                    world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, target.getX() + 0.5, target.getY() + 1.5, target.getZ() + 0.5, 30, 0.8, 2.5, 0.8, 0.05);
                    player.sendMessage(Text.literal("[ЭКО-ПОСЫЛКА] Корпорация сбросила зелёный лут на X=" + target.getX() + " Z=" + target.getZ() + "!").formatted(Formatting.GREEN, Formatting.BOLD), false);
                }
            }
            case RAINBOW_ROAD -> {
                state.rainbowRoadTicks = 280; // 14 сек
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 280, 2));
                player.sendMessage(Text.literal("[РАДУЖНАЯ ДОРОГА!] Беги! Под твоими ногами появляется радуга + Скорость III!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
            }
            case THERAPY_SESSION -> {
                state.therapyTicks = 160; // 8 сек
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 160, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0));
                player.sendMessage(Text.literal("[СЕАНС ПСИХОТЕРАПИИ] Сделай глубокий вдох... на 8 секунд все замедлились и лечатся!").formatted(Formatting.AQUA, Formatting.BOLD), false);
            }
            case TOFU_GOLEM_PATROL -> {
                ChaosManager.spawnCustomEntity(ModEntities.SOY_GOLEM, player, world, 8.0);
                player.sendMessage(Text.literal("[ТОФУ-ГОЛЕМ!] Вышел Тофу-Голем Бариста! Если у тебя чистый эко-след — он угостит рафом, если нет — держись!").formatted(Formatting.YELLOW, Formatting.BOLD), false);
            }
            case GENDER_REVEAL_DISASTER -> {
                boolean isPink = world.random.nextBoolean();
                Vector3f col = isPink ? new Vector3f(1.0f, 0.35f, 0.72f) : new Vector3f(0.25f, 0.68f, 1.0f);
                world.spawnParticles(new DustParticleEffect(col, 3.0f), player.getX(), player.getY() + 2.0, player.getZ(), 80, 4.0, 3.0, 4.0, 0.1);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, SoundCategory.HOSTILE, 2.0f, 0.8f);
                player.addVelocity(0, 0.9, 0);
                player.velocityModified = true;
                String msg = isPink ? "РОЗОВЫЙ ДЫМ! Поздравляем, это... КРИПЕР-ДЕВОЧКА!" : "ГОЛУБОЙ ДЫМ! Поздравляем, это... БОЕВОЙ ЗОМБИ-МАЛЬЧИК!";
                player.sendMessage(Text.literal("[ГЕНДЕР-ПАТИ!] " + msg).formatted(isPink ? Formatting.LIGHT_PURPLE : Formatting.AQUA, Formatting.BOLD), false);
            }
            case VEGAN_POLICE -> {
                int replaced = 0;
                for (int i = 0; i < 9; i++) {
                    ItemStack s = player.getInventory().getStack(i);
                    if (!s.isEmpty() && s.getItem().getFoodComponent() != null && s.getItem().getFoodComponent().isMeat()) {
                        int cnt = Math.min(s.getCount(), 4);
                        s.decrement(cnt);
                        player.getInventory().offerOrDrop(new ItemStack(ModItems.TOFU_STEAK, cnt));
                        replaced += cnt;
                        break;
                    }
                }
                if (replaced > 0) {
                    player.sendMessage(Text.literal("[ВЕГАН-ПОЛИЦИЯ] Конфисковано мясо (x" + replaced + ") и заменено на полезный Тофу-стейк!").formatted(Formatting.GREEN, Formatting.BOLD), false);
                } else {
                    player.getInventory().offerOrDrop(new ItemStack(ModItems.ECO_COIN, 1));
                    player.sendMessage(Text.literal("[ВЕГАН-ПОЛИЦИЯ] Мяса в хотбаре нет! Держи Эко-коин за осознанность!").formatted(Formatting.GREEN), false);
                }
            }
            case CARBON_TAX_COLLECTOR -> {
                int taxed = 0;
                for (int i = 0; i < 9; i++) {
                    ItemStack s = player.getInventory().getStack(i);
                    if (s.isOf(Items.COAL) || s.isOf(Items.CHARCOAL)) {
                        int take = Math.min(s.getCount(), 4);
                        s.decrement(take);
                        taxed += take;
                    }
                }
                ChaosManager.addCarbon(player, -15);
                player.getInventory().offerOrDrop(new ItemStack(Items.OAK_SAPLING, 4));
                player.sendMessage(Text.literal("[ЭКО-НАЛОГ] Изъято угля: " + taxed + ". Взамен выданы 4 саженца — озеленяй планету!").formatted(Formatting.GOLD, Formatting.BOLD), false);
            }
            case MUSEUM_SOUP_ATTACK -> {
                world.spawnParticles(new DustParticleEffect(new Vector3f(0.95f, 0.30f, 0.10f), 2.4f),
                    player.getX(), player.getY() + 1.5, player.getZ(), 50, 1.5, 1.2, 1.5, 0.08);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.HOSTILE, 1.6f, 0.8f);
                if (!player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.TINFOIL_BEANIE)) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 90, 2));
                }
                player.sendMessage(Text.literal("[АКЦИЯ В МУЗЕЕ!] Внезапный залп томатного супа прямо в экран!").formatted(Formatting.RED, Formatting.BOLD), false);
            }
            case CORPORATE_REBRANDING -> {
                String[] titles = {"Senior Крипер", "Diversity Скелет", "CEO Зомби", "Agile Паук", "HR-стажёр"};
                int idx = 0;
                for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(24.0),
                    m -> !(m instanceof EnderDragonEntity))) {
                    mob.setCustomName(Text.literal(titles[idx % titles.length]).formatted(Formatting.AQUA));
                    mob.setCustomNameVisible(true);
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 300, 0));
                    idx++;
                }
                player.sendMessage(Text.literal("[РЕБРЕНДИНГ] Все мобы вокруг получили модные корпоративные должности!").formatted(Formatting.AQUA, Formatting.BOLD), false);
            }
            case PLASTIC_STRAW_BAN -> {
                boolean foundSticks = false;
                for (int i = 0; i < 9; i++) {
                    ItemStack s = player.getInventory().getStack(i);
                    if (s.isOf(Items.STICK)) {
                        int n = Math.min(s.getCount(), 4);
                        s.decrement(n);
                        player.getInventory().offerOrDrop(new ItemStack(Items.BAMBOO, n));
                        foundSticks = true;
                        break;
                    }
                }
                player.sendMessage(Text.literal(foundSticks
                    ? "[ЗАПРЕТ ПЛАСТИКА] Твои палки конфискованы и заменены на эко-бамбуковые трубочки!"
                    : "[ЗАПРЕТ ПЛАСТИКА] Проверка на одноразовые трубочки пройдена!").formatted(Formatting.GREEN), false);
            }
            case NO_MEAT_MONDAY -> {
                state.noMeatTicks = 400; // 20 сек
                player.sendMessage(Text.literal("[ПОНЕДЕЛЬНИК БЕЗ МЯСА!] 20 секунд нельзя есть мясо — только тофу, хлеб и овощи!").formatted(Formatting.GREEN, Formatting.BOLD), false);
            }
            case INFLUENCER_APOLOGY -> {
                state.scandalTicks = 320;
                state.scandalBowTicks = 0;
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 320, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 320, 1));
                player.sendMessage(Text.literal("[СКАНДАЛ 2014 ГОДА!] Нашли твой старый пост! Смотри строго ВНИЗ 3 сек («покаяться») или жми Камеру извинений!").formatted(Formatting.RED, Formatting.BOLD), false);
            }
            case SAFE_SPACE_BUBBLE -> {
                state.safeBubbleTicks = 200; // 10 сек
                player.sendMessage(Text.literal("[СЕЙФ-СПЕЙС] На 10 секунд включена зона без насилия — ни ты, ни мобы не можете драться!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
            }
            case MEGA_PARADE_RUSH -> {
                ChaosManager.spawnCustomEntity(ModEntities.PRIDE_FLOAT, player, world, 8.0);
                ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 6.0);
                ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 9.0);
                player.sendMessage(Text.literal("[МЕГА-ФЕСТИВАЛЬ!] Парадомобиль + Эко-протест одновременно! Полный хаос!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
            }
            case CANCEL_STORM -> {
                for (int i = 0; i < 3; i++) {
                    ChaosManager.spawnCustomEntity(ModEntities.CANCEL_MOB, player, world, 6.0 + i * 2.0);
                }
                player.sendMessage(Text.literal("[ШТОРМ ОТМЕНЫ!] 3 Твиттерных отменятеля вылетели по твою душу!").formatted(Formatting.AQUA, Formatting.BOLD), false);
            }
            case CLIMATE_HEATWAVE -> {
                ChaosManager.addCarbon(player, 18);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 240, 1));
                world.spawnParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 35, 3.0, 1.5, 3.0, 0.04);
                player.sendMessage(Text.literal("[ГЛОБАЛЬНОЕ ПОТЕПЛЕНИЕ!] Аномальная жара! Углерод +18%, срочно выпей овсяный раф!").formatted(Formatting.GOLD, Formatting.BOLD), false);
            }
            case DIVERSITY_QUOTA_SQUAD -> {
                ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 7.0);
                ChaosManager.spawnCustomEntity(ModEntities.HR_INSPECTOR, player, world, 8.0);
                ChaosManager.spawnCustomEntity(ModEntities.SOY_GOLEM, player, world, 9.0);
                player.sendMessage(Text.literal("[КВОТА РАЗНООБРАЗИЯ!] К тебе пришёл полный звёздный состав: Активист, HR и Тофу-Голем!").formatted(Formatting.GOLD, Formatting.BOLD), false);
            }
            case ECO_SCOOTER_RUSH -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 3));
                world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.5f, 1.9f);
                ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, player, world, 6.0);
                player.sendMessage(Text.literal("[ЧАС ПИК НА САМОКАТАХ!] Скорость IV на 10 сек — попробуй не улететь в каньон!").formatted(Formatting.GREEN, Formatting.BOLD), false);
            }
            case PRONOUN_EMERGENCY -> {
                boolean ok = player.getOffHandStack().isOf(ModItems.PRONOUN_BADGE) || player.getMainHandStack().isOf(ModItems.PRONOUN_BADGE);
                if (ok) {
                    player.getInventory().offerOrDrop(new ItemStack(ModItems.ECO_COIN, 2));
                    player.sendMessage(Text.literal("[ВНЕЗАПНАЯ ПРОВЕРКА HR] Значок на месте! Премия +2 Эко-коина!").formatted(Formatting.AQUA, Formatting.BOLD), false);
                } else {
                    ChaosManager.spawnCustomEntity(ModEntities.HR_INSPECTOR, player, world, 6.0);
                    ChaosManager.spawnCustomEntity(ModEntities.CANCEL_MOB, player, world, 7.0);
                    player.sendMessage(Text.literal("[ВНЕЗАПНАЯ ПРОВЕРКА HR] Где твой Значок местоимений?! Высылаем HR и Твиттер!").formatted(Formatting.RED, Formatting.BOLD), false);
                }
            }
        }
    }
}
