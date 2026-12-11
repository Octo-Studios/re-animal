package it.hurts.shatterbyte.reanimal.client.renderer;

import org.joml.Matrix4f;
import org.joml.Vector3f;

final class PerchVolume {
    private final Vector3f center;
    private final Vector3f[] edges;
    private final Vector3f halfSize;
    private final Vector3f extent;

    PerchVolume(Matrix4f pose, Vector3f min, Vector3f max) {
        this(pose.transformPosition(new Vector3f(min).add(max).mul(0.5F)), new Vector3f[]{
                pose.transformDirection(new Vector3f(1F, 0F, 0F)),
                pose.transformDirection(new Vector3f(0F, 1F, 0F)),
                pose.transformDirection(new Vector3f(0F, 0F, 1F))
        }, new Vector3f(max).sub(min).mul(0.5F));
    }

    private PerchVolume(Vector3f center, Vector3f[] edges, Vector3f halfSize) {
        this.center = center;
        this.edges = edges;
        this.halfSize = halfSize;
        this.extent = new Vector3f(edges[0]).absolute().mul(halfSize.x)
                .fma(halfSize.y, new Vector3f(edges[1]).absolute())
                .fma(halfSize.z, new Vector3f(edges[2]).absolute());
    }

    PerchVolume transform(Matrix4f pose) {
        return new PerchVolume(pose.transformPosition(this.center, new Vector3f()), new Vector3f[]{
                pose.transformDirection(this.edges[0], new Vector3f()),
                pose.transformDirection(this.edges[1], new Vector3f()),
                pose.transformDirection(this.edges[2], new Vector3f())
        }, this.halfSize);
    }

    float bottom() {
        return this.center.y - this.extent.y;
    }

    boolean extendsAbove(Vector3f normal, float plane) {
        return this.center.dot(normal) + this.radius(normal) > Math.nextUp(plane);
    }

    boolean intersects(PerchVolume other) {
        var centerOffset = other.center.sub(this.center, new Vector3f());

        if (Math.abs(centerOffset.x) >= this.extent.x + other.extent.x
                || Math.abs(centerOffset.y) >= this.extent.y + other.extent.y
                || Math.abs(centerOffset.z) >= this.extent.z + other.extent.z)
            return false;

        var axis = new Vector3f();

        for (var edgeIndex = 0; edgeIndex < 3; edgeIndex++) {
            var nextEdgeIndex = (edgeIndex + 1) % 3;

            if (this.separated(other, this.edges[edgeIndex].cross(this.edges[nextEdgeIndex], axis), centerOffset)
                    || this.separated(other, other.edges[edgeIndex].cross(other.edges[nextEdgeIndex], axis), centerOffset))
                return false;

            for (var edge : other.edges) {
                if (this.separated(other, this.edges[edgeIndex].cross(edge, axis), centerOffset))
                    return false;
            }
        }

        return true;
    }

    private boolean separated(PerchVolume other, Vector3f axis, Vector3f centerOffset) {
        if (axis.lengthSquared() == 0F)
            return false;

        var combinedRadius = this.radius(axis) + other.radius(axis);

        return Math.abs(centerOffset.dot(axis)) >= Math.nextDown(combinedRadius);
    }

    private float radius(Vector3f axis) {
        return Math.abs(axis.dot(this.edges[0])) * this.halfSize.x
                + Math.abs(axis.dot(this.edges[1])) * this.halfSize.y
                + Math.abs(axis.dot(this.edges[2])) * this.halfSize.z;
    }
}
