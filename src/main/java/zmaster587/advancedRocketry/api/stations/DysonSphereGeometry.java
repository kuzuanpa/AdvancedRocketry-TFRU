package zmaster587.advancedRocketry.api.stations;

import zmaster587.libVulpes.util.SphericalMesh;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Shared CPU mesh for sky, console projection and regression previews. No OpenGL or client-only types. */
public final class DysonSphereGeometry {
    private static final DysonSphereGeometry[] SIZES = new DysonSphereGeometry[DysonSphere.lengthXFromSize.length];
    private static final Map<DysonSphere, Plan> PLANS = new WeakHashMap<>();
    public final int[] columns, rows;
    public final double[][] points;
    public final double[] nearestSpacing;
    public final List<Panel>[] panels;

    public static DysonSphereGeometry of(byte size) {
        if (!DysonSphere.isValidSize(size)) throw new IllegalArgumentException("Invalid sphere size");
        if (SIZES[size] == null) SIZES[size] = new DysonSphereGeometry(size);
        return SIZES[size];
    }

    @SuppressWarnings("unchecked")
    private DysonSphereGeometry(byte size) {
        List<Integer> xs = new ArrayList<>(), ys = new ArrayList<>();
        for (int row = 0; row < DysonSphere.lengthYFromSize[size]; row++) for (int col = 0; col < DysonSphere.lengthXFromSize[size]; col++) {
            if (DysonSphere.getMinimumDysonSphereNodeLevel(size, col, row) > 0) {xs.add(col); ys.add(row);}
        }
        columns = new int[xs.size()]; rows = new int[xs.size()]; points = new double[xs.size()][];
        nearestSpacing = new double[xs.size()]; panels = new List[xs.size()];
        for (int i = 0; i < points.length; i++) {
            columns[i] = xs.get(i); rows[i] = ys.get(i); panels[i] = new ArrayList<>();
            points[i] = SphericalMesh.direction(Math.toRadians(DysonSphere.getNodeLongitude(size, columns[i], rows[i])), Math.toRadians(DysonSphere.getNodeLatitude(size, rows[i])));
        }
        for (int i = 0; i < points.length; i++) {
            double nearest = Math.PI;
            for (int j = 0; j < points.length; j++) if (i != j) nearest = Math.min(nearest, SphericalMesh.angle(points[i], points[j]));
            nearestSpacing[i] = nearest;
        }
        // Each small shell triangle belongs to exactly one valid grid node, including across the longitude seam.
        int bands = 32 + size * 8, slices = bands * 2;
        for (int band = 0; band < bands; band++) for (int slice = 0; slice < slices; slice++) {
            double south = -Math.PI / 2 + Math.PI * band / bands, north = -Math.PI / 2 + Math.PI * (band + 1) / bands;
            double west = 2 * Math.PI * slice / slices, east = 2 * Math.PI * (slice + 1) / slices;
            double[] a = SphericalMesh.direction(west, south), b = SphericalMesh.direction(east, south);
            double[] c = SphericalMesh.direction(east, north), d = SphericalMesh.direction(west, north);
            if (band > 0) addPanel(a, b, c);
            if (band < bands - 1) addPanel(a, c, d);
        }
    }

    private void addPanel(double[] a, double[] b, double[] c) {
        Panel panel = new Panel(a, b, c);
        int owner = 0;
        double nearest = -2;
        for (int i = 0; i < points.length; i++) {
            double dot = SphericalMesh.dot(points[i], panel.centre);
            if (dot > nearest) {nearest = dot; owner = i;}
        }
        panels[owner].add(panel);
    }

    public Plan plan(DysonSphere sphere) {
        Plan previous = PLANS.get(sphere);
        if (previous != null && previous.geometry == this && Arrays.deepEquals(previous.levels, sphere.nodesLevel) && Arrays.deepEquals(previous.types, sphere.nodesType)) return previous;
        boolean[] selected = new boolean[points.length];
        for (int i = 0; i < points.length; i++) selected[i] = DysonSphere.isValidBlueprint(sphere.size, columns[i], rows[i], sphere.getNodeLevel(columns[i], rows[i]), sphere.getNodeType(columns[i], rows[i]));
        List<Ring> rings = new ArrayList<>();
        for (int row = 0; row < sphere.nodesLevel.length; row++) {
            List<Integer> nodes = new ArrayList<>();
            double spacing = Math.PI;
            for (int i = 0; i < points.length; i++) if (rows[i] == row && selected[i]) {
                nodes.add(i); spacing = Math.min(spacing, nearestSpacing[i]);
            }
            if (nodes.isEmpty()) continue;
            int[] members = new int[nodes.size()];
            for (int i = 0; i < members.length; i++) members[i] = nodes.get(i);
            rings.add(new Ring(row, members, Math.toRadians(DysonSphere.getNodeLatitude(sphere.size, row)),
                    Math.min(0.0035, spacing * 0.04), Math.max(64, DysonSphere.getValidNodesInARow(sphere.size, row) * 8)));
        }
        List<int[]> edges = new ArrayList<>();
        // Rings are the continuous backbone. Inter-row links are separate, one-to-one local node matches.
        for (int row = 0; row < sphere.nodesLevel.length - 1; row++) {
            List<CrossLink> candidates = new ArrayList<>();
            double maxLongitude = 180.0 / Math.min(DysonSphere.getValidNodesInARow(sphere.size, row), DysonSphere.getValidNodesInARow(sphere.size, row + 1));
            for (int a = 0; a < points.length; a++) if (selected[a] && rows[a] == row) {
                for (int b = 0; b < points.length; b++) if (selected[b] && rows[b] == row + 1) {
                    double longitude = Math.abs(DysonSphere.getNodeLongitude(sphere.size, columns[a], row)
                            - DysonSphere.getNodeLongitude(sphere.size, columns[b], row + 1));
                    longitude = Math.min(longitude, 360 - longitude);
                    if (longitude <= maxLongitude + 1e-5) candidates.add(new CrossLink(a, b, longitude));
                }
            }
            candidates.sort(Comparator.comparingDouble((CrossLink link) -> link.longitude).thenComparingInt(link -> link.a).thenComparingInt(link -> link.b));
            boolean[] matched = new boolean[points.length];
            for (CrossLink link : candidates) if (!matched[link.a] && !matched[link.b]) {
                matched[link.a] = matched[link.b] = true;
                edges.add(new int[]{link.a, link.b});
            }
        }
        Plan result = new Plan(this, sphere.nodesLevel, sphere.nodesType, rings.toArray(new Ring[rings.size()]), edges.toArray(new int[edges.size()][]));
        PLANS.put(sphere, result);
        return result;
    }

    /** Absorption progress controls opacity of the entire fixed surface, never its area. */
    public static double fillFraction(DysonSphere sphere, int col, int row) {
        int level = sphere.getNodeLevel(col, row);
        if (!DysonSphere.isValidBlueprint(sphere.size, col, row, level, sphere.getNodeType(col, row))
                || sphere.getNodeBuildingProgress(col, row) < DysonSphere.eachNodeRequiredPart[sphere.size]) return 0;
        return Math.min(1, sphere.getAbsorbedSails(col, row) / (512.0 * level));
    }

    public static final class Plan {
        final DysonSphereGeometry geometry;
        final byte[][] levels, types;
        public final Ring[] rings;
        public final int[][] edges;
        public final double[][][] ribbons;
        Plan(DysonSphereGeometry geometry, byte[][] source, byte[][] sourceTypes, Ring[] rings, int[][] edges) {
            this.geometry = geometry; this.rings = rings; this.edges = edges;
            levels = new byte[source.length][]; types = new byte[source.length][];
            for (int i = 0; i < source.length; i++) {levels[i] = source[i].clone(); types[i] = sourceTypes[i].clone();}
            ribbons = new double[edges.length][][];
            for (int i = 0; i < edges.length; i++) {
                int a = edges[i][0], b = edges[i][1];
                double length = SphericalMesh.angle(geometry.points[a], geometry.points[b]);
                ribbons[i] = SphericalMesh.ribbon(geometry.points[a], geometry.points[b], Math.min(0.0028, Math.min(geometry.nearestSpacing[a], geometry.nearestSpacing[b]) * 0.035), Math.max(2, (int) Math.ceil(length * 32)));
            }
        }
    }

    public static final class Ring {
        public final int row;
        public final int[] nodes;
        public final double latitude, halfWidth;
        public final double[][] ribbon;
        Ring(int row, int[] nodes, double latitude, double halfWidth, int segments) {
            this.row = row; this.nodes = nodes; this.latitude = latitude; this.halfWidth = halfWidth;
            ribbon = SphericalMesh.latitudeRing(latitude, halfWidth, segments);
        }
    }

    private static final class CrossLink {
        final int a, b;
        final double longitude;
        CrossLink(int a, int b, double longitude) {this.a = a; this.b = b; this.longitude = longitude;}
    }

    public static final class Panel {
        public final double[][] vertices;
        public final double[] centre;
        Panel(double[] a, double[] b, double[] c) {
            vertices = new double[][]{a, b, c};
            centre = SphericalMesh.normalize(a[0] + b[0] + c[0], a[1] + b[1] + c[1], a[2] + b[2] + c[2]);
        }
    }
}
