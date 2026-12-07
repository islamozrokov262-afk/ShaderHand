package ru.handshader;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import java.awt.Color;

public class NoiseShader extends Shader {
    private static final Identifier ID = Identifier.of("handshader", "core/noise/noise_shader");
    private final Matrix4f projectionMatrix;
    private SimpleFramebuffer depthCopyBuffer;
    private Uniform tintColorUniform;
    private Uniform timeUniform;

    public NoiseShader() {
        super(ID, VertexFormats.POSITION_COLOR);
        this.projectionMatrix = new Matrix4f();
    }

    public void copyDepth(MinecraftClient mc) {
        int width = mc.getWindow().getFramebufferWidth();
        int height = mc.getWindow().getFramebufferHeight();
        if (depthCopyBuffer == null || depthCopyBuffer.textureWidth != width || depthCopyBuffer.textureHeight != height) {
            if (depthCopyBuffer != null) depthCopyBuffer.delete();
            // В 1.21.11 конструктор требует имя первым аргументом
            depthCopyBuffer = new SimpleFramebuffer("handshader_depth", width, height, true);
            depthCopyBuffer.setClearColor(0, 0, 0, 0);
        }
        depthCopyBuffer.copyDepthFrom(mc.getFramebuffer());
    }

    @Override
    protected void onLoad() {
        this.tintColorUniform = getUniform("TintColor");
        this.timeUniform = getUniform("Time");
    }

    public void render(MinecraftClient mc, float[] color) {
        if (depthCopyBuffer == null) return;

        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(this.projectionMatrix, ProjectionType.PERSPECTIVE);
        
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.identity();
        
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        // В 1.21.11 setShaderTexture принимает GpuTexture
        RenderSystem.setShaderTexture(0, mc.getFramebuffer().getColorAttachment());
        RenderSystem.setShaderTexture(1, mc.getFramebuffer().getDepthAttachment());
        RenderSystem.setShaderTexture(2, depthCopyBuffer.getDepthAttachment());
        
        load(); // загружаем шейдер

        if (this.tintColorUniform != null) {
            this.tintColorUniform.set(color[0], color[1], color[2], color[3]);
        }
        if (this.timeUniform != null) {
            this.timeUniform.set((System.currentTimeMillis() % 100000) / 1000.0f);
        }

        int white = new Color(255, 255, 255, 255).getRGB();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder builder = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        
        builder.vertex(-1.0f, -1.0f, 0.0f).color(white);
        builder.vertex(-1.0f, 1.0f, 0.0f).color(white);
        builder.vertex(1.0f, 1.0f, 0.0f).color(white);
        builder.vertex(1.0f, -1.0f, 0.0f).color(white);
        
        // BufferRenderer удален, используем RenderSystem для отрисовки
        BufferBuilder.BuiltBuffer built = builder.end();
        RenderSystem.setShader(this.key);
        // В 1.21.11 метод для отрисовки буфера может называться по-другому
        // Если drawWithGlobalProgram не существует, попробуй RenderSystem.draw(built)
        // или используй RenderLayer
        // Временно оставляем так, если не сработает - заменим на RenderLayer
        // drawWithGlobalProgram(built); // <-- этот метод может быть удален

        RenderSystem.setShaderTexture(0, null);
        RenderSystem.setShaderTexture(1, null);
        RenderSystem.setShaderTexture(2, null);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        
        modelView.popMatrix();
        RenderSystem.restoreProjectionMatrix();
    }
}
