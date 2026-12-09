package zmaster587.advancedRocketry.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.dimension.sim.SimUniverse;
import zmaster587.advancedRocketry.dimension.sim.SpaceFlightDynamics;
import zmaster587.advancedRocketry.entity.EntityRocket;

import java.nio.FloatBuffer;

import static zmaster587.advancedRocketry.entity.EntityRocket.flightText;

@SideOnly(Side.CLIENT)
public final class RocketHud extends Gui {
	private static final int TARGET = 0x80DFF5;
	private static final int VELOCITY = 0xF5F8FF;
	private static final int WARNING = 0xFFD27A;

	private final FloatBuffer view = BufferUtils.createFloatBuffer(16);
	private final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
	private EntityRocket projectedRocket;
	private double originX, originY, originZ;

	public void captureProjection(EntityRocket rocket, float partialTicks) {
		projectedRocket = rocket;
		view.clear();
		projection.clear();
		GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, view);
		GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
		originX = rocket.prevPosX + (rocket.posX - rocket.prevPosX) * partialTicks;
		originY = rocket.prevPosY + (rocket.posY - rocket.prevPosY) * partialTicks;
		originZ = rocket.prevPosZ + (rocket.posZ - rocket.prevPosZ) * partialTicks;
	}

	public void render(EntityRocket rocket, ScaledResolution resolution) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.currentScreen != null) return;
		FontRenderer font = mc.fontRenderer;
		int width = resolution.getScaledWidth();
		int height = resolution.getScaledHeight();
		int center = width / 2;

		int y = 8;
		for (String line : rocket.getTextOverlay().split("\\n")) {
			if (line.isEmpty()) continue;
			drawLine(font, line, center, y, width - 24, y == 8 ? TARGET : VELOCITY);
			y += 12;
		}

		Vec3 velocity = rocket.isInSpace() ? rocket.getSpaceVelocity() : null;
		SimUniverse.SimBody target = rocket.isInSpace() ? rocket.getNavigationTarget() : null;
		boolean approachFast = false;
		if (velocity != null) {
			drawLine(font, flightText("speed", Math.round(velocity.lengthVector() * 20)), center, y, width - 24, VELOCITY);
			y += 12;
			if (target != null) {
				approachFast = drawApproach(font, rocket, target, velocity, center, y, width - 24);
				y += 24;
			}
			String controls = flightText("controls", GameSettings.getKeyDisplayString(mc.gameSettings.keyBindForward.getKeyCode()),
					GameSettings.getKeyDisplayString(mc.gameSettings.keyBindBack.getKeyCode()),
					GameSettings.getKeyDisplayString(KeyBindings.openRocketUI.getKeyCode()));
			drawLine(font, controls, center, y, width - 24, 0xAEC3D0);
			if (width >= 300) {
				SimUniverse.SimBody sighted = rocket.getSightedBody(mc.thePlayer.getLookVec());
				if (sighted != null && sighted != target) {
					String key = sighted.getLandingDimId() == SimUniverse.NO_DIMENSION ? "sightedNoLanding" : "sighted";
					drawLine(font, flightText(key, sighted.getName()), center, height - 62, width - 24, 0xAEC3D0);
				}
				else if (sighted == null && target == null) {
					SimUniverse.SimBody nearest = SimUniverse.getInstance(true).findNearest(rocket.posX, rocket.posY, rocket.posZ);
					if (nearest != null)
						drawLine(font, flightText("nearest", nearest.getName()), center, height - 62, width - 24, 0xAEC3D0);
				}
			}

			if (projectedRocket == rocket) {
				if (target != null) {
					drawMarker(target.x - originX, target.y - originY, target.z - originZ, width, height, y + 17, TARGET, true);
				}
				if (velocity.lengthVector() >= 0.02)
					drawMarker(velocity.xCoord, velocity.yCoord, velocity.zCoord, width, height, y + 17, VELOCITY, false);
			}
		}
		else if (rocket.isInFlight() || rocket.isInOrbit()) {
			drawLine(font, flightText("altitude", Math.round(rocket.posY), Math.round(rocket.motionY * 20)),
					center, y, width - 24, VELOCITY);
		}

		else {
			drawLine(font, flightText("console", GameSettings.getKeyDisplayString(KeyBindings.openRocketUI.getKeyCode())),
					center, y, width - 24, 0xAEC3D0);
		}

		drawLine(font, rocket.getFuelLabel(), center, height - 48, width - 24, VELOCITY);
		String notice = rocket.getFlightNotice();
		int noticeColor = rocket.isFlightWarning() ? WARNING : TARGET;
		if (rocket.getRescueSeconds() > 0 && (notice.isEmpty() || !rocket.isFlightWarning())) {
			notice = flightText("rescue", rocket.getRescueSeconds());
			noticeColor = WARNING;
		}
		else if (notice.isEmpty() && approachFast) {
			notice = flightText("brakeNow", GameSettings.getKeyDisplayString(mc.gameSettings.keyBindBack.getKeyCode()));
			noticeColor = WARNING;
		}
		if (!notice.isEmpty()) drawLine(font, notice, center, height - 35, width - 24, noticeColor);
	}

	private boolean drawApproach(FontRenderer font, EntityRocket rocket, SimUniverse.SimBody target, Vec3 velocity,
			int x, int y, int availableWidth) {
		Vec3 separation = Vec3.createVectorHelper(target.x - rocket.posX, target.y - rocket.posY, target.z - rocket.posZ);
		Vec3 relativeVelocity = velocity.addVector(-target.getVelX(), -target.getVelY(), -target.getVelZ());
		SpaceFlightDynamics.Approach approach = SpaceFlightDynamics.approach(separation, relativeVelocity, target.getCaptureRadius());
		drawLine(font, flightText("approach", Math.round(approach.distance), Math.round(approach.closingSpeed * 20)),
				x, y, availableWidth, VELOCITY);
		if (approach.etaSeconds >= 0)
			drawLine(font, flightText("eta", approach.etaSeconds), x, y + 12, availableWidth, 0xAEC3D0);
		return approach.brake;
	}

	private void drawLine(FontRenderer font, String text, int center, int y, int availableWidth, int color) {
		if (availableWidth < 1) return;
		String visible = font.trimStringToWidth(text, availableWidth);
		int textWidth = font.getStringWidth(visible);
		int left = center - textWidth / 2;
		drawRect(left - 4, y - 2, left + textWidth + 4, y + font.FONT_HEIGHT + 1, 0xA5111C26);
		font.drawStringWithShadow(visible, left, y, color);
	}

	private void drawMarker(double x, double y, double z, int width, int height, int top, int color, boolean target) {
		// Project directions with w=0 so camera position and third-person offset do not shift the sky markers.
		double cameraX = view.get(0) * x + view.get(4) * y + view.get(8) * z;
		double cameraY = view.get(1) * x + view.get(5) * y + view.get(9) * z;
		double cameraZ = view.get(2) * x + view.get(6) * y + view.get(10) * z;
		double horizontal = (projection.get(0) * cameraX + projection.get(8) * cameraZ) * width / 2;
		double vertical = -(projection.get(5) * cameraY + projection.get(9) * cameraZ) * height / 2;
		double depth = -cameraZ;
		int centerX = width / 2;
		int centerY = height / 2;
		int bottom = height - 66;
		if (top >= centerY || bottom <= centerY) {
			top = 10;
			bottom = height - 22;
		}
		if (depth > 0 && centerX + horizontal / depth > 12 && centerX + horizontal / depth < width - 12
				&& centerY + vertical / depth > top && centerY + vertical / depth < bottom) {
			int mx = (int)Math.round(centerX + horizontal / depth);
			int my = (int)Math.round(centerY + vertical / depth);
			if (target) {
				drawLines(color, mx, my - 7, mx + 7, my, mx, my + 7, mx - 7, my, mx, my - 7);
			}
			else {
				drawLines(color, mx - 6, my, mx - 2, my, mx, my - 3, mx + 2, my, mx + 6, my);
			}
			return;
		}

		if (!target) return;
		if (Math.abs(horizontal) + Math.abs(vertical) < 0.0001) vertical = 1;
		double horizontalLimit = (centerX - 12) / Math.max(0.0001, Math.abs(horizontal));
		double verticalLimit = (vertical < 0 ? centerY - top : bottom - centerY) / Math.max(0.0001, Math.abs(vertical));
		double scale = Math.min(horizontalLimit, verticalLimit);
		double mx = centerX + horizontal * scale;
		double my = centerY + vertical * scale;
		double length = Math.sqrt(horizontal * horizontal + vertical * vertical);
		double dx = horizontal / length;
		double dy = vertical / length;
		drawLines(color, mx - 7 * dx + 4 * dy, my - 7 * dy - 4 * dx, mx, my,
				mx - 7 * dx - 4 * dy, my - 7 * dy + 4 * dx);
	}

	private void drawLines(int color, double... points) {
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_LINE_STRIP);
		tessellator.setColorOpaque_I(color);
		for (int i = 0; i < points.length; i += 2)
			tessellator.addVertex(points[i], points[i + 1], zLevel);
		tessellator.draw();
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}
}
