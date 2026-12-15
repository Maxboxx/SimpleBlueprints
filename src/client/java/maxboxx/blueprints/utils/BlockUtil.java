package maxboxx.blueprints.utils;

import maxboxx.blueprints.SimpleBlueprints;
import maxboxx.blueprints.data.Settings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;

public class BlockUtil {
	public enum PlaceMode {
		EVERYTHING,
		IN_AIR,
		BLOCKS;

		public Component asText() {
			return switch (this) {
				case EVERYTHING -> Txt.key("paste_mode.everything");
				case IN_AIR -> Txt.key("paste_mode.in_air");
				case BLOCKS -> Txt.key("paste_mode.blocks");
			};
		}
	}

	public static String blockId(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block).toString();
	}

	public static String blockIdAndProperties(BlockState block) {
		StringBuilder props = new StringBuilder();

		for (Iterator<Property.Value<?>> it = block.getValues().iterator(); it.hasNext(); ) {
			Property.Value<?> prop = it.next();

			if (props.isEmpty()) {
				props.append("[");
			}
			else {
				props.append(",");
			}

			props.append(getPropertyValueString(prop));
		}

		if (props.isEmpty()) {
			return blockId(block.getBlock());
		}

		props.append("]");
		return blockId(block.getBlock()) + props;
	}

	public static boolean isDoubleBlock(BlockState block) {
		if (block.getProperties().contains(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			return true;
		}

		if (block.getBlock() instanceof BedBlock) {
			return true;
		}

		return false;
	}

	public static boolean isPrimaryBlock(BlockState block) {
		if (block.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			return block.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
		}

		if (block.getBlock() instanceof BedBlock) {
			return block.getValue(BedBlock.PART) == BedPart.FOOT;
		}

		return true;
	}

	public static void placeBlock(LocalPlayer player, BlockPos position, BlockState block, PlaceMode mode) {
		try (Level level = player.level()) {
			BlockState current = level.getBlockState(position);

			boolean shouldPlace = switch (mode) {
				case EVERYTHING -> true;
				case IN_AIR -> current.isAir();
				case BLOCKS -> !block.isAir();
			};

			if (!shouldPlace || current.equals(block)) {
				return;
			}
		}
		catch (IOException e) {
			throw new RuntimeException(e);
		}

		CommandUtil.sendCommand(player, "setblock", position.getX(), position.getY(), position.getZ(), blockIdAndProperties(block));
	}

	public static void fillBlocks(LocalPlayer player, BlockPos min, BlockPos max, BlockState block, PlaceMode mode) {
		for (int x = min.getX(); x <= max.getX(); x++) {
			for (int y = min.getY(); y <= max.getY(); y++) {
				for (int z = min.getZ(); z <= max.getZ(); z++) {
					placeBlock(player, new BlockPos(x, y, z), block, mode);
				}
			}
		}
	}

	public static int compareStability(BlockState a, BlockState b) {
		var aReaction = a.getPistonPushReaction();
		var bReaction = b.getPistonPushReaction();

		if (aReaction == bReaction) return 0;

		return pushStability(aReaction) - pushStability(bReaction);
	}

	private static int pushStability(PushReaction reaction) {
		return switch (reaction) {
			case PushReaction.IMMOVEABLE -> 3;
			case PushReaction.PUSH -> 2;
			case PushReaction.PUSH_PULL -> 1;
			case PushReaction.POPPED -> -1;
			default -> 0;
		};
	}

	private static String getPropertyValueString(Property.Value<?> entry) {
		Property<?> key = entry.property();
		Comparable<?> value = entry.value();
		String valueName = Util.getPropertyName(key, value);
		return key.getName() + "=" + valueName;
	}
}
