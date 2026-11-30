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
            glDeleteLists(list.id, 1);
            iterator.remove();
        }
    }

    private void clear() {
        for (CloudList list : skyLists.values()) glDeleteLists(list.id, 1);
        for (CloudList list : previewLists.values()) glDeleteLists(list.id, 1);
        skyLists.clear();
        previewLists.clear();
    }

    public static void releasePreview(DysonCloud cloud) {
        CloudList list = INSTANCE.previewLists.remove(cloud);
        if (list != null) glDeleteLists(list.id, 1);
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
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glBegin(GL_TRIANGLES);
        for (int row = 0; row < DysonSphere.lengthYFromSize[sphere.size]; row++) {
            double latitude = latitude(sphere, row);
            float nodeY = nodeScreenY(sphere, radius, spacing, row);
            float rowRadius = orbit * (float) Math.cos(latitude);
            for (int col = 0; col < DysonSphere.lengthXFromSize[sphere.size]; col++) {
                int level = sphere.getNodeLevel(col, row);
                int type = sphere.getNodeType(col, row);
                if (!DysonSphere.isValidBlueprint(sphere.size, col, row, level, type)) continue;
                int progress = sphere.getNodeBuildingProgress(col, row);
                if (progress == 0 && !preview) continue;

                double angle = Math.toRadians(DysonSphere.getNodeLongitude(sphere.size, col, row) - rotation);
                float nodeX = nodeScreenX(sphere, radius, spacing, col, row, rotation);
                float nodeZ = rowRadius * (float) Math.cos(angle);
                boolean complete = progress >= DysonSphere.eachNodeRequiredPart[sphere.size];
                float portion = Math.min(1f, progress / (float) DysonSphere.eachNodeRequiredPart[sphere.size]);
                float alpha = progress == 0 ? 0.38f : 0.65f + 0.35f * portion;
                int color = complete ? NODE_COLORS[type] : progress > 0 ? 0xF0A76B : NODE_COLORS[type];
                glColor4f(((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f, alpha);
                float arm = size * (0.75f + 0.25f * portion);
                rectangle(nodeX, nodeY, nodeZ, arm, arm * 0.15f);
                rectangle(nodeX, nodeY, nodeZ, arm * 0.15f, arm);
                float core = arm * 0.42f;
                for (int i = 0; i < 12; ++i) {
                    double start = i * Math.PI / 6, end = (i + 1) * Math.PI / 6;
                    glVertex3f(nodeX, nodeY, nodeZ + 0.001f);
                    glVertex3d(nodeX + core * Math.cos(start), nodeY + core * Math.sin(start), nodeZ + 0.001f);
                    glVertex3d(nodeX + core * Math.cos(end), nodeY + core * Math.sin(end), nodeZ + 0.001f);
                }
            }
        }
        glEnd();
        glPopMatrix();
        glPopAttrib();
    }

    private static void rectangle(float x, float y, float z, float w, float h) {
        glVertex3f(x - w, y - h, z);
        glVertex3f(x + w, y - h, z);
        glVertex3f(x + w, y + h, z);
        glVertex3f(x - w, y - h, z);
        glVertex3f(x + w, y + h, z);
        glVertex3f(x - w, y + h, z);
    }

    public static int cloudInstances(long count) {
        if (count <= 0) return 0;
        int density = Math.min(768, (int) Math.sqrt(count));
        return density < 16 ? density : (density / 16) * 16;
    }

    public static void drawCloud(DysonCloud cloud, int x, int y, int z, float radius, int tilt,
                                 float spacing, float rotation, boolean preview) {
        drawCloudAtOrbit(cloud, x, y, z, radius * (1.05f + spacing * 0.25f), tilt, rotation, preview);
    }

    static void drawCloudAtOrbit(DysonCloud cloud, int x, int y, int z, float orbit, int tilt,
                                 float rotation, boolean preview) {
        int instances = cloudInstances(cloud.count);
        if (instances == 0) return;
        Map<DysonCloud, CloudList> lists = preview ? INSTANCE.previewLists : INSTANCE.skyLists;
        CloudList list = lists.get(cloud);
        if (list == null || list.instances != instances) {
            if (list != null) glDeleteLists(list.id, 1);
            list = new CloudList(instances);
            lists.put(cloud, list);
        }
        list.lastFrame = INSTANCE.frame;

        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_COLOR_BUFFER_BIT | GL_POINT_BIT);
        glPushMatrix();
        glTranslatef(x, y, z);
        glRotatef(tilt, 0, 0, 1);
        glRotatef(cloud.pitch, 1, 0, 0);
        glRotatef(cloud.yaw + rotation * 0.12f, 0, 1, 0);
        glScalef(orbit, orbit, orbit);
        glDisable(GL_TEXTURE_2D);
        glDisable(GL_LIGHTING);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        if (!preview) {
            // A dark edge keeps the solar sails readable against both the halo and a lit atmosphere.
            glPointSize(4f);
            glColor4f(0.16f, 0.10f, 0.06f, 0.65f);
            glCallList(list.id);
        }
        glPointSize(2f);
        glColor4f(0.99f, 0.84f, 0.58f, preview ? 0.7f : 0.95f);
        glCallList(list.id);
        glPopMatrix();
        glPopAttrib();
    }

    private static final class CloudList {
        final int id;
        final int instances;
        long lastFrame;

        CloudList(int instances) {
            this.instances = instances;
            id = glGenLists(1);
            glNewList(id, GL_COMPILE);
            glBegin(GL_POINTS);
            Random random = new Random(12345678L);
            for (int i = 0; i < instances; ++i) {
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = 0.88 + random.nextDouble() * 0.24;
                double height = (random.nextDouble() - 0.5) * 0.36;
                glVertex3d(radius * Math.sin(angle), height, radius * Math.cos(angle));
            }
            glEnd();
            glEndList();
        }
    }
}
