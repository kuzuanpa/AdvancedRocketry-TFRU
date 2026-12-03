package zmaster587.advancedRocketry.api.stations;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Export the exact CPU mesh for headless visual inspection, without reproducing the neighbour algorithm. */
public final class DysonSphereGeometryPreview {
    public static void main(String[] args) throws Exception {
        Path destination = Paths.get(args[0]);
        Files.createDirectories(destination.toAbsolutePath().getParent());
        DysonSphere sphere = new DysonSphere((byte) 0);
        DysonSphereGeometry geometry = DysonSphereGeometry.of(sphere.size);
        for (int i = 0; i < geometry.points.length; i++) {
            int x = geometry.columns[i], y = geometry.rows[i];
            sphere.updateNode(x, y, DysonSphere.getMinimumDysonSphereNodeLevel(sphere.size, x, y), i % 6, 620);
        }
        DysonSphereGeometry.Plan plan = geometry.plan(sphere);
        try (PrintWriter out = new PrintWriter(destination.toFile(), "UTF-8")) {
            for (int i = 0; i < geometry.points.length; i++) {
                int x = geometry.columns[i], y = geometry.rows[i];
                out.print("N " + i + " " + x + " " + y + " " + sphere.getNodeLevel(x, y) + " " + sphere.getNodeType(x, y) + " " + geometry.nearestSpacing[i]);
                point(out, geometry.points[i]); out.println();
                for (DysonSphereGeometry.Panel panel : geometry.panels[i]) {
                    out.print("P " + i);
                    for (double[] corner : panel.vertices) point(out, corner);
                    out.println();
                }
            }
            for (DysonSphereGeometry.Ring ring : plan.rings) for (int i = 0; i < ring.ribbon.length; i += 3) {
                out.print("B"); point(out, ring.ribbon[i]); point(out, ring.ribbon[i + 1]); point(out, ring.ribbon[i + 2]); out.println();
            }
            for (double[][] ribbon : plan.ribbons) for (int i = 0; i < ribbon.length; i += 3) {
                out.print("B"); point(out, ribbon[i]); point(out, ribbon[i + 1]); point(out, ribbon[i + 2]); out.println();
            }
        }
        System.out.println("Exported sphere mesh to " + destination);
    }
    private static void point(PrintWriter out, double[] point) {for (double value : point) out.print(" " + value);}
}
