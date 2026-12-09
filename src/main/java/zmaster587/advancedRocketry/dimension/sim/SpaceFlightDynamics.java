package zmaster587.advancedRocketry.dimension.sim;

import net.minecraft.util.Vec3;

public final class SpaceFlightDynamics {
	private static final double THRUST = 0.01;
	private static final double BRAKING = 0.02;

	private SpaceFlightDynamics() {}

	public static Vec3 thrust(Vec3 velocity, Vec3 direction, double maxSpeed) {
		Vec3 next = velocity.addVector(direction.xCoord * THRUST, direction.yCoord * THRUST, direction.zCoord * THRUST);
		double speed = next.lengthVector();
		return speed > maxSpeed ? scale(next, maxSpeed / speed) : next;
	}

	public static Vec3 brake(Vec3 velocity) {
		double speed = velocity.lengthVector();
		return speed <= BRAKING ? Vec3.createVectorHelper(0, 0, 0) : scale(velocity, 1 - BRAKING / speed);
	}

	private static Vec3 scale(Vec3 vector, double factor) {
		return Vec3.createVectorHelper(vector.xCoord * factor, vector.yCoord * factor, vector.zCoord * factor);
	}

	public static Approach approach(Vec3 separation, Vec3 relativeVelocity, double captureRadius) {
		double centerDistance = separation.lengthVector();
		double distance = Math.max(0, centerDistance - captureRadius);
		double closing = centerDistance > 0 ? relativeVelocity.dotProduct(separation) / centerDistance : 0;

		double speedSq = relativeVelocity.dotProduct(relativeVelocity);
		double lateralSq = Math.max(0, speedSq - closing * closing);
		double projectedMissSq = centerDistance * centerDistance * lateralSq;
		double radiusSq = captureRadius * captureRadius;
		long eta = -1;
		if (distance > 0 && closing > 0.025 && lateralSq <= speedSq * 0.03 && projectedMissSq <= radiusSq * speedSq) {
			double speed = Math.sqrt(speedSq);
			double along = centerDistance * closing / speed;
			double offset = Math.sqrt(Math.max(0, radiusSq - projectedMissSq / speedSq));
			eta = Math.max(1, (long)Math.ceil((along - offset) / speed / 20));
		}

		boolean brake = closing > 0.12 && distance <= closing * closing / (2 * BRAKING) + closing * 20;
		return new Approach(distance, closing, eta, brake);
	}

	public static final class Approach {
		public final double distance;
		public final double closingSpeed;
		public final long etaSeconds;
		public final boolean brake;

		private Approach(double distance, double closingSpeed, long etaSeconds, boolean brake) {
			this.distance = distance;
			this.closingSpeed = closingSpeed;
			this.etaSeconds = etaSeconds;
			this.brake = brake;
		}
	}
}
