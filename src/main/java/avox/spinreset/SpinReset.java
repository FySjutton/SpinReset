package avox.spinreset;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SpinReset implements ModInitializer {
	public static final KeyBinding resetKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			Text.translatable("avox.spinreset.reset_key").getString(),
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_LEFT_ALT,
            KeyBinding.Category.create(Identifier.of(Text.translatable("avox.spinreset.title").getString()))
	));

	@Override
	public void onInitialize() {
		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (!world.isClient() || MinecraftClient.getInstance().interactionManager == null) return ActionResult.PASS;

			if (entity instanceof ItemFrameEntity itemFrame) {
				boolean isResetDown = resetKeybind.isPressed();
				boolean isUseDown = MinecraftClient.getInstance().options.useKey.isPressed();

				if (isResetDown && isUseDown) {
					int currentRotation = itemFrame.getRotation();
					int clicksNeeded = (8 - currentRotation) % 8;

					if (clicksNeeded == 0) {
						return ActionResult.FAIL;
					}

					for (int i = 0; i < clicksNeeded; i++) {
						MinecraftClient.getInstance().interactionManager.interactEntity(player, entity, hand);
					}

					return ActionResult.FAIL;
				}
			}
			return ActionResult.PASS;
		});
	}
}
