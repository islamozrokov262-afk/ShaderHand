package ru.handshader;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;

public abstract class Shader {
    protected final ShaderProgramKey key;
    protected ShaderProgram program;

    public Shader(Identifier identifier, VertexFormat vertexFormat) {
        // В 1.21.11 ShaderProgramKey принимает (Identifier, VertexFormat, String configId)
        this.key = new ShaderProgramKey(identifier, vertexFormat, "handshader_config");
    }

    public void load() {
        this.program = RenderSystem.setShader(this.key);
        onLoad();
    }

    protected abstract void onLoad();

    protected Uniform getUniform(String name) {
        if (this.program != null) {
            return this.program.getUniform(name);
        }
        return null;
    }
}
