package maxboxx.blueprints.utils;

import maxboxx.blueprints.data.Settings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayDeque;
import java.util.Queue;

public class CommandUtil {
	private static final Queue<Runnable> commandQueue = new ArrayDeque<>();

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(CommandUtil::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((a, b) -> commandQueue.clear());
	}

	public static void addCustom(Runnable runnable) {
		commandQueue.add(runnable);
	}

	public static void sendCommand(LocalPlayer player, String commandString) {
		commandQueue.add(() -> player.connection.sendCommand(commandString));
	}

	public static void sendCommand(LocalPlayer player, String commandName, Object... args) {
		StringBuilder builder = new StringBuilder(commandName);

		for (Object arg : args) {
			builder.append(" ");
			builder.append(arg);
		}

		sendCommand(player, builder.toString());
	}

	public static void sendCommandInstant(LocalPlayer player, String commandString) {
		player.connection.sendCommand(commandString);
	}

	public static void sendCommandInstant(LocalPlayer player, String commandName, Object... args) {
		StringBuilder builder = new StringBuilder(commandName);

		for (Object arg : args) {
			builder.append(" ");
			builder.append(arg);
		}

		sendCommandInstant(player, builder.toString());
	}

	private static void tick(Minecraft client) {
		int count = Settings.COMMANDS_PER_TICK.getValue();

		while (count > 0 && !commandQueue.isEmpty()) {
			commandQueue.poll().run();
			count--;
		}
	}
}
