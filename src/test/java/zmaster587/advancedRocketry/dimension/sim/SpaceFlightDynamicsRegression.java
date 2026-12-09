package zmaster587.advancedRocketry.dimension.sim;

import net.minecraft.util.Vec3;

public final class SpaceFlightDynamicsRegression {
	public static void main(String[] args) {
		Vec3 forward = Vec3.createVectorHelper(1, 0, 0);
		Vec3 diagonal = Vec3.createVectorHelper(1, 0, 1).normalize();
		for (double cap : new double[] {1, 8}) {
			assertNear(cap, SpaceFlightDynamics.thrust(Vec3.createVectorHelper(cap, 0, 0), forward, cap).lengthVector());
			Vec3 diagonalVelocity = Vec3.createVectorHelper(diagonal.xCoord * cap, 0, diagonal.zCoord * cap);
			assertNear(cap, SpaceFlightDynamics.thrust(diagonalVelocity, diagonal, cap).lengthVector());
		}

		Vec3 motion = Vec3.createVectorHelper(-0.03, 0.04, 0);
		Vec3 slowed = SpaceFlightDynamics.brake(motion);
		assertNear(0.03, slowed.lengthVector());
		assertNear(-0.018, slowed.xCoord);
		slowed = SpaceFlightDynamics.brake(SpaceFlightDynamics.brake(slowed));
		assertNear(0, slowed.lengthVector());

		Vec3 target = Vec3.createVectorHelper(110, 0, 0);
		SpaceFlightDynamics.Approach approach = SpaceFlightDynamics.approach(target, forward, 10);
		assertNear(100, approach.distance);
		assertNear(1, approach.closingSpeed);
		if (approach.etaSeconds != 5 || approach.brake) throw new AssertionError("Unexpected direct approach");

		Vec3 missesBoundary = Vec3.createVectorHelper(1, 0, 0.15);
		if (SpaceFlightDynamics.approach(target, missesBoundary, 10).etaSeconds != -1)
			throw new AssertionError("A trajectory missing the capture sphere must have no ETA");
		if (SpaceFlightDynamics.approach(target, Vec3.createVectorHelper(-1, 0, 0), 10).etaSeconds != -1)
			throw new AssertionError("A departing rocket must have no ETA");
		if (!SpaceFlightDynamics.approach(Vec3.createVectorHelper(20, 0, 0), forward, 10).brake)
			throw new AssertionError("A close, fast approach should suggest braking");
	}

	private static void assertNear(double expected, double actual) {
		if (Math.abs(expected - actual) > 1e-8) throw new AssertionError("Expected " + expected + ", got " + actual);
	}
}
