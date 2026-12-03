package zmaster587.advancedRocketry.api.stations;

import net.minecraft.nbt.NBTTagCompound;
import zmaster587.libVulpes.util.SphericalMesh;
import java.util.Arrays;

public final class DysonSphereGeometryRegression {
    public static void main(String[] args) {
        for (byte size = 0; size < 5; size++) checkSize(size);
        checkBlueprintGraphAndFill();
        System.out.println("Dyson sphere geometry regressions passed");
    }

    private static void checkSize(byte size) {
        DysonSphere sphere = new DysonSphere(size);
        int width = DysonSphere.lengthXFromSize[size], height = DysonSphere.lengthYFromSize[size];
        double previous = -91;
        for (int y = 0; y < height; y++) {
            double latitude = DysonSphere.getNodeLatitude(size, y);
            check(latitude > previous, "Shifted latitude rings overlap"); previous = latitude;
            check(Math.abs(latitude + DysonSphere.getNodeLatitude(size, height - 1 - y)) < 1e-5, "Pole adjustment is asymmetric");
            double old = 180 * ((y + .5) / height - .5);
            if (y > 0 && y < height - 1) check(Math.abs(latitude - old) < 1e-5, "Non-polar row moved");
            for (int x = 0; x < width; x++) {
                int level = DysonSphere.getMinimumDysonSphereNodeLevel(size, x, y);
                if (level < 1) continue;
                sphere.updateNode(x, y, level, x % 6, 200 + x + y * width);
                sphere.setAbsorbedSails(x, y, 32L + x + y * width);
            }
        }
        double oldPole = Math.toRadians(180 * (.5 / height - .5));
        check(Math.cos(Math.toRadians(DysonSphere.getNodeLatitude(size, 0))) > Math.cos(oldPole) * 1.6, "Outermost row remained crowded at the pole");
        DysonSphere restored = new DysonSphere().readFromNBT(sphere.writeToNBT());
        check(Arrays.deepEquals(sphere.nodesAbsorbedSails, restored.nodesAbsorbedSails), "Absorbed sail snapshot did not round-trip");
        NBTTagCompound oldSnapshot = sphere.writeToNBT(); oldSnapshot.removeTag("nodesAbsorbedSails");
        restored.readFromNBT(oldSnapshot);
        for (int[] row : restored.nodesAbsorbedSails) for (int value : row) check(value == 0, "Old snapshot retained stale sail fill");

        DysonSphereGeometry geometry = DysonSphereGeometry.of(size);
        DysonSphereGeometry.Plan plan = geometry.plan(sphere);
        check(plan.rings.length == height, "Full blueprint did not create one closed ring per latitude");
        int[] membership = new int[geometry.points.length];
        for (DysonSphereGeometry.Ring ring : plan.rings) {
            check(ring.nodes.length == DysonSphere.getValidNodesInARow(size, ring.row), "Ring lost its planned node members");
            for (int node : ring.nodes) {check(geometry.rows[node] == ring.row, "Ring contains a node from another latitude"); membership[node]++;}
            for (double[] point : ring.ribbon) {
                check(Math.abs(SphericalMesh.dot(point, point) - 1) < 1e-10, "Ring left the shell");
                check(Math.abs(point[1] - Math.sin(ring.latitude - ring.halfWidth)) < 1e-10
                        || Math.abs(point[1] - Math.sin(ring.latitude + ring.halfWidth)) < 1e-10, "Polar ring turned into a zigzag");
            }
        }
        for (int count : membership) check(count == 1, "Node is not on exactly one latitude backbone");
        int[] degree = new int[geometry.points.length], rowLinks = new int[height - 1];
        java.util.Set<String> ports = new java.util.HashSet<>();
        for (int[] edge : plan.edges) {
            int a = edge[0], b = edge[1], row = geometry.rows[a];
            check(geometry.rows[b] == row + 1, "Node bridge skipped a latitude or replaced a ring segment");
            check(++degree[a] <= 2 && ++degree[b] <= 2, "Node acquired too many inter-ring bridges");
            check(ports.add(row + ":" + a) && ports.add(row + ":" + b), "Adjacent rings use a fan of many-to-one bridges");
            double longitude = Math.abs(DysonSphere.getNodeLongitude(size, geometry.columns[a], row)
                    - DysonSphere.getNodeLongitude(size, geometry.columns[b], row + 1));
            longitude = Math.min(longitude, 360 - longitude);
            check(longitude <= 180.0 / Math.min(DysonSphere.getValidNodesInARow(size, row), DysonSphere.getValidNodesInARow(size, row + 1)) + 1e-5,
                    "Inter-ring bridge joined distant longitudes");
            rowLinks[row]++;
        }
        for (int row = 0; row < height - 1; row++) check(rowLinks[row] == Math.min(DysonSphere.getValidNodesInARow(size, row),
                DysonSphere.getValidNodesInARow(size, row + 1)), "Full neighbouring rings did not match their available node ports");
        boolean[] reachable = new boolean[geometry.points.length]; reachable[0] = true;
        for (int pass = 0; pass < reachable.length; pass++) {
            for (DysonSphereGeometry.Ring ring : plan.rings) {
                boolean reached = false;
                for (int node : ring.nodes) reached |= reachable[node];
                if (reached) for (int node : ring.nodes) reachable[node] = true;
            }
            for (int[] edge : plan.edges) if (reachable[edge[0]] || reachable[edge[1]]) reachable[edge[0]] = reachable[edge[1]] = true;
        }
        for (boolean reached : reachable) check(reached, "Complete ring backbones were disconnected: size " + size);
        int cells = 0;
        for (int i = 0; i < geometry.points.length; i++) {
            check(!geometry.panels[i].isEmpty(), "A node has no local sail-fill area");
            for (DysonSphereGeometry.Panel panel : geometry.panels[i]) {
                cells++;
                for (double[] corner : panel.vertices) check(Math.abs(SphericalMesh.dot(corner, corner) - 1) < 1e-10, "Panel left the sphere");
            }
        }
        int bands = 32 + size * 8;
        check(cells == 2 * (bands - 1) * bands * 2, "Panel ownership duplicated or dropped a shell triangle");
    }

    private static void checkBlueprintGraphAndFill() {
        DysonSphere sphere = new DysonSphere((byte) 0);
        sphere.updateNode(0, 4, 2, 0, 0); sphere.updateNode(15, 4, 2, 1, 0);
        DysonSphereGeometry geometry = DysonSphereGeometry.of((byte) 0);
        DysonSphereGeometry.Plan plan = geometry.plan(sphere);
        check(plan.edges.length == 0 && plan.rings.length == 1 && plan.rings[0].nodes.length == 2, "Same-row nodes did not share one continuous ring");
        sphere.updateNode(0, 4, 2, 0, 620); sphere.updateNode(15, 4, 2, 1, 10);
        check(geometry.plan(sphere) == plan, "Construction progress changed blueprint ring positions");
        sphere.updateNode(0, 3, 2, 0, 0);
        DysonSphereGeometry.Plan linked = geometry.plan(sphere);
        check(linked.rings.length == 2 && linked.edges.length == 1, "Neighbouring rings did not get a separate node bridge");
        sphere.updateNode(0, 3, 0, 0, 0);
        sphere.setAbsorbedSails(0, 4, 512);
        near(DysonSphereGeometry.fillFraction(sphere, 0, 4), .5, "Half the sail capacity did not yield half opacity");
        sphere.setAbsorbedSails(0, 4, 1024);
        near(DysonSphereGeometry.fillFraction(sphere, 0, 4), 1, "Full sail capacity did not yield an opaque surface");
        sphere.setAbsorbedSails(0, 4, Long.MAX_VALUE);
        near(DysonSphereGeometry.fillFraction(sphere, 0, 4), 1, "Excess sails overflowed surface opacity");
        sphere.setAbsorbedSails(15, 4, 1024);
        near(DysonSphereGeometry.fillFraction(sphere, 15, 4), 0, "Incomplete node created a sail shell");
        sphere.setAbsorbedSails(0, 4, -1);
        near(DysonSphereGeometry.fillFraction(sphere, 0, 4), 0, "Zero sails retained shell panels");
        sphere.updateNode(15, 4, 0, 0, 0);
        check(geometry.plan(sphere).edges.length == 0, "Deleting a blueprint retained its bridge");
        sphere.updateNode(8, 4, 2, 0, 0);
        check(geometry.plan(sphere).edges.length == 0 && geometry.plan(sphere).rings.length == 1,
                "Same-row distant nodes received a chord instead of a closed ring");
        sphere.updateNode(1, 2, 3, 0, 0);
        check(geometry.plan(sphere).rings.length == 2 && geometry.plan(sphere).edges.length == 0,
                "Node bridges jumped across an unplanned latitude");
    }

    private static void near(double a, double b, String message) {check(Math.abs(a - b) < 1e-8, message);}
    private static void check(boolean value, String message) {if (!value) throw new AssertionError(message);}
}
