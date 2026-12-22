package com.tolerantcraft;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class ModBlocks {
    public static final Block SOLAR_PANEL = register("solar_panel",
        new SolarPanelBlock(FabricBlockSettings.create().strength(2.0f).sounds(BlockSoundGroup.METAL).luminance(s -> 4)));

    public static final Block SAFE_SPACE_BLOCK = register("safe_space_block",
        new SafeSpaceBlock(FabricBlockSettings.create().strength(1.2f).sounds(BlockSoundGroup.WOOL).luminance(s -> 7)));

    public static final Block RAINBOW_BLOCK = register("rainbow_block",
        new RainbowBlock(FabricBlockSettings.create().strength(1.5f).sounds(BlockSoundGroup.AMETHYST_BLOCK).luminance(s -> 9)));

    public static final Block RECYCLING_BIN = register("recycling_bin",
        new RecyclingBinBlock(FabricBlockSettings.create().strength(2.0f).sounds(BlockSoundGroup.METAL)));

    private static Block register(String name, Block block) {
        Identifier id = new Identifier(TolerantCraftMod.MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new FabricItemSettings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void register() {
        // Статическая инициализация полей
    }

    // 1. Солнечная панель: снижает углеродный след и даёт эко-заряд днём
    public static class SolarPanelBlock extends Block {
        public SolarPanelBlock(Settings settings) { super(settings); }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (world.isDay() && world.isSkyVisible(pos.up())) {
                    ChaosManager.addCarbon(sp, -12);
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 200, 0));
                    world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0f, 1.5f);
                    sp.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 10, 0.4, 0.3, 0.4, 0.05);
                    sp.sendMessage(Text.literal("[СОЛНЕЧНАЯ ПАНЕЛЬ] Чистая энергия! Углеродный след -12%!").formatted(Formatting.GREEN), true);
                } else {
                    sp.sendMessage(Text.literal("[СОЛНЕЧНАЯ ПАНЕЛЬ] Нужно дневное солнце и открытое небо сверху!").formatted(Formatting.YELLOW), true);
                }
            }
            return ActionResult.SUCCESS;
        }
    }

    // 2. Блок Сейф-Спейса: лечит душевные травмы и снимает Отмену
    public static class SafeSpaceBlock extends Block {
        public SafeSpaceBlock(Settings settings) { super(settings); }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                ChaosManager.addCancel(sp, -20);
                sp.removeStatusEffect(StatusEffects.NAUSEA);
                sp.removeStatusEffect(StatusEffects.BLINDNESS);
                sp.removeStatusEffect(StatusEffects.WEAKNESS);
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
                world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(), SoundCategory.BLOCKS, 1.1f, 1.3f);
                sp.getServerWorld().spawnParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 8, 0.5, 0.4, 0.5, 0.05);
                sp.sendMessage(Text.literal("[СЕЙФ-СПЕЙС] Здесь уютно и безопасно! Отмена -20%, +Регенерация.").formatted(Formatting.LIGHT_PURPLE), true);
            }
            return ActionResult.SUCCESS;
        }
    }

    // 3. Блок Прайда: пружинит и дарит блёстки
    public static class RainbowBlock extends Block {
        public RainbowBlock(Settings settings) { super(settings); }

        @Override
        public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
            if (!world.isClient && entity instanceof LivingEntity le && entity.age % 12 == 0) {
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 1, false, false));
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 60, 1, false, false));
                if (world instanceof ServerWorld sw) {
                    float r = world.random.nextFloat();
                    float g = world.random.nextFloat();
                    float b = world.random.nextFloat();
                    sw.spawnParticles(new DustParticleEffect(new Vector3f(r, g, b), 1.4f),
                        entity.getX(), entity.getY() + 0.2, entity.getZ(), 6, 0.3, 0.1, 0.3, 0.02);
                }
            }
            super.onSteppedOn(world, pos, state, entity);
        }
    }

    // 4. Эко-урна: ПКМ любым предметом -> переработка в Эко-коины и снижение углерода!
    public static class RecyclingBinBlock extends Block {
        public RecyclingBinBlock(Settings settings) { super(settings); }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (held.isEmpty()) {
                    sp.sendMessage(Text.literal("[ЭКО-УРНА] Кликни с любым ненужным предметом в руке, чтобы сдать его на переработку!").formatted(Formatting.GREEN), true);
                    return ActionResult.SUCCESS;
                }
                if (held.isOf(ModItems.ECO_COIN)) {
                    sp.sendMessage(Text.literal("[ЭКО-УРНА] Эко-коины перерабатывать не надо, богач!").formatted(Formatting.YELLOW), true);
                    return ActionResult.PASS;
                }
                if (!sp.isCreative()) held.decrement(1);
                ChaosManager.addCarbon(sp, -8);
                ItemStack reward = world.random.nextFloat() < 0.70f
                    ? new ItemStack(ModItems.ECO_COIN, 1)
                    : new ItemStack(ModItems.TOFU_STEAK, 1);
                sp.getInventory().offerOrDrop(reward);
                world.playSound(null, pos, SoundEvents.BLOCK_COMPOSTER_FILL_SUCCESS, SoundCategory.BLOCKS, 1.2f, 1.2f);
                sp.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.05);
                sp.sendMessage(Text.literal("[ПЕРЕРАБОТКА] Мусор отсортирован! Углерод -8%, получено: " + reward.getName().getString()).formatted(Formatting.GREEN, Formatting.BOLD), true);
            }
            return ActionResult.SUCCESS;
        }
    }
}
