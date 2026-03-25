package com.tino.hardcore;

import net.fabricmc.api.ModInitializer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.server.permissions.Permissions;

public class HardcoreTimeBasedLives implements ModInitializer {
	public static final String MOD_ID = "hardcore-time-based-lives";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Loading Hardcore Time Based Lives");
		ModConfig.get(); // Init config
		HardcoreManager.register();
		TickHandler.register();

		net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT
				.register((dispatcher, registryAccess, environment) -> {
					dispatcher.register(net.minecraft.commands.Commands.literal("hardcore")
							.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
							.then(net.minecraft.commands.Commands.literal("set")
									.then(net.minecraft.commands.Commands
											.argument("player",
													net.minecraft.commands.arguments.EntityArgument.player())
											.then(net.minecraft.commands.Commands.literal("deathTimer")
													.then(net.minecraft.commands.Commands
															.argument("seconds",
																	com.mojang.brigadier.arguments.IntegerArgumentType
																			.integer(0))
															.executes(context -> {
																ServerPlayer player = net.minecraft.commands.arguments.EntityArgument
																		.getPlayer(context, "player");
																int seconds = com.mojang.brigadier.arguments.IntegerArgumentType
																		.getInteger(context, "seconds");

																// Set to NOW + Seconds
																long target = System.currentTimeMillis()
																		+ (seconds * 1000L);

																if (seconds == 0 && player.gameMode
																		.getGameModeForPlayer() == net.minecraft.world.level.GameType.SPECTATOR) {
																	target = System.currentTimeMillis() + 1;
																}

																((ServerPlayerDevice) player).setRespawnTime(target);
																context.getSource()
																		.sendSuccess(
																				() -> Component.literal(
																						"Set respawn timer for "
																								+ player.getName()
																										.getString()
																								+ " to " + seconds
																								+ " seconds from now"),
																				true);
																return 1;
															})))
											.then(net.minecraft.commands.Commands.literal("globalPenalty")
													.then(net.minecraft.commands.Commands
															.argument("ticks",
																	com.mojang.brigadier.arguments.IntegerArgumentType
																			.integer(0))
															.executes(context -> {
																int ticks = com.mojang.brigadier.arguments.IntegerArgumentType
																		.getInteger(context, "ticks");
																HardcoreGlobalState
																		.getServerState(context.getSource().getServer())
																		.setGlobalPenalty(ticks);
																context.getSource()
																		.sendSuccess(
																				() -> Component.literal(
																						"Set server-wide global penalty to "
																								+ ticks),
																				true);
																return 1;
															})))
											.then(net.minecraft.commands.Commands.literal("personalPenalty")
													.then(net.minecraft.commands.Commands
															.argument("ticks",
																	com.mojang.brigadier.arguments.IntegerArgumentType
																			.integer(0))
															.executes(context -> {
																ServerPlayer player = net.minecraft.commands.arguments.EntityArgument
																		.getPlayer(context, "player");
																int ticks = com.mojang.brigadier.arguments.IntegerArgumentType
																		.getInteger(context, "ticks");
																((ServerPlayerDevice) player).setPersonalPenalty(ticks);
																context.getSource()
																		.sendSuccess(
																				() -> Component.literal(
																						"Set personal penalty for "
																								+ player.getName()
																										.getString()
																								+ " to " + ticks),
																				true);
																return 1;
															})))
											.then(net.minecraft.commands.Commands.literal("isHollowed")
													.then(net.minecraft.commands.Commands
															.argument("value",
																	com.mojang.brigadier.arguments.BoolArgumentType
																			.bool())
															.executes(context -> {
																ServerPlayer player = net.minecraft.commands.arguments.EntityArgument
																		.getPlayer(context, "player");
																boolean val = com.mojang.brigadier.arguments.BoolArgumentType
																		.getBool(context, "value");
																HollowedManager.setHollowedStatus(player, val);
																context.getSource()
																		.sendSuccess(() -> Component
																				.literal("Set Hollowed status for "
																						+ player.getName().getString()
																						+ " to " + val),
																				true);
																return 1;
															})))))
							.then(net.minecraft.commands.Commands.literal("get")
									.then(net.minecraft.commands.Commands
											.argument("player",
													net.minecraft.commands.arguments.EntityArgument.player())
											.executes(context -> {
												ServerPlayer player = net.minecraft.commands.arguments.EntityArgument
														.getPlayer(context, "player");
												ServerPlayerDevice device = (ServerPlayerDevice) player;
												long remaining = Math.max(0,
														device.getRespawnTime() - System.currentTimeMillis());
												int globalPenalty = HardcoreGlobalState
														.getServerState(context.getSource().getServer())
														.getGlobalPenalty();
												context.getSource().sendSuccess(() -> Component.literal(
														"Data for " + player.getName().getString() + ":\n" +
																"RespawnTime: " + device.getRespawnTime() + " (In: "
																+ (remaining / 1000) + "s)\n" +
																"GlobalPenalty: " + globalPenalty + "\n" +
																"PersonalPenalty: " + device.getPersonalPenalty() + "\n"
																+
																"IsHollowed: " + device.isHollowed()),
														false);
												return 1;
											}))));

					dispatcher.register(net.minecraft.commands.Commands.literal("splittime")
							.then(net.minecraft.commands.Commands
									.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
									.executes(context -> {
										ServerPlayer executor = context.getSource().getPlayerOrException();
										ServerPlayer target = net.minecraft.commands.arguments.EntityArgument
												.getPlayer(context, "target");

										if (executor == target) {
											context.getSource().sendFailure(
													Component.literal("You cannot split time with yourself."));
											return 0;
										}
										if (executor.gameMode
												.getGameModeForPlayer() == net.minecraft.world.level.GameType.SPECTATOR) {
											context.getSource().sendFailure(Component
													.literal("You cannot sacrifice yourself while already dead."));
											return 0;
										}
										if (target.gameMode
												.getGameModeForPlayer() != net.minecraft.world.level.GameType.SPECTATOR) {
											context.getSource().sendFailure(Component.literal("Target is not dead."));
											return 0;
										}

										ServerPlayerDevice targetDevice = (ServerPlayerDevice) target;
										long targetRemaining = targetDevice.getRespawnTime()
												- System.currentTimeMillis();
										if (targetRemaining <= 0) {
											context.getSource()
													.sendFailure(Component.literal("Target has no remaining time."));
											return 0;
										}

										long halfTime = targetRemaining / 2;

										context.getSource().getServer().getPlayerList().broadcastSystemMessage(
												Component.literal("§e" + executor.getName().getString()
														+ " sacrificed themselves to split the death timer of "
														+ target.getName().getString() + "!"),
												false);

										// Kill executor (this fires HardcoreManager.onAllowDeath instantly)
										executor.kill((net.minecraft.server.level.ServerLevel) executor.level());

										// Immediately override the time set by onAllowDeath
										((ServerPlayerDevice) executor)
												.setRespawnTime(System.currentTimeMillis() + halfTime);
										targetDevice.setRespawnTime(System.currentTimeMillis() + halfTime);

										// Revert the global penalty that was just added by onAllowDeath
										HardcoreGlobalState globalState = HardcoreGlobalState
												.getServerState(context.getSource().getServer());
										int penaltyAdd = ModConfig.get().globalPenaltyAdd * 20;
										globalState.setGlobalPenalty(
												Math.max(0, globalState.getGlobalPenalty() - penaltyAdd));

										return 1;
									})));

					dispatcher.register(net.minecraft.commands.Commands.literal("reducetime")
							.then(net.minecraft.commands.Commands
									.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
									.executes(context -> {
										ServerPlayer executor = context.getSource().getPlayerOrException();
										ServerPlayer target = net.minecraft.commands.arguments.EntityArgument
												.getPlayer(context, "target");

										if (executor.gameMode
												.getGameModeForPlayer() == net.minecraft.world.level.GameType.SPECTATOR) {
											context.getSource()
													.sendFailure(Component.literal("You cannot do this while dead."));
											return 0;
										}
										if (target.gameMode
												.getGameModeForPlayer() != net.minecraft.world.level.GameType.SPECTATOR) {
											context.getSource().sendFailure(Component.literal("Target is not dead."));
											return 0;
										}

										net.minecraft.world.item.ItemStack mainHand = executor.getMainHandItem();
										if (!mainHand.is(net.minecraft.world.item.Items.HEAVY_CORE)) {
											context.getSource().sendFailure(Component
													.literal("You must be holding a Heavy Core in your main hand."));
											return 0;
										}

										mainHand.shrink(1);
										long reductionMillis = ModConfig.get().coreReductionValue * 1000L;
										ServerPlayerDevice targetDevice = (ServerPlayerDevice) target;
										long newTime = targetDevice.getRespawnTime() - reductionMillis;
										if (newTime <= System.currentTimeMillis()) {
											newTime = System.currentTimeMillis() + 1;
										}
										targetDevice.setRespawnTime(newTime);

										context.getSource()
												.sendSuccess(
														() -> Component.literal("Reduced "
																+ target.getName().getString() + "'s timer by "
																+ ModConfig.get().coreReductionValue + " seconds."),
														false);
										target.sendSystemMessage(
												Component.literal("§a" + executor.getName().getString()
														+ " used a Heavy Core to reduce your respawn timer by "
														+ ModConfig.get().coreReductionValue + " seconds!"),
												false);
										return 1;
									})));

					dispatcher.register(net.minecraft.commands.Commands.literal("globaltimer")
							.executes(context -> {
								HardcoreGlobalState globalState = HardcoreGlobalState
										.getServerState(context.getSource().getServer());
								int globalPenaltyTicks = globalState.getGlobalPenalty();
								int globalPenaltySeconds = globalPenaltyTicks / 20;

								// Format into nice HH:MM:SS
								int hours = globalPenaltySeconds / 3600;
								int minutes = (globalPenaltySeconds % 3600) / 60;
								int seconds = globalPenaltySeconds % 60;

								String formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds);

								context.getSource().sendSuccess(
										() -> Component.literal("§eThe current Global Death Penalty adds §c"
												+ formattedTime + "§e to base respawn times."),
										false);
								return 1;
							}));

					dispatcher.register(net.minecraft.commands.Commands.literal("bounty")
							.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
							.then(net.minecraft.commands.Commands.literal("set")
									.then(net.minecraft.commands.Commands
											.argument("target",
													net.minecraft.commands.arguments.EntityArgument.player())
											.then(net.minecraft.commands.Commands
													.argument("time",
															com.mojang.brigadier.arguments.IntegerArgumentType
																	.integer(1))
													.then(net.minecraft.commands.Commands
															.argument("unit",
																	com.mojang.brigadier.arguments.StringArgumentType
																			.word())
															.suggests((context, builder) -> {
																builder.suggest("seconds");
																builder.suggest("hours");
																builder.suggest("days");
																return builder.buildFuture();
															})
															.executes(context -> {
																ServerPlayer target = net.minecraft.commands.arguments.EntityArgument
																		.getPlayer(context, "target");
																int time = com.mojang.brigadier.arguments.IntegerArgumentType
																		.getInteger(context, "time");
																String unit = com.mojang.brigadier.arguments.StringArgumentType
																		.getString(context, "unit");

																long multiplierTicks;
																switch (unit.toLowerCase()) {
																	case "seconds":
																		multiplierTicks = 20L;
																		break;
																	case "hours":
																		multiplierTicks = 20L * 60 * 60;
																		break;
																	case "days":
																		multiplierTicks = 20L * 60 * 60 * 24;
																		break;
																	default:
																		context.getSource()
																				.sendFailure(Component.literal(
																						"Invalid unit. Use seconds, hours, or days."));
																		return 0;
																}
																int addedTicks = (int) (time * multiplierTicks);

																ServerPlayerDevice targetDevice = (ServerPlayerDevice) target;
																targetDevice.setPersonalPenalty(
																		targetDevice.getPersonalPenalty() + addedTicks);
																HollowedManager.setHollowedStatus(target, true);

																context.getSource().getServer().getPlayerList()
																		.broadcastSystemMessage(
																				Component.literal(
																						"§c[BOUNTY] A bounty has been placed on "
																								+ target.getName()
																										.getString()
																								+ " making them Hollowed!"),
																				false);
																return 1;
															}))))));
				});
	}
}