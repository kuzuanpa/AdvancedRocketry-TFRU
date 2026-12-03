package zmaster587.advancedRocketry.client.render.planet;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import zmaster587.advancedRocketry.api.stations.DysonSphereGeometry;
import zmaster587.advancedRocketry.api.stations.DysonCloud;
import zmaster587.advancedRocketry.api.stations.DysonSphere;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.lwjgl.BufferUtils;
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

    private static final ResourceLocation NODE_TEXTURE = new ResourceLocation("advancedrocketry", "textures/env/dyson_sphere.png");

    // Sky and console have separate lists even when they show the same star.
    private final Map<DysonCloud, CloudList> skyLists = new IdentityHashMap<>();
    private final Map<DysonCloud, CloudList> previewLists = new IdentityHashMap<>();
    private World world;
    private int dimension;
    private long frame;
    private final FloatBuffer panelView = BufferUtils.createFloatBuffer(16);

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
        return Math.toRadians(DysonSphere.getNodeLatitude(sphere.size, row));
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
        DysonSphereGeometry geometry = DysonSphereGeometry.of(sphere.size);
        DysonSphereGeometry.Plan plan = geometry.plan(sphere);
        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glPushMatrix();
        glTranslatef(x, y, z);
        glRotatef(tilt, 0, 0, 1);
        glRotatef(-rotation, 0, 1, 0);
        glDisable(GL_TEXTURE_2D);
        glDisable(GL_CULL_FACE);
        glDisable(GL_LIGHTING);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        // Every planned latitude row has one closed ring. Node links connect neighbouring rows separately.
        glBegin(GL_TRIANGLES);
        for (DysonSphereGeometry.Ring ring : plan.rings) {
            float built = 0;
            for (int node : ring.nodes) built = Math.max(built, portion(sphere, geometry.columns[node], geometry.rows[node]));
            if (!preview && built <= 0) continue;
            glColor4f(0.68f, 0.78f, 0.82f, built <= 0 ? 0.2f : 0.45f + built * 0.45f);
            for (double[] point : ring.ribbon) vertex(point, orbit * 1.001);
        }
        for (int i = 0; i < plan.edges.length; i++) {
            int a = plan.edges[i][0], b = plan.edges[i][1];
            float first = portion(sphere, geometry.columns[a], geometry.rows[a]);
            float second = portion(sphere, geometry.columns[b], geometry.rows[b]);
            float built = Math.min(first, second);
            if (!preview && built <= 0) continue;
            glColor4f(0.64f, 0.73f, 0.78f, built <= 0 ? 0.2f : 0.45f + built * 0.45f);
            for (double[] point : plan.ribbons[i]) vertex(point, orbit * 1.001);
        }
        glEnd();
        glEnable(GL_TEXTURE_2D);
        Minecraft.getMinecraft().getTextureManager().bindTexture(NODE_TEXTURE);
        for (int i = 0; i < geometry.points.length; i++) {
            int col = geometry.columns[i], row = geometry.rows[i];
            int level = sphere.getNodeLevel(col, row), type = sphere.getNodeType(col, row);
            if (!DysonSphere.isValidBlueprint(sphere.size, col, row, level, type)) continue;
            float built = portion(sphere, col, row);
            if (built <= 0 && !preview) continue;
            glColor4f(1f, built > 0 && built < 1 ? 0.72f : 1f, built > 0 && built < 1 ? 0.5f : 1f, built <= 0 ? 0.38f : 0.65f + 0.35f * built);
            double[] point = geometry.points[i];
            float arm = (float) Math.min(size * (0.75f + 0.25f * built), orbit * geometry.nearestSpacing[i] * 0.24);
            glPushMatrix();
            glTranslated(point[0] * orbit * 1.002, point[1] * orbit * 1.002, point[2] * orbit * 1.002);
            glRotatef(DysonSphere.getNodeLongitude(sphere.size, col, row), 0, 1, 0);
            glRotatef(-DysonSphere.getNodeLatitude(sphere.size, row), 1, 0, 0);
            drawNode(arm, level, type);
            glPopMatrix();
        }
        // Transparent shell surfaces follow the solid node/bridge pass so those remain correctly occluded.
        drawCollectedPanels(sphere, geometry, orbit);
        glPopMatrix();
        glPopAttrib();
    }

    private static float portion(DysonSphere sphere, int col, int row) {
        return Math.max(0, Math.min(1, sphere.getNodeBuildingProgress(col, row) / (float) DysonSphere.eachNodeRequiredPart[sphere.size]));
    }

    private static void drawCollectedPanels(DysonSphere sphere, DysonSphereGeometry geometry, float orbit) {
        float[] opacity = new float[geometry.points.length];
        boolean visible = false;
        for (int i = 0; i < opacity.length; i++) {
            opacity[i] = (float) DysonSphereGeometry.fillFraction(sphere, geometry.columns[i], geometry.rows[i]);
            visible |= opacity[i] > 0;
        }
        if (!visible) return;

        FloatBuffer view = INSTANCE.panelView;
        view.clear();
        glGetFloat(GL_MODELVIEW_MATRIX, view);
        List<SurfacePanel> panels = new ArrayList<>();
        for (int i = 0; i < opacity.length; i++) {
            if (opacity[i] <= 0) continue;
            for (DysonSphereGeometry.Panel panel : geometry.panels[i]) {
                double depth = view.get(2) * panel.centre[0] + view.get(6) * panel.centre[1] + view.get(10) * panel.centre[2];
                panels.add(new SurfacePanel(panel, opacity[i], depth));
            }
        }
        panels.sort(Comparator.comparingDouble(panel -> panel.depth));
        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glDisable(GL_TEXTURE_2D);
        // Even the first few absorbed sails should be visible; translucent surfaces must not hide later geometry.
        glDisable(GL_ALPHA_TEST);
        glDepthMask(false);
        glBegin(GL_TRIANGLES);
        for (SurfacePanel panel : panels) {
            glColor4f(0.78f, 0.66f, 0.39f, panel.opacity);
            // Shared, unchanged edges form one continuous surface. Only opacity tracks absorption progress.
            for (double[] point : panel.mesh.vertices) vertex(point, orbit * 0.999);
        }
        glEnd();
        glPopAttrib();
    }

    private static final class SurfacePanel {
        final DysonSphereGeometry.Panel mesh;
        final float opacity;
        final double depth;
        SurfacePanel(DysonSphereGeometry.Panel mesh, float opacity, double depth) {
            this.mesh = mesh; this.opacity = opacity; this.depth = depth;
        }
    }

    private static void vertex(double[] point, double radius) {glVertex3d(point[0] * radius, point[1] * radius, point[2] * radius);}

    private static void drawNode(float arm, int level, int type) {
        float u = level * 32f, v = type * 32f;
        glBegin(GL_TRIANGLES);
        glTexCoord2f((u + 16) / 256f, (v + 3) / 256f); glVertex3f(0, -arm, 0);
        glTexCoord2f((u + 3) / 256f, (v + 27) / 256f); glVertex3f(-0.8660254f * arm, 0.5f * arm, 0);
        glTexCoord2f((u + 29) / 256f, (v + 27) / 256f); glVertex3f(0.8660254f * arm, 0.5f * arm, 0);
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
