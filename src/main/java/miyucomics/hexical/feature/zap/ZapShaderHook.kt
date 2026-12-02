package miyucomics.hexical.feature.zap

import com.mojang.blaze3d.systems.RenderSystem
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.init.HexicalHooksClient
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.client.particle.ParticleRenderType
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager

object ZapShaderHook : InitHook() {
	lateinit var ZAP_SHADER: ShaderInstance

	val ZAP_SHEET: ParticleRenderType = object : ParticleRenderType {
		override fun begin(tessellator: Tesselator, textureManager: TextureManager): BufferBuilder {
			RenderSystem.depthMask(true)
			RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES)
			RenderSystem.enableBlend()
			RenderSystem.defaultBlendFunc()
			RenderSystem.setShader { ZAP_SHADER }
			return tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE)
		}

		override fun toString() = "Hexical Zapping"
	}

	override fun init() {
		// NeoForge 1.21.1 port: core shaders are registered through RegisterShadersEvent on the mod bus
		HexicalHooksClient.modBus.addListener { event: RegisterShadersEvent ->
			event.registerShader(ShaderInstance(event.resourceProvider, HexicalMain.id("zap"), DefaultVertexFormat.PARTICLE)) { ZAP_SHADER = it }
		}
	}
}