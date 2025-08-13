package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MarMod implements ModInitializer {
	public static final String MOD_ID = "marmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world from MarMod!");
		LOGGER.info("Running on Java version: " + System.getProperty("java.version"));

		// Register pickaxe modifications
		registerPickaxeEvents();

		LOGGER.info("MarMod pickaxe modifications loaded!");
	}

	private void registerPickaxeEvents() {
		// Register block breaking event to add special pickaxe abilities
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			ItemStack heldItem = player.getMainHandStack();
			if (heldItem.getItem() instanceof PickaxeItem) {
				handleEnhancedPickaxeBreak(world, player, pos, state, heldItem);
			}
		});
	}

	private void handleEnhancedPickaxeBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, ItemStack pickaxe) {
		if (world.isClient) return;

		// Enhanced mining effects
		if (isStoneType(state)) {
			// Chance for bonus stone drops
			if (world.random.nextFloat() < 0.3f) { // 30% chance
				dropBonusStone(world, pos, state);
				playEnhancedMiningSound(world, pos, player);

				if (player instanceof ServerPlayerEntity serverPlayer) {
					serverPlayer.sendMessage(
						Text.literal("Enhanced Mining!").formatted(Formatting.GOLD),
						true // Show in action bar
					);
				}
			}
		}

		// Auto-smelt feature for iron and gold ores
		if (shouldAutoSmelt(state) && world.random.nextFloat() < 0.5f) { // 50% chance
			handleAutoSmelt(world, pos, state, player);
		}

		// Vein mining for diamond and netherite pickaxes
		if (isHighTierPickaxe(pickaxe) && isOreBlock(state) && world.random.nextFloat() < 0.2f) {
			handleVeinMining(world, player, pos, state, pickaxe);
		}
	}

	private boolean isHighTierPickaxe(ItemStack pickaxe) {
		Item item = pickaxe.getItem();
		return item == Items.DIAMOND_PICKAXE || item == Items.NETHERITE_PICKAXE;
	}

	private boolean isStoneType(BlockState state) {
		return state.isOf(Blocks.STONE) ||
			   state.isOf(Blocks.COBBLESTONE) ||
			   state.isOf(Blocks.DEEPSLATE) ||
			   state.isOf(Blocks.COBBLED_DEEPSLATE);
	}

	private void dropBonusStone(World world, BlockPos pos, BlockState state) {
		// Drop an extra stone/cobblestone
		ItemStack bonusItem = new ItemStack(state.getBlock().asItem());
		world.spawnEntity(new net.minecraft.entity.ItemEntity(
			world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, bonusItem
		));
	}

	private void playEnhancedMiningSound(World world, BlockPos pos, PlayerEntity player) {
		world.playSound(
			null, pos,
			SoundEvents.BLOCK_ANVIL_USE,
			SoundCategory.PLAYERS,
			0.3f, 1.5f
		);
	}

	private boolean shouldAutoSmelt(BlockState state) {
		return state.isOf(Blocks.IRON_ORE) ||
			   state.isOf(Blocks.DEEPSLATE_IRON_ORE) ||
			   state.isOf(Blocks.GOLD_ORE) ||
			   state.isOf(Blocks.DEEPSLATE_GOLD_ORE) ||
			   state.isOf(Blocks.COPPER_ORE) ||
			   state.isOf(Blocks.DEEPSLATE_COPPER_ORE);
	}

	private void handleAutoSmelt(World world, BlockPos pos, BlockState state, PlayerEntity player) {
		ItemStack smeltedItem = getSmeltedResult(state);
		if (!smeltedItem.isEmpty()) {
			world.spawnEntity(new net.minecraft.entity.ItemEntity(
				world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, smeltedItem
			));

			// Play smelting sound
			world.playSound(
				null, pos,
				SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE,
				SoundCategory.BLOCKS,
				0.5f, 1.0f
			);

			if (player instanceof ServerPlayerEntity serverPlayer) {
				serverPlayer.sendMessage(
					Text.literal("Auto-Smelted!").formatted(Formatting.AQUA),
					true
				);
			}
		}
	}

	private ItemStack getSmeltedResult(BlockState state) {
		if (state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE)) {
			return new ItemStack(Items.IRON_INGOT);
		} else if (state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE)) {
			return new ItemStack(Items.GOLD_INGOT);
		} else if (state.isOf(Blocks.COPPER_ORE) || state.isOf(Blocks.DEEPSLATE_COPPER_ORE)) {
			return new ItemStack(Items.COPPER_INGOT);
		}
		return ItemStack.EMPTY;
	}

	private void handleVeinMining(World world, PlayerEntity player, BlockPos pos, BlockState state, ItemStack pickaxe) {
		if (world.isClient) return;

		// Vein mining for ores only
		veinMineAdjacent(world, player, pos, state, pickaxe, 0, 3); // Max 3 additional blocks

		if (player instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.sendMessage(
				Text.literal("Vein Mining Activated!").formatted(Formatting.LIGHT_PURPLE),
				true
			);
		}
	}

	private boolean isOreBlock(BlockState state) {
		return state.isOf(Blocks.COAL_ORE) || state.isOf(Blocks.DEEPSLATE_COAL_ORE) ||
			   state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE) ||
			   state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE) ||
			   state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE) ||
			   state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE) ||
			   state.isOf(Blocks.COPPER_ORE) || state.isOf(Blocks.DEEPSLATE_COPPER_ORE) ||
			   state.isOf(Blocks.LAPIS_ORE) || state.isOf(Blocks.DEEPSLATE_LAPIS_ORE) ||
			   state.isOf(Blocks.REDSTONE_ORE) || state.isOf(Blocks.DEEPSLATE_REDSTONE_ORE);
	}

	private void veinMineAdjacent(World world, PlayerEntity player, BlockPos centerPos, BlockState targetState, ItemStack pickaxe, int depth, int maxDepth) {
		if (depth >= maxDepth) return;

		// Check adjacent blocks (6 directions)
		BlockPos[] adjacent = {
			centerPos.up(), centerPos.down(),
			centerPos.north(), centerPos.south(),
			centerPos.east(), centerPos.west()
		};

		for (BlockPos adjPos : adjacent) {
			BlockState adjState = world.getBlockState(adjPos);
			if (adjState.getBlock() == targetState.getBlock() && !world.isAir(adjPos)) {
				// Break the adjacent block
				world.breakBlock(adjPos, true, player);

				// Recursive vein mining (limited depth)
				if (depth < maxDepth - 1) {
					veinMineAdjacent(world, player, adjPos, targetState, pickaxe, depth + 1, maxDepth);
				}
			}
		}
	}
}
