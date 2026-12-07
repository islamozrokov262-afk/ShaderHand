package ru.handshader.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.handshader.HandsShaderMod;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    // Пытаемся перехватить PRE-этап (до отрисовки руки)
    @Inject(method = "renderHand", at = @At("HEAD"))
    private void onRenderHandPre(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (HandsShaderMod.enabled && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
            HandsShaderMod.shader.copyDepth(MinecraftClient.getInstance());
        }
    }

    // Перехватываем POST-этап (после отрисовки руки)
    @Inject(method = "renderHand", at = @At("RETURN"))
    private void onRenderHandPost(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (HandsShaderMod.enabled && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
            // Цвет (R, G, B, A). Сейчас это фиолетово-красный. Можешь поменять под себя.
            float[] color = {0.8f, 0.1f, 0.6f, 0.8f};
            HandsShaderMod.shader.render(MinecraftClient.getInstance(), color);
        }
    }
}
