package maxboxx.blueprints.utils;

import maxboxx.blueprints.data.Settings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayDeque;
import java.util.Queue;

public class CommandUtil {
	private static final Queue<Runnable> commandQueue = new ArrayDeque<>();
	private static int freezeTicks = 0;

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(CommandUtil::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((a, b) -> commandQueue.clear());
	}

	public static void addCustom(Runnable runnable) {
		commandQueue.add(runnable);
	}

	private static boolean chatFilter(GuiMessage msg) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (player != null) {
			return msg.source() == GuiMessageSource.PLAYER && player.chatAbilities().visibleMessagesFilter().test(msg);
		}

		return false;
	}

	public static void hideCommandOutput() {
		if (!Settings.HIDE_COMMANDS.getValue()) {
			return;
		}

		addCustom(() -> {
			Minecraft.getInstance().gui.hud.getChat().setVisibleMessageFilter(CommandUtil::chatFilter);
		});
	}

	public static void restoreCommandOutput() {
		addCustom(() -> freezeTicks = 20);

		addCustom(() -> {
			LocalPlayer player = Minecraft.getInstance().player;

			if (player != null) {
				Minecraft.getInstance().gui.hud.getChat().setVisibleMessageFilter(player.chatAbilities().visibleMessagesFilter());
			}
		});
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
		if (freezeTicks > 0) {
			freezeTicks--;
			return;
		}

		int count = 0;

		while (!commandQueue.isEmpty()) {
			commandQueue.poll().run();
			count++;

			if (count >= Settings.COMMANDS_PER_TICK.getValue()) {
				break;
			}

			if (freezeTicks > 0) {
				break;
			}
		}
	}
}
