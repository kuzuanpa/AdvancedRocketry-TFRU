package zmaster587.advancedRocketry.client.render.planet;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

/** A sky-only projection with an infinite far plane; terrain keeps Minecraft's original projection. */
final class SkyProjection {

	private final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
	private int previousMatrixMode;

	void push() {
		previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		projection.clear();
		GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
		makeInfinite(projection);
		GL11.glLoadMatrix(projection);
		GL11.glMatrixMode(previousMatrixMode);
	}

	void pop() {
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(previousMatrixMode);
	}

	static void makeInfinite(FloatBuffer projection) {
		// Column-major perspective matrix: preserve FOV, aspect, zoom and stereo offsets.
		// Leave non-perspective projections supplied by other renderers alone.
		if (projection.get(11) != -1F || projection.get(15) != 0F) return;
		double near = projection.get(14) / (projection.get(10) - 1D);
		if (!(near > 0) || Double.isInfinite(near)) return;
		projection.put(10, -1F);
		projection.put(14, (float) (-2D * near));
	}
}
