package com.tolerantcraft;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class ModCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("tolerant")
                .requires(src -> src.hasPermissionLevel(2))
                .then(literal("kit").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.APOLOGY_CAMERA));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.CANCEL_MEGAPHONE));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.RAINBOW_GRENADE, 6));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.GLITTER_CANNON));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.ECO_BIKE));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.VEGAN_SWORD));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.TINFOIL_BEANIE));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.PRONOUN_BADGE));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.THERAPY_PLUSHIE));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.ELECTRIC_FURNACE_WAND));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.CARBON_CERTIFICATE, 3));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.TOMATO_SOUP_CAN, 4));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.SOY_LATTE, 4));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.TOFU_STEAK, 8));
                    p.getInventory().offerOrDrop(new ItemStack(ModItems.ORGANIC_AVOCADO, 2));
                    p.getInventory().offerOrDrop(new ItemStack(ModBlocks.SOLAR_PANEL, 2));
                    p.getInventory().offerOrDrop(new ItemStack(ModBlocks.SAFE_SPACE_BLOCK, 2));
                    p.getInventory().offerOrDrop(new ItemStack(ModBlocks.RAINBOW_BLOCK, 8));
                    p.getInventory().offerOrDrop(new ItemStack(ModBlocks.RECYCLING_BIN, 1));
                    p.sendMessage(Text.literal("[TolerantCraft] Выдан полный набор инклюзивного выживальщика!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
                    return 1;
                }))
                .then(literal("order").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    ChaosManager.issueOrder(p, p.getServerWorld(), ChaosManager.getState(p));
                    return 1;
                }))
                .then(literal("reset").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    ChaosManager.PlayerState st = ChaosManager.getState(p);
                    st.carbonFootprint = 0;
                    st.cancelIndex = 0;
                    st.activeOrder = ChaosManager.OrderType.NONE;
                    st.scandalTicks = 0;
                    st.noMeatTicks = 0;
                    p.sendMessage(Text.literal("[TolerantCraft] Углерод и Отмена сброшены до 0%!").formatted(Formatting.GREEN), false);
                    return 1;
                }))
                .then(literal("phase")
                    .then(argument("num", IntegerArgumentType.integer(0, 3)).executes(ctx -> {
                        ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        int num = IntegerArgumentType.getInteger(ctx, "num");
                        ChaosManager.getState(p).forcedPhase = num;
                        p.sendMessage(Text.literal("[TolerantCraft] Фаза: " + (num == 0 ? "АВТО" : num)).formatted(Formatting.GOLD), false);
                        return 1;
                    })))
                .then(literal("stats")
                    .then(argument("carbon", IntegerArgumentType.integer(0, 100))
                        .then(argument("cancel", IntegerArgumentType.integer(0, 100)).executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            ChaosManager.PlayerState st = ChaosManager.getState(p);
                            st.carbonFootprint = IntegerArgumentType.getInteger(ctx, "carbon");
                            st.cancelIndex = IntegerArgumentType.getInteger(ctx, "cancel");
                            p.sendMessage(Text.literal("[TolerantCraft] Углерод=" + st.carbonFootprint + "%, Отмена=" + st.cancelIndex + "%").formatted(Formatting.AQUA), false);
                            return 1;
                        }))))
                .then(literal("spawn")
                    .then(argument("mob", StringArgumentType.word())
                        .suggests((ctx, b) -> {
                            b.suggest("eco_activist");
                            b.suggest("hr_inspector");
                            b.suggest("cancel_mob");
                            b.suggest("pride_float");
                            b.suggest("soy_golem");
                            return b.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            String mob = StringArgumentType.getString(ctx, "mob").toLowerCase(Locale.ROOT);
                            switch (mob) {
                                case "eco_activist" -> ChaosManager.spawnCustomEntity(ModEntities.ECO_ACTIVIST, p, p.getServerWorld(), 5.0);
                                case "hr_inspector" -> ChaosManager.spawnCustomEntity(ModEntities.HR_INSPECTOR, p, p.getServerWorld(), 5.0);
                                case "cancel_mob" -> ChaosManager.spawnCustomEntity(ModEntities.CANCEL_MOB, p, p.getServerWorld(), 5.0);
                                case "pride_float" -> ChaosManager.spawnCustomEntity(ModEntities.PRIDE_FLOAT, p, p.getServerWorld(), 6.0);
                                case "soy_golem" -> ChaosManager.spawnCustomEntity(ModEntities.SOY_GOLEM, p, p.getServerWorld(), 5.0);
                                default -> {
                                    p.sendMessage(Text.literal("Доступны: eco_activist, hr_inspector, cancel_mob, pride_float, soy_golem").formatted(Formatting.RED), false);
                                    return 0;
                                }
                            }
                            return 1;
                        })))
                .then(literal("event")
                    .then(argument("name", StringArgumentType.word())
                        .suggests((ctx, b) -> {
                            for (EventDirector.ChaosEvent ev : EventDirector.ChaosEvent.values()) {
                                b.suggest(ev.name().toLowerCase(Locale.ROOT));
                            }
                            return b.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            String raw = StringArgumentType.getString(ctx, "name").toUpperCase(Locale.ROOT);
                            try {
                                EventDirector.ChaosEvent ev = EventDirector.ChaosEvent.valueOf(raw);
                                EventDirector.runEvent(ev, p, p.getServerWorld(), ChaosManager.getState(p));
                                return 1;
                            } catch (IllegalArgumentException e) {
                                p.sendMessage(Text.literal("Неизвестное событие! Используй Tab для списка.").formatted(Formatting.RED), false);
                                return 0;
                            }
                        })))
            );
        });
    }
}
