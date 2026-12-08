package miyucomics.hexical.feature.sparkle

import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.multiplayer.ClientLevel

class SparkleParticle(world: ClientLevel, x: Double, y: Double, z: Double, provider: SpriteSet) : TextureSheetParticle(world, x, y, z, 0.0, 0.0, 0.0) {
	private val spriteProvider: SpriteSet

	init {
		this.xd = 0.0
		this.yd = 0.0
		this.zd = 0.0
		this.spriteProvider = provider
		this.pickSprite(provider)
		this.setSpriteFromAge(provider)
		this.scale(2.5f)
	}

	override fun tick() {
		super.tick()
		this.setSpriteFromAge(this.spriteProvider)
	}

	public override fun getLightColor(tint: Float): Int {
		val i = super.getLightColor(tint)
		val k = i shr 16 and 0xFF
		return 240 or (k shl 16)
	}

	override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT

	data class Factory(val spriteProvider: SpriteSet) : ParticleProvider<SparkleParticleEffect> {
		override fun createParticle(effect: SparkleParticleEffect, world: ClientLevel, x: Double, y: Double, z: Double, dx: Double, dy: Double, dz: Double) = SparkleParticle(world, x, y, z, this.spriteProvider).apply {
			setColor(effect.color.x, effect.color.y, effect.color.z)
			setLifetime(effect.lifespan)
		}
	}
}