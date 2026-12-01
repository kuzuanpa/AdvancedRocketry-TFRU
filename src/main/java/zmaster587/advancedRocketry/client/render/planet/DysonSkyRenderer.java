package zmaster587.advancedRocketry.client.render.planet;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.world.World;
import zmaster587.advancedRocketry.api.stations.DysonCloud;
import zmaster587.advancedRocketry.api.stations.DysonSphere;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

import static org.lwjgl.opengl.GL11.*;

@SideOnly(Side.CLIENT)
public final class DysonSkyRenderer {
    private static final DysonSkyRenderer INSTANCE = new DysonSkyRenderer();
    private static final long SPHERE_PERIOD_MS = 36_000L;
    private static final long CLOUD_PERIOD_MS = 300_000L;
    private static final double SAIL_GLINT_APPARENT_SHARE = 0.018D;
    private static final int[] NODE_COLORS = {0xF4D88A, 0x8EDAFF, 0xFFB582, 0xA4EDF1, 0xB7E796, 0xD2B3FF};

    // Sky and console have separate lists even when they show the same star.
    private final Map<DysonCloud, CloudList> skyLists = new IdentityHashMap<>();
    private final Map<DysonCloud, CloudList> previewLists = new IdentityHashMap<>();
    private World world;
    private int dimension;
    private long frame;

    private DysonSkyRenderer() {}

    public static void register() {
        FMLCommonHandler.instance().bus().register(INSTANCE);
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager())
                .registerReloadListener(manager -> INSTANCE.clear());
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            World current = Minecraft.getMinecraft().theWorld;
            int currentDimension = current == null ? 0 : current.provider.dimensionId;
            if (world != current || dimension != currentDimension) {
                clear();
                world = current;
                dimension = currentDimension;
            }
            frame++;
        } else {
            releaseUnused(skyLists);
            releaseUnused(previewLists);
        }
    }

    private void releaseUnused(Map<DysonCloud, CloudList> lists) {
        Iterator<CloudList> iterator = lists.values().iterator();
        while (iterator.hasNext()) {
            CloudList list = iterator.next();
            if (list.lastFrame == frame) continue;
            glDeleteLists(list.id, 2);
            iterator.remove();
        }
    }

    private void clear() {
        for (CloudList list : skyLists.values()) glDeleteLists(list.id, 2);
        for (CloudList list : previewLists.values()) glDeleteLists(list.id, 2);
        skyLists.clear();
        previewLists.clear();
    }

    public static void releasePreview(DysonCloud cloud) {
        CloudList list = INSTANCE.previewLists.remove(cloud);
        if (list != null) glDeleteLists(list.id, 2);
    }

    public static float sphereRotation(long timeMillis, int size) {
        return orbitRotation(timeMillis, SPHERE_PERIOD_MS * (size + 1));
    }

    public static float cloudRotation(long timeMillis) {
        return orbitRotation(timeMillis, CLOUD_PERIOD_MS);
    }

    private static float orbitRotation(long timeMillis, long periodMillis) {
        return (float) (Math.floorMod(timeMillis, periodMillis) * 360D / periodMillis);
    }

    private static float orbit(DysonSphere sphere, float radius, float spacing) {
        return radius * (1.2f + spacing * (sphere.size + 1) * 0.25f);
    }

    private static double latitude(DysonSphere sphere, int row) {
        return Math.PI * ((row + 0.5) / DysonSphere.lengthYFromSize[sphere.size] - 0.5);
    }

    public static float nodeScreenY(DysonSphere sphere, float radius, float spacing, int row) {
        return orbit(sphere, radius, spacing) * (float) Math.sin(latitude(sphere, row));
    }

    public static float nodeScreenX(DysonSphere sphere, float radius, float spacing, int x, int y, float rotation) {
        double longitude = Math.toRadians(DysonSphere.getNodeLongitude(sphere.size, x, y) - rotation);
        return orbit(sphere, radius, spacing) * (float) (Math.cos(latitude(sphere, y)) * Math.sin(longitude));
    }

    public static void drawSphere(DysonSphere sphere, int x, int y, int z, float radius, int tilt,
                                  float scale, float spacing, float rotation, boolean preview) {
        float orbit = orbit(sphere, radius, spacing);
        float size = scale * (preview ? 18f : 28f);
        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glPushMatrix();
        glTranslatef(x, y, z);
        glRotatef(tilt, 0, 0, 1);
        glDisable(GL_TEXTURE_2D);
        glDisable(GL_CULL_FACE);
        glDisable(GL_LIGHTING);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        for (int row = 0; row < DysonSphere.lengthYFromSize[sphere.size]; row++) {
            double latitude = latitude(sphere, row);
            float latitudeDegrees = (float) Math.toDegrees(latitude);
            float nodeY = nodeScreenY(sphere, radius, spacing, row);
            float rowRadius = orbit * (float) Math.cos(latitude);
            for (int col = 0; col < DysonSphere.lengthXFromSize[sphere.size]; col++) {
                int level = sphere.getNodeLevel(col, row);
                int type = sphere.getNodeType(col, row);
                if (!DysonSphere.isValidBlueprint(sphere.size, col, row, level, type)) continue;
                int progress = sphere.getNodeBuildingProgress(col, row);
                if (progress == 0 && !preview) continue;

                float longitude = DysonSphere.getNodeLongitude(sphere.size, col, row) - rotation;
                double angle = Math.toRadians(longitude);
                float nodeX = nodeScreenX(sphere, radius, spacing, col, row, rotation);
                float nodeZ = rowRadius * (float) Math.cos(angle);
                boolean complete = progress >= DysonSphere.eachNodeRequiredPart[sphere.size];
                float portion = Math.min(1f, progress / (float) DysonSphere.eachNodeRequiredPart[sphere.size]);
                float alpha = progress == 0 ? 0.38f : 0.65f + 0.35f * portion;
                int color = complete ? NODE_COLORS[type] : progress > 0 ? 0xF0A76B : NODE_COLORS[type];
                glColor4f(((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f, alpha);
                float arm = size * (0.75f + 0.25f * portion);
                glPushMatrix();
                glTranslatef(nodeX, nodeY, nodeZ);
                // Local east and north span the tangent plane at the grid point.
                glRotatef(longitude, 0, 1, 0);
                glRotatef(-latitudeDegrees, 1, 0, 0);
                drawNode(arm);
                glPopMatrix();
            }
        }
        glPopMatrix();
        glPopAttrib();
    }

    private static void drawNode(float arm) {
        float beam = arm * 0.15f;
        float core = arm * 0.42f;
        glBegin(GL_TRIANGLES);
        rectangle(-arm, -beam, arm, beam);
        rectangle(-beam, -arm, beam, arm);
        for (int i = 0; i < 12; ++i) {
            double start = i * Math.PI / 6, end = (i + 1) * Math.PI / 6;
            glVertex3f(0, 0, 0);
            glVertex3d(core * Math.cos(start), core * Math.sin(start), 0);
            glVertex3d(core * Math.cos(end), core * Math.sin(end), 0);
        }
        glEnd();
    }

    private static void rectangle(float left, float bottom, float right, float top) {
        glVertex3f(left, bottom, 0);
        glVertex3f(right, bottom, 0);
        glVertex3f(right, top, 0);
        glVertex3f(left, bottom, 0);
        glVertex3f(right, top, 0);
        glVertex3f(left, top, 0);
    }

    public static int cloudInstances(long count) {
        if (count <= 0) return 0;
        int density = Math.min(768, (int) Math.sqrt(count));
        return density < 16 ? density : (density / 16) * 16;
    }

    public static void drawCloud(DysonCloud cloud, int x, int y, int z, float radius, int tilt,
                                 float spacing, float rotation, boolean preview) {
        drawCloudAtOrbit(cloud, x, y, z, radius * (1.05f + spacing * 0.25f), tilt, rotation, preview, 0F);
    }

    static void drawSkyCloud(DysonCloud cloud, float orbit, double distance, int tilt, float rotation) {
        // At subpixel scales a fading glint keeps the belt readable without replacing nearby sail surfaces.
        float glint = (float) Math.max(0D, 1D - orbit / distance / SAIL_GLINT_APPARENT_SHARE);
        drawCloudAtOrbit(cloud, 0, 0, 0, orbit, tilt, rotation, false, glint);
    }

    private static void drawCloudAtOrbit(DysonCloud cloud, int x, int y, int z, float orbit, int tilt,
                                        float rotation, boolean preview, float glint) {
        int instances = cloudInstances(cloud.count);
        if (instances == 0) return;
        Map<DysonCloud, CloudList> lists = preview ? INSTANCE.previewLists : INSTANCE.skyLists;
        CloudList list = lists.get(cloud);
        if (list == null || list.instances != instances) {
            if (list != null) glDeleteLists(list.id, 2);
            list = new CloudList(instances);
            lists.put(cloud, list);
        }
        list.lastFrame = INSTANCE.frame;

        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_COLOR_BUFFER_BIT | GL_POINT_BIT);
        glPushMatrix();
        glTranslatef(x, y, z);
        glRotatef(tilt, 0, 0, 1);
        glRotatef(cloud.pitch, 1, 0, 0);
        glRotatef(cloud.yaw + rotation, 0, 1, 0);
        glScalef(orbit, orbit, orbit);
        glDisable(GL_TEXTURE_2D);
        glDisable(GL_CULL_FACE);
        glDisable(GL_LIGHTING);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glCallList(list.id);
        if (glint > 0F) {
            glPointSize(2F);
            glColor4f(0.99F, 0.84F, 0.58F, glint * 0.95F);
            glCallList(list.id + 1);
        }
        glPopMatrix();
        glPopAttrib();
    }

    private static final class CloudList {
        final int id;
        final int instances;
        long lastFrame;

        CloudList(int instances) {
            this.instances = instances;
            id = glGenLists(2);
            compile(id, false);
            compile(id + 1, true);
        }

        private void compile(int list, boolean glints) {
            glNewList(list, GL_COMPILE);
            if (glints) glBegin(GL_POINTS);
            // Both representations use the same positions. A density change only adds or removes a suffix.
            Random random = new Random(12345678L);
            for (int i = 0; i < instances; ++i) {
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = 0.88 + random.nextDouble() * 0.24;
                double height = (random.nextDouble() - 0.5) * 0.36;
                double x = radius * Math.sin(angle);
                double z = radius * Math.cos(angle);
                if (glints) {
                    glVertex3d(x, height, z);
                } else {
                    glPushMatrix();
                    glTranslated(x, height, z);
                    glRotated(Math.toDegrees(angle), 0, 1, 0);
                    glRotated(-Math.toDegrees(Math.atan2(height, radius)), 1, 0, 0);
                    drawSail();
                    glPopMatrix();
                }
            }
            if (glints) glEnd();
            glEndList();
        }

        private static void drawSail() {
            float halfWidth = 0.055F, halfHeight = 0.037F, frame = 0.008F;
            float innerWidth = halfWidth - frame, innerHeight = halfHeight - frame;
            glBegin(GL_TRIANGLES);
            glColor4f(0.21F, 0.14F, 0.08F, 0.95F);
            rectangle(-halfWidth, -halfHeight, halfWidth, -innerHeight);
            rectangle(-halfWidth, innerHeight, halfWidth, halfHeight);
            rectangle(-halfWidth, -innerHeight, -innerWidth, innerHeight);
            rectangle(innerWidth, -innerHeight, halfWidth, innerHeight);
            glColor4f(0.99F, 0.84F, 0.58F, 0.96F);
            rectangle(-innerWidth, -innerHeight, innerWidth, innerHeight);
            glEnd();
        }
    }
}
