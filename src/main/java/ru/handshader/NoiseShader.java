package ru.handshader;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.platform.GlStateManager;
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
            // В 1.21.11 конструктор с именем: (String, int, int, boolean)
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
        RenderSystem.depthMask(false);
        // В 1.21.11 используем blendFuncSeparate
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );

        // setShaderTexture принимает GpuTextureView
        GpuTextureView colorTex = mc.getFramebuffer().getColorAttachment();
        GpuTextureView depthTex = mc.getFramebuffer().getDepthAttachment();
        GpuTextureView prevDepthTex = depthCopyBuffer.getDepthAttachment();

        RenderSystem.setShaderTexture(0, colorTex);
        RenderSystem.setShaderTexture(1, depthTex);
        RenderSystem.setShaderTexture(2, prevDepthTex);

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

        // BufferRenderer удалён! Рисуем через RenderLayer.
        BuiltBuffer builtBuffer = builder.end();
        RenderLayer.getDebugFilledBox().draw(builtBuffer); // <-- Замена BufferRenderer

        RenderSystem.setShaderTexture(0, null);
        RenderSystem.setShaderTexture(1, null);
        RenderSystem.setShaderTexture(2, null);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();

        modelView.popMatrix();
        RenderSystem.restoreProjectionMatrix();
    }
}
