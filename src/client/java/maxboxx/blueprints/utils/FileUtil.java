package maxboxx.blueprints.utils;

import net.minecraft.client.Minecraft;
import org.lwjgl.PointerBuffer;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDL_DialogFileCallbackI;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class FileUtil {
	private static final AtomicBoolean DIALOG_STATE = new AtomicBoolean(false);

	public record Filter(String name, String pattern) {

	}

	public static void openFileDialogAsync(Path defaultLocation, Filter[] filters, Consumer<String> callback) {
		if (!DIALOG_STATE.compareAndSet(false, true)) {
			return;
		}

		try {
			SDL_DialogFileCallbackI dialogCallback = (userdata, fileList, filter) -> {
				if (fileList == 0L) {
					return;
				}

				PointerBuffer paths = MemoryUtil.memPointerBuffer(fileList, 1024);

				for (int i = 0; i < paths.capacity(); i++) {
					long pathAddress = paths.get(i);

					if (pathAddress == 0L) {
						break;
					}

					String path = MemoryUtil.memUTF8(pathAddress);

					Minecraft.getInstance().execute(() -> {
						callback.accept(path);
					});
				}
			};

			try (MemoryStack stack = MemoryStack.stackPush()) {
				SDL_DialogFileFilter.Buffer dialogFilters = SDL_DialogFileFilter.malloc(filters.length, stack);

				for (int i = 0; i < filters.length; i++) {
					Filter filter = filters[i];
					dialogFilters.get(i).name(stack.UTF8(filter.name())).pattern(stack.UTF8(filter.pattern()));
				}

				SDLDialog.SDL_ShowOpenFileDialog(
					dialogCallback,
					0L,
					Minecraft.getInstance().getWindow().handle(),
					dialogFilters,
					stack.UTF8(defaultLocation + File.separator),
					false
				);
			}
		}
		finally {
			DIALOG_STATE.set(false);
		}
	}

	public static void saveFileDialogAsync(Path defaultLocation, Filter[] filters, Consumer<String> callback) {
		if (!DIALOG_STATE.compareAndSet(false, true)) {
			return;
		}

		try {
			SDL_DialogFileCallbackI dialogCallback = (userdata, fileList, filter) -> {
				if (fileList == 0L) {
					return;
				}

				PointerBuffer paths = MemoryUtil.memPointerBuffer(fileList, 1024);

				for (int i = 0; i < paths.capacity(); i++) {
					long pathAddress = paths.get(i);

					if (pathAddress == 0L) {
						break;
					}

					String path = MemoryUtil.memUTF8(pathAddress);

					Minecraft.getInstance().execute(() -> {
						callback.accept(path);
					});
				}
			};

			try (MemoryStack stack = MemoryStack.stackPush()) {
				SDL_DialogFileFilter.Buffer dialogFilters = SDL_DialogFileFilter.malloc(filters.length, stack);

				for (int i = 0; i < filters.length; i++) {
					Filter filter = filters[i];
					dialogFilters.get(i).name(stack.UTF8(filter.name())).pattern(stack.UTF8(filter.pattern()));
				}

				SDLDialog.SDL_ShowSaveFileDialog(
					dialogCallback,
					0L,
					Minecraft.getInstance().getWindow().handle(),
					dialogFilters,
					stack.UTF8(defaultLocation + File.separator)
				);
			}
		}
		finally {
			DIALOG_STATE.set(false);
		}
	}
}