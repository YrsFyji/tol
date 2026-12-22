package com.tolerantcraft;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

public class ModItems {
    // 16 уникальных предметов
    public static final Item APOLOGY_CAMERA = register("apology_camera",
        new ApologyCameraItem(new FabricItemSettings().maxCount(1)));
    public static final Item SOY_LATTE = register("soy_latte",
        new SoyLatteItem(new FabricItemSettings().maxCount(16).food(
            new FoodComponent.Builder().hunger(5).saturationModifier(0.6f).alwaysEdible().build())));
    public static final Item TOFU_STEAK = register("tofu_steak",
        new TofuSteakItem(new FabricItemSettings().maxCount(64).food(
            new FoodComponent.Builder().hunger(8).saturationModifier(0.85f).build())));
    public static final Item CANCEL_MEGAPHONE = register("cancel_megaphone",
        new CancelMegaphoneItem(new FabricItemSettings().maxCount(1).maxDamage(64)));
    public static final Item RAINBOW_GRENADE = register("rainbow_grenade",
        new RainbowGrenadeItem(new FabricItemSettings().maxCount(16)));
    public static final Item ECO_BIKE = register("eco_bike",
        new EcoBikeItem(new FabricItemSettings().maxCount(1).maxDamage(120)));
    public static final Item PRONOUN_BADGE = register("pronoun_badge",
        new TooltipItem(new FabricItemSettings().maxCount(1), "Держи в левой руке: защита от штрафов HR и Твиттера!"));
    public static final Item TINFOIL_BEANIE = register("tinfoil_beanie",
        new BeanieArmorItem(ArmorMaterials.TURTLE, ArmorItem.Type.HELMET, new FabricItemSettings()));
    public static final Item VEGAN_SWORD = register("vegan_sword",
        new VeganSwordItem(ToolMaterials.IRON, 3, -2.1f, new FabricItemSettings()));
    public static final Item CARBON_CERTIFICATE = register("carbon_certificate",
        new CarbonCertificateItem(new FabricItemSettings().maxCount(16)));
    public static final Item GLITTER_CANNON = register("glitter_cannon",
        new GlitterCannonItem(new FabricItemSettings().maxCount(1).maxDamage(48)));
    public static final Item TOMATO_SOUP_CAN = register("tomato_soup_can",
        new TomatoSoupCanItem(new FabricItemSettings().maxCount(16)));
    public static final Item ORGANIC_AVOCADO = register("organic_avocado",
        new OrganicAvocadoItem(new FabricItemSettings().maxCount(16).food(
            new FoodComponent.Builder().hunger(10).saturationModifier(1.2f).alwaysEdible().build())));
    public static final Item ECO_COIN = register("eco_coin",
        new TooltipItem(new FabricItemSettings().maxCount(64), "Эко-валюта за переработку мусора и выполнение приказов."));
    public static final Item THERAPY_PLUSHIE = register("therapy_plushie",
        new TherapyPlushieItem(new FabricItemSettings().maxCount(1)));
    public static final Item ELECTRIC_FURNACE_WAND = register("electric_furnace_wand",
        new ElectricFurnaceWandItem(new FabricItemSettings().maxCount(1).maxDamage(80)));

    // 5 яиц призыва для всех 3D-мобов
    public static final Item ECO_ACTIVIST_SPAWN_EGG = register("eco_activist_spawn_egg",
        new SpawnEggItem(ModEntities.ECO_ACTIVIST, 0x3A864E, 0xE28630, new FabricItemSettings()));
    public static final Item HR_INSPECTOR_SPAWN_EGG = register("hr_inspector_spawn_egg",
        new SpawnEggItem(ModEntities.HR_INSPECTOR, 0x34384E, 0xEC60B2, new FabricItemSettings()));
    public static final Item CANCEL_MOB_SPAWN_EGG = register("cancel_mob_spawn_egg",
        new SpawnEggItem(ModEntities.CANCEL_MOB, 0x2EA2F2, 0xE83E4C, new FabricItemSettings()));
    public static final Item PRIDE_FLOAT_SPAWN_EGG = register("pride_float_spawn_egg",
        new SpawnEggItem(ModEntities.PRIDE_FLOAT, 0xF24E62, 0x4AA2F8, new FabricItemSettings()));
    public static final Item SOY_GOLEM_SPAWN_EGG = register("soy_golem_spawn_egg",
        new SpawnEggItem(ModEntities.SOY_GOLEM, 0xF6ECD0, 0x369254, new FabricItemSettings()));

    public static final ItemGroup TOLERANT_GROUP = Registry.register(
        Registries.ITEM_GROUP,
        new Identifier(TolerantCraftMod.MOD_ID, "main"),
        FabricItemGroup.builder()
            .displayName(Text.translatable("itemGroup.tolerantcraft.main"))
            .icon(() -> new ItemStack(RAINBOW_GRENADE))
            .entries((ctx, e) -> {
                e.add(APOLOGY_CAMERA);
                e.add(CANCEL_MEGAPHONE);
                e.add(RAINBOW_GRENADE);
                e.add(GLITTER_CANNON);
                e.add(ECO_BIKE);
                e.add(VEGAN_SWORD);
                e.add(TINFOIL_BEANIE);
                e.add(PRONOUN_BADGE);
                e.add(THERAPY_PLUSHIE);
                e.add(ELECTRIC_FURNACE_WAND);
                e.add(CARBON_CERTIFICATE);
                e.add(TOMATO_SOUP_CAN);
                e.add(SOY_LATTE);
                e.add(TOFU_STEAK);
                e.add(ORGANIC_AVOCADO);
                e.add(ECO_COIN);
                e.add(ModBlocks.SOLAR_PANEL);
                e.add(ModBlocks.SAFE_SPACE_BLOCK);
                e.add(ModBlocks.RAINBOW_BLOCK);
                e.add(ModBlocks.RECYCLING_BIN);
                e.add(ECO_ACTIVIST_SPAWN_EGG);
                e.add(HR_INSPECTOR_SPAWN_EGG);
                e.add(CANCEL_MOB_SPAWN_EGG);
                e.add(PRIDE_FLOAT_SPAWN_EGG);
                e.add(SOY_GOLEM_SPAWN_EGG);
            }).build()
    );

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(TolerantCraftMod.MOD_ID, name), item);
    }

    public static void register() {}

    public static class TooltipItem extends Item {
        private final String tip;
        public TooltipItem(Settings s, String tip) { super(s); this.tip = tip; }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal(tip).formatted(Formatting.GRAY));
        }
    }

    public static class BeanieArmorItem extends ArmorItem {
        public BeanieArmorItem(ArmorMaterial m, Type t, Settings s) { super(m, t, s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("Защищает от томатного супа и криков Твиттера!").formatted(Formatting.GREEN));
        }
    }

    // 1. Камера для извинений: обнуляет Отмену, снимает скандал и разгоняет Отменятелей!
    public static class ApologyCameraItem extends Item {
        public ApologyCameraItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: записать видео с извинениями — снимает Отмену и скандалы!").formatted(Formatting.AQUA));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                ChaosManager.recordApologyVideo(sp);
                user.getItemCooldownManager().set(this, 160);
            }
            return TypedActionResult.success(user.getStackInHand(hand));
        }
    }

    // 2. Тыквенный раф на овсяном
    public static class SoyLatteItem extends Item {
        public SoyLatteItem(Settings s) { super(s); }
        @Override public UseAction getUseAction(ItemStack stack) { return UseAction.DRINK; }
        @Override public int getMaxUseTime(ItemStack stack) { return 26; }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("Скорость II, Спешка II и -12% Углеродного следа!").formatted(Formatting.GOLD));
        }
        @Override public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 1));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 400, 1));
                ChaosManager.addCarbon(sp, -12);
                sp.sendMessage(Text.literal("[ОВСЯНЫЙ РАФ] Максимально продуктивный вайб! Углерод -12%!").formatted(Formatting.GOLD), true);
            }
            return super.finishUsing(stack, world, user);
        }
    }

    // 3. Веганский тофу-стейк
    public static class TofuSteakItem extends Item {
        public TofuSteakItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("100% соевый белок! Углерод -6%, одобрено Веган-полицией.").formatted(Formatting.GREEN));
        }
        @Override public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                ChaosManager.addCarbon(sp, -6);
            }
            return super.finishUsing(stack, world, user);
        }
    }

    // 4. Мегафон отмены: отменяет мобов на дистанции 24 блока!
    public static class CancelMegaphoneItem extends Item {
        public CancelMegaphoneItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: луч отмены! Сбивает Отменятелей и пугает врагов!").formatted(Formatting.RED));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && world instanceof ServerWorld sw) {
                Vec3d start = user.getEyePos();
                Vec3d dir = user.getRotationVector().normalize();
                int hits = 0;
                for (double d = 1.5; d <= 24.0; d += 1.2) {
                    Vec3d p = start.add(dir.multiply(d));
                    sw.spawnParticles(new DustParticleEffect(new Vector3f(0.2f, 0.85f, 1.0f), 1.4f), p.x, p.y, p.z, 3, 0.15, 0.15, 0.15, 0.02);
                    Box box = new Box(p.x - 1.5, p.y - 1.5, p.z - 1.5, p.x + 1.5, p.y + 1.5, p.z + 1.5);
                    for (Entity e : sw.getOtherEntities(user, box)) {
                        if (e instanceof LivingEntity le && !(e instanceof EnderDragonEntity)) {
                            le.damage(sw.getDamageSources().magic(), e.getType() == ModEntities.CANCEL_MOB ? 22.0f : 6.0f);
                            le.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
                            le.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1));
                            le.addVelocity(dir.x * 1.4, 0.45, dir.z * 1.4);
                            le.velocityModified = true;
                            if (le instanceof MobEntity m) m.setTarget(null);
                            hits++;
                        }
                    }
                }
                sw.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.5f, 1.9f);
                if (hits > 0) user.sendMessage(Text.literal("[МЕГАФОН] Вы отменили мобов: " + hits + "! Они убегают в слезах!").formatted(Formatting.AQUA, Formatting.BOLD), true);
                stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
                user.getItemCooldownManager().set(this, 30);
            }
            return TypedActionResult.success(stack);
        }
    }

    // 5. Гендер-пати хлопушка (радужный салют + подкидывание врагов + покраска травы)
    public static class RainbowGrenadeItem extends Item {
        public RainbowGrenadeItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: мега-взрыв блёсток и радуги! Подкидывает врагов!").formatted(Formatting.LIGHT_PURPLE));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && world instanceof ServerWorld sw) {
                Vec3d center = user.getPos().add(user.getRotationVector().normalize().multiply(4.0));
                Vector3f[] cols = {
                    new Vector3f(1f, 0.25f, 0.35f), new Vector3f(1f, 0.65f, 0.2f),
                    new Vector3f(1f, 0.92f, 0.25f), new Vector3f(0.25f, 0.9f, 0.45f),
                    new Vector3f(0.25f, 0.6f, 1f), new Vector3f(0.7f, 0.3f, 1f)
                };
                for (Vector3f c : cols) {
                    sw.spawnParticles(new DustParticleEffect(c, 2.2f), center.x, center.y + 1.0, center.z, 18, 2.4, 1.6, 2.4, 0.08);
                }
                sw.playSound(null, BlockPos.ofFloored(center), SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, SoundCategory.PLAYERS, 1.5f, 1.0f);
                Box area = new Box(center.x - 6, center.y - 3, center.z - 6, center.x + 6, center.y + 5, center.z + 6);
                for (Entity e : sw.getOtherEntities(user, area)) {
                    if (e instanceof LivingEntity le && !(e instanceof EnderDragonEntity)) {
                        le.addVelocity(0, 1.05, 0);
                        le.velocityModified = true;
                        le.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0));
                        le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
                    }
                }
                user.sendMessage(Text.literal("[ГЕНДЕР-ПАТИ!] БАБАХ! Всё в блёстках и радуге!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), true);
                if (!user.isCreative()) stack.decrement(1);
                user.getItemCooldownManager().set(this, 30);
            }
            return TypedActionResult.success(stack);
        }
    }

    // 6. Электросамокат: рывок вперёд со звонком и нулевыми выбросами!
    public static class EcoBikeItem extends Item {
        public EcoBikeItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: эко-рывок на электросамокате! 0% выбросов!").formatted(Formatting.GREEN));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                Vec3d dir = sp.getRotationVector().normalize();
                sp.setVelocity(dir.x * 1.45, Math.max(0.35, dir.y * 0.6 + 0.25), dir.z * 1.45);
                sp.velocityModified = true;
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 80, 2));
                ChaosManager.addCarbon(sp, -2);
                world.playSound(null, sp.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.0f, 1.9f);
                sp.sendMessage(Text.literal("*ДЗЫНЬ-ДЗЫНЬ!* Посторонитесь, я на электросамокате!").formatted(Formatting.GREEN), true);
                stack.damage(1, sp, p -> p.sendToolBreakStatus(hand));
                sp.getItemCooldownManager().set(this, 45);
            }
            return TypedActionResult.success(stack);
        }
    }

    // 7. Меч из переработанного картона (эко-одобрен, супер-откидывание)
    public static class VeganSwordItem extends SwordItem {
        public VeganSwordItem(ToolMaterial m, int dmg, float spd, Settings s) { super(m, dmg, spd, s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("100% вторсырьё! Не повышает Отмену, мощно откидывает!").formatted(Formatting.GREEN));
        }
        @Override public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (!attacker.getWorld().isClient && !(target instanceof EnderDragonEntity)) {
                Vec3d kb = attacker.getRotationVector().normalize().multiply(1.4).add(0, 0.35, 0);
                target.addVelocity(kb.x, kb.y, kb.z);
                target.velocityModified = true;
            }
            return super.postHit(stack, target, attacker);
        }
    }

    // 8. Углеродный сертификат: обнуляет углеродный след и успокаивает Эко-активистов!
    public static class CarbonCertificateItem extends Item {
        public CarbonCertificateItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: официальный откуп! Обнуляет Углеродный след до 0%!").formatted(Formatting.YELLOW));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                ChaosManager.resetCarbonWithCertificate(sp);
                if (!sp.isCreative()) stack.decrement(1);
                sp.getItemCooldownManager().set(this, 40);
            }
            return TypedActionResult.success(stack);
        }
    }

    // 9. Блёсткомёт Прайда: заставляет мобов вокруг танцевать с сердечками!
    public static class GlitterCannonItem extends Item {
        public GlitterCannonItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: залп блёсток! Враги 8 сек танцуют и не атакуют!").formatted(Formatting.LIGHT_PURPLE));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                ChaosManager.triggerGlitterDance(sp, sp.getServerWorld());
                stack.damage(1, sp, p -> p.sendToolBreakStatus(hand));
                sp.getItemCooldownManager().set(this, 100);
            }
            return TypedActionResult.success(stack);
        }
    }

    // 10. Банка томатного супа (ответный удар по мобам!)
    public static class TomatoSoupCanItem extends Item {
        public TomatoSoupCanItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: вылить томатный суп на врагов впереди (Слепота + Замедление)!").formatted(Formatting.RED));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && world instanceof ServerWorld sw) {
                Vec3d targetPos = user.getPos().add(user.getRotationVector().normalize().multiply(5.0));
                sw.spawnParticles(new DustParticleEffect(new Vector3f(0.95f, 0.25f, 0.1f), 2.0f),
                    targetPos.x, targetPos.y + 1.0, targetPos.z, 35, 2.0, 1.0, 2.0, 0.05);
                sw.playSound(null, BlockPos.ofFloored(targetPos), SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.PLAYERS, 1.4f, 0.8f);
                Box area = new Box(targetPos.x - 4, targetPos.y - 2, targetPos.z - 4, targetPos.x + 4, targetPos.y + 3, targetPos.z + 4);
                for (Entity e : sw.getOtherEntities(user, area)) {
                    if (e instanceof LivingEntity le && !(e instanceof EnderDragonEntity)) {
                        le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 3));
                        le.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                    }
                }
                if (!user.isCreative()) stack.decrement(1);
                user.getItemCooldownManager().set(this, 25);
            }
            return TypedActionResult.success(stack);
        }
    }

    // 11. Органический авокадо (имба-хил вегана)
    public static class OrganicAvocadoItem extends Item {
        public OrganicAvocadoItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("Элитный суперфуд: Поглощение II, Регенерация II и -20% Углерода!").formatted(Formatting.GREEN));
        }
        @Override public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 1));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
                ChaosManager.addCarbon(sp, -20);
                sp.sendMessage(Text.literal("[АВОКАДО-ТОСТ] Сила суперфуда! Здоровье и эко-карма на максимуме!").formatted(Formatting.GREEN, Formatting.BOLD), true);
            }
            return super.finishUsing(stack, world, user);
        }
    }

    // 12. Плюшевый антистресс-акулёнок (Blåhaj!)
    public static class TherapyPlushieItem extends Item {
        public TherapyPlushieItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: обнять плюшевого акулёнка! Снимает стресс, дебаффы и лечит 3 сердца.").formatted(Formatting.AQUA));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                sp.heal(6.0f);
                sp.removeStatusEffect(StatusEffects.NAUSEA);
                sp.removeStatusEffect(StatusEffects.BLINDNESS);
                sp.removeStatusEffect(StatusEffects.WEAKNESS);
                sp.removeStatusEffect(StatusEffects.MINING_FATIGUE);
                ChaosManager.addCancel(sp, -10);
                sp.getServerWorld().spawnParticles(ParticleTypes.HEART, sp.getX(), sp.getY() + 1.3, sp.getZ(), 10, 0.5, 0.5, 0.5, 0.05);
                world.playSound(null, sp.getBlockPos(), SoundEvents.BLOCK_WOOL_STEP, SoundCategory.PLAYERS, 1.2f, 1.6f);
                sp.sendMessage(Text.literal("[АКУЛЁНОК] Обнимашки с плюшевой акулой! Менталочка восстановлена!").formatted(Formatting.AQUA, Formatting.BOLD), true);
                sp.getItemCooldownManager().set(this, 160);
            }
            return TypedActionResult.success(user.getStackInHand(hand));
        }
    }

    // 13. Индукционный эко-разжигатель: плавит руду/картошку в левой руке с 0% углерода!
    public static class ElectricFurnaceWandItem extends Item {
        public ElectricFurnaceWandItem(Settings s) { super(s); }
        @Override public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext ctx) {
            tooltip.add(Text.literal("ПКМ: эко-плавка руды/картошки/глины из левой руки без угля!").formatted(Formatting.AQUA));
        }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack wand = user.getStackInHand(hand);
            ItemStack off = user.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                Item result = null;
                if (off.isOf(Items.RAW_IRON)) result = Items.IRON_INGOT;
                else if (off.isOf(Items.RAW_GOLD)) result = Items.GOLD_INGOT;
                else if (off.isOf(Items.RAW_COPPER)) result = Items.COPPER_INGOT;
                else if (off.isOf(Items.POTATO)) result = Items.BAKED_POTATO;
                else if (off.isOf(Items.SAND)) result = Items.GLASS;
                else if (off.isOf(Items.COBBLESTONE)) result = Items.STONE;
                else if (off.isOf(Items.KELP)) result = Items.DRIED_KELP;

                if (result == null) {
                    sp.sendMessage(Text.literal("[ЭКО-ПЛАВКА] Возьми в левую руку сырое железо/золото/медь, картошку, песок или булыжник!").formatted(Formatting.YELLOW), true);
                    return TypedActionResult.fail(wand);
                }
                int count = Math.min(4, off.getCount());
                off.decrement(count);
                sp.getInventory().offerOrDrop(new ItemStack(result, count));
                world.playSound(null, sp.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.1f, 1.8f);
                sp.getServerWorld().spawnParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 1.2, sp.getZ(), 12, 0.4, 0.4, 0.4, 0.05);
                sp.sendMessage(Text.literal("[ЭКО-ПЛАВКА] Переплавлено x" + count + " без вреда для озонового слоя!").formatted(Formatting.AQUA), true);
                wand.damage(1, sp, p -> p.sendToolBreakStatus(hand));
                sp.getItemCooldownManager().set(this, 15);
            }
            return TypedActionResult.success(wand);
        }
    }
}
