package ru.handshader;

import net.minecraft.client.render.RenderSystem; // ВАЖНО: новый пакет
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.VertexFormat; // Пакет остался тем же
import net.minecraft.util.Identifier;

public abstract class Shader {
    protected final ShaderProgramKey key;
    protected ShaderProgram program;

    public Shader(Identifier identifier, VertexFormat vertexFormat) {
        // Конструктор без изменений, Defines.EMPTY существует
        this.key = new ShaderProgramKey(identifier, vertexFormat, Defines.EMPTY);
    }

    public void load() {
        // В 1.21.11 метод setShader находится в RenderSystem и принимает ShaderProgramKey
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
