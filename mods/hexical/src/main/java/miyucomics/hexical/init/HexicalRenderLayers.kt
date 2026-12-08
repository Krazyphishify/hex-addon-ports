package miyucomics.hexical.init

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import miyucomics.hexical.HexicalMain
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.ShaderInstance

// Extends RenderStateShard only to reach its protected shard constants (NeoForge 1.21.1 port).
object HexicalRenderLayers : RenderStateShard("hexical_render_layers", {}, {}) {
	val PERLIN_NOISE_TEXTURE: MultiTextureStateShard = MultiTextureStateShard.builder().add(HexicalMain.id("textures/misc/perlin.png"), false, false).build()

	private lateinit var mediaJarShader: ShaderInstance
	val mediaJarRenderLayer: RenderType by lazy {
		RenderType.create(
			"media_jar",
			DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
			VertexFormat.Mode.QUADS,
			512,
			false,
			false,
			RenderType.CompositeState.builder()
				.setShaderState(ShaderStateShard { mediaJarShader })
				.setTextureState(PERLIN_NOISE_TEXTURE)
				.setTransparencyState(NO_TRANSPARENCY)
				.setCullState(CULL)
				.setLightmapState(NO_LIGHTMAP)
				.setOverlayState(NO_OVERLAY)
				.createCompositeState(true)
		)
	}

	fun clientInit() {}

	// NeoForge: core shaders are registered through RegisterShadersEvent (mod bus)
	fun registerShaders(event: net.neoforged.neoforge.client.event.RegisterShadersEvent) {
		event.registerShader(ShaderInstance(event.resourceProvider, HexicalMain.id("media_jar"), DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL)) { mediaJarShader = it }
	}
}
