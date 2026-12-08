package miyucomics.hexical.feature.zap

import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.Camera
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.util.Mth
import org.joml.Quaternionf
import org.joml.Vector3d
import org.joml.Vector3f
import kotlin.math.abs

class ZapParticle(world: ClientLevel, x: Double, y: Double, z: Double, val offset: Vector3f, color: Vector3f, val spriteProvider: SpriteSet) : TextureSheetParticle(world, x, y, z) {
	private val roll: Float = this.random.nextFloat() * (Math.PI.toFloat() * 2f)

	init {
		this.lifetime = 10
		this.xd = 0.0
		this.yd = 0.0
		this.zd = 0.0
		this.setColor(color.x, color.y, color.z)
		this.pickSprite(spriteProvider)
		this.setSpriteFromAge(spriteProvider)
		this.hasPhysics = false
	}

	override fun tick() {
		super.tick()
		this.setSpriteFromAge(spriteProvider)
	}

	override fun render(consumer: VertexConsumer, camera: Camera, deltaTick: Float) {
		val cameraPos = camera.position
		val renderX = Mth.lerp(deltaTick.toDouble(), this.xo, this.x) - cameraPos.x
		val renderY = Mth.lerp(deltaTick.toDouble(), this.yo, this.y) - cameraPos.y
		val renderZ = Mth.lerp(deltaTick.toDouble(), this.zo, this.z) - cameraPos.z
		val start = Vector3d(renderX, renderY, renderZ)
		val end = Vector3d(renderX + offset.x, renderY + offset.y, renderZ + offset.z)

		if (offset.lengthSquared() < 0.01)
			return

		val widthVec = Vector3f()
		if (abs(offset.x) < 0.9f) {
			widthVec.set(1f, 0f, 0f).cross(offset)
		} else {
			widthVec.set(0f, 1f, 0f).cross(offset)
		}
		widthVec.normalize()

		val roll = Quaternionf().rotationAxis(roll, offset.x, offset.y, offset.z)
		widthVec.rotate(roll)

		val a = Vector3f(start.x.toFloat() - widthVec.x, start.y.toFloat() - widthVec.y, start.z.toFloat() - widthVec.z)
		val b = Vector3f(start.x.toFloat() + widthVec.x, start.y.toFloat() + widthVec.y, start.z.toFloat() + widthVec.z)
		val c = Vector3f(end.x.toFloat() + widthVec.x, end.y.toFloat() + widthVec.y, end.z.toFloat() + widthVec.z)
		val d = Vector3f(end.x.toFloat() - widthVec.x, end.y.toFloat() - widthVec.y, end.z.toFloat() - widthVec.z)

		val light = this.getLightColor(deltaTick)
		fun vertex(vertex: Vector3f, u: Float, v: Float) =
			consumer.addVertex(vertex.x(), vertex.y(), vertex.z()).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light)

		vertex(a, this.u0, this.v1)
		vertex(b, this.u0, this.v0)
		vertex(c, this.u1, this.v0)
		vertex(d, this.u1, this.v1)

		vertex(d, this.u1, this.v1)
		vertex(c, this.u1, this.v0)
		vertex(b, this.u0, this.v0)
		vertex(a, this.u0, this.v1)
	}

	public override fun getLightColor(tint: Float): Int {
		val i = super.getLightColor(tint)
		val k = i shr 16 and 0xFF
		return 240 or (k shl 16)
	}

	override fun getRenderType(): ParticleRenderType = ZapShaderHook.ZAP_SHEET

	data class Factory(val spriteProvider: SpriteSet) : ParticleProvider<ZapParticleEffect> {
		override fun createParticle(effect: ZapParticleEffect, world: ClientLevel, x: Double, y: Double, z: Double, dx: Double, dy: Double, dz: Double) = ZapParticle(world, x, y, z, effect.offset, effect.color, this.spriteProvider)
	}
}