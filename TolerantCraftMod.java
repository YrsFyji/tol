package com.tolerantcraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.TypedActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tolerantcraft.entity.SoyGolemEntity;

public class TolerantCraftMod implements ModInitializer {
    public static final String MOD_ID = "tolerantcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModEntities.register();
        ModItems.register();
        ModCommands.register();

        // Основной защищённый серверный тик (с защитой от крашей в Энде)
        ServerTickEvents.END_SERVER_TICK.register(ChaosManager::onServerTick);

        // 1. Рубка деревьев и добыча угля повышают Углеродный след!
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp) || sp.isCreative()) return;
            ChaosManager.PlayerState st = ChaosManager.getState(sp);

            if (state.isIn(BlockTags.LOGS)) {
                ChaosManager.addCarbon(sp, 6);
                if (world.getRandom().nextFloat() < 0.25f) {
                    sp.sendMessage(Text.literal("[ЭКО-ТРЕВОГА] Ты срубил дерево! Углеродный след +6%!").formatted(Formatting.GREEN), true);
                }
                if (st.carbonFootprint >= 40 && world.getRandom().nextFloat() < 0.16f) {
                    ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, sp, sp.getServerWorld(), 7.0);
                    sp.sendMessage(Text.literal("[ПРОТЕСТ!] Из кустов выбежал Эко-активист с плакатом!").formatted(Formatting.DARK_GREEN, Formatting.BOLD), false);
                }
            } else if (state.isIn(BlockTags.COAL_ORES) || state.isOf(Blocks.FURNACE) || state.isOf(Blocks.BLAST_FURNACE)) {
                ChaosManager.addCarbon(sp, 10);
                sp.sendMessage(Text.literal("[ЭКО-ИНСПЕКЦИЯ] Ископаемое топливо?! Углеродный след +10%!").formatted(Formatting.GOLD), true);
            } else if (state.isIn(BlockTags.FLOWERS)) {
                ChaosManager.addCarbon(sp, 3);
                sp.sendMessage(Text.literal("[ПРИРОДА] Зачем ты сломал цветочек?! Он тоже чувствует!").formatted(Formatting.LIGHT_PURPLE), true);
            }
        });

        // 2. Посадка саженцев снижает углеродный след и выполняет приказ PLANT_TREE!
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (world.isClient || !(player instanceof ServerPlayerEntity sp)) return TypedActionResult.pass(stack);
            ChaosManager.PlayerState st = ChaosManager.getState(sp);

            // Саботаж Ока Эндера при высоком углеродном следе
            if (stack.isOf(Items.ENDER_EYE) && st.carbonFootprint >= 25 && world.getRandom().nextFloat() < 0.38f) {
                sp.sendMessage(Text.literal("[ЭКО-ЦЕНЗУРА] Око Эндера заблокировано: слишком высокий углеродный след (" + st.carbonFootprint + "%)!").formatted(Formatting.RED, Formatting.BOLD), false);
                world.playSound(null, sp.getBlockPos(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 1.0f, 0.7f);
                if (world instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.SMOKE, sp.getX(), sp.getY() + 1.5, sp.getZ(), 18, 0.4, 0.4, 0.4, 0.05);
                }
                sp.getItemCooldownManager().set(Items.ENDER_EYE, 45);
                return TypedActionResult.fail(stack);
            }

            // Понедельник без мяса!
            FoodComponent food = stack.getItem().getFoodComponent();
            if (food != null && food.isMeat() && st.noMeatTicks > 0) {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
                ChaosManager.addCancel(sp, 12);
                sp.sendMessage(Text.literal("[ВЕГАН-ПОЛИЦИЯ] Сегодня ПОНЕДЕЛЬНИК БЕЗ МЯСА! Тебя осуждают! (+12% Отмены)").formatted(Formatting.RED, Formatting.BOLD), false);
                world.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.HOSTILE, 1.2f, 0.9f);
                return TypedActionResult.fail(stack);
            }

            return TypedActionResult.pass(stack);
        });

        // 3. Нельзя спать, если тебя отменили в Твиттере!
        EntitySleepEvents.ALLOW_SLEEPING.register((player, sleepingPos) -> {
            if (player instanceof ServerPlayerEntity sp && !sp.getWorld().isClient) {
                ChaosManager.PlayerState st = ChaosManager.getState(sp);
                if (st.cancelIndex >= 35 || sp.getRandom().nextFloat() < 0.25f) {
                    sp.sendMessage(Text.literal("[ТВИТТЕР] Как ты можешь спать, пока не записал видео с извинениями?!").formatted(Formatting.AQUA, Formatting.BOLD), false);
                    sp.getWorld().playSound(null, sleepingPos, SoundEvents.ENTITY_PHANTOM_AMBIENT, SoundCategory.HOSTILE, 1.3f, 1.5f);
                    return PlayerEntity.SleepFailureReason.OTHER_PROBLEM;
                }
            }
            return null;
        });

        // 4. Атака сущностей: проверка Сейф-Спейса, приказа «Без насилия» и Токсичности!
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp) || sp.isCreative()) return ActionResult.PASS;
            ChaosManager.PlayerState st = ChaosManager.getState(sp);

            // Внутри Сейф-Спейса насилие запрещено!
            if (st.safeBubbleTicks > 0 || ChaosManager.isNearSafeSpace(sp.getServerWorld(), sp.getBlockPos())) {
                sp.sendMessage(Text.literal("[СЕЙФ-СПЕЙС] Здесь безопасное пространство — драться нельзя! Обнимашки!").formatted(Formatting.LIGHT_PURPLE), true);
                sp.getServerWorld().spawnParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + 1.0, entity.getZ(), 5, 0.4, 0.4, 0.4, 0.05);
                return ActionResult.FAIL;
            }

            // Провал приказа NO_VIOLENCE
            if (st.activeOrder == ChaosManager.OrderType.NO_VIOLENCE) {
                st.orderTimer = 1; // провал на следующем тике
                sp.sendMessage(Text.literal("[HR] Ты проявил агрессию во время минутки мира!").formatted(Formatting.RED, Formatting.BOLD), false);
            }

            // Меч из переработанного картона эко-одобрен и не повышает токсичность
            if (!sp.getMainHandStack().isOf(ModItems.VEGAN_SWORD)) {
                if (entity instanceof AnimalEntity) {
                    ChaosManager.addCancel(sp, 6);
                }
            } else {
                sp.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY() + 1.0, entity.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
            }
            return ActionResult.PASS;
        });

        // 5. Убийство мирных животных злит Эко-активистов и HR!
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (damageSource.getAttacker() instanceof ServerPlayerEntity sp && !sp.isCreative()) {
                if (entity instanceof AnimalEntity) {
                    ChaosManager.addCarbon(sp, 10);
                    ChaosManager.addCancel(sp, 10);
                    sp.sendMessage(Text.literal("[ВЕГАН-ТРЕВОГА] Ты обидел животное! Углерод +10%, Отмена +10%!").formatted(Formatting.RED), true);
                } else if (entity instanceof VillagerEntity) {
                    ChaosManager.addCancel(sp, 35);
                    ChaosManager.spawnCustomEntity(ModEntities.CANCEL_MOB, sp, sp.getServerWorld(), 6.0);
                    sp.sendMessage(Text.literal("[МЕГА-СКАНДАЛ!] Твиттер в ярости из-за жителя! Вылетел отряд отменятелей!").formatted(Formatting.DARK_RED, Formatting.BOLD), false);
                }
            }
        });

        // 6. Общение с жителями (отказ токсикам) и подкормка Тофу-Голема!
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp)) return ActionResult.PASS;
            ChaosManager.PlayerState st = ChaosManager.getState(sp);

            if (entity instanceof SoyGolemEntity golem) {
                ItemStack held = sp.getStackInHand(hand);
                if (held.isOf(ModItems.SOY_LATTE) || held.isOf(ModItems.TOFU_STEAK)) {
                    golem.heal(10.0f);
                    golem.setTarget(null);
                    ChaosManager.addCarbon(sp, -15);
                    if (!sp.isCreative()) held.decrement(1);
                    sp.getServerWorld().spawnParticles(ParticleTypes.HEART, golem.getX(), golem.getY() + 1.5, golem.getZ(), 8, 0.5, 0.5, 0.5, 0.05);
                    sp.sendMessage(Text.literal("[ТОФУ-ГОЛЕМ] Спасибо за сою, бро! Углеродный след -15%!").formatted(Formatting.GREEN, Formatting.BOLD), true);
                    return ActionResult.SUCCESS;
                }
            }

            if (entity instanceof VillagerEntity && st.cancelIndex >= 40 && !sp.isCreative()) {
                sp.sendMessage(Text.literal("[ЖИТЕЛЬ] Извини, наш бренд не сотрудничает с отменёнными! Запиши извинения на камеру!").formatted(Formatting.AQUA, Formatting.BOLD), false);
                world.playSound(null, entity.getBlockPos(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.NEUTRAL, 1.2f, 1.0f);
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });

        // 7. Безопасная смена измерений (полный сброс позиционных таймеров -> 0 крашей в Энде!)
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            ChaosManager.onDimensionChanged(player, destination);
        });

        LOGGER.info("TolerantCraft Mod загружен! Пора снижать углеродный след.");
    }
}
