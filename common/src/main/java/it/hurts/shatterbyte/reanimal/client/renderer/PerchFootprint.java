package it.hurts.shatterbyte.reanimal.client.renderer;

import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

record PerchFootprint(Vector3f center, float width, float depth) {
    static PerchFootprint from(PerchModel model, float scale) {
        if (model.supportBones.isEmpty())
            return null;

        var min = new Vector3f(Float.POSITIVE_INFINITY);
        var max = new Vector3f(Float.NEGATIVE_INFINITY);

        var visibleBottom = Float.POSITIVE_INFINITY;

        for (var bone : model.supportBones) {
            var boxes = model.boxes.stream().filter(box -> box.bone().equals(bone)).toList();

            if (boxes.isEmpty())
                return null;

            var sole = boxes.stream().mapToDouble(box -> box.volume().bottom()).min().orElseThrow();

            for (var box : boxes) {
                if (Mth.equal(box.volume().bottom(), sole))
                    box.volume().includeBottomCorners(min, max);

                for (var surface : box.visibleVolumes())
                    visibleBottom = Math.min(visibleBottom, surface.bottom());
            }
        }

        var center = new Vector3f((min.x + max.x) * 0.5F, visibleBottom, (min.z + max.z) * 0.5F).mul(scale);

        return new PerchFootprint(center, (max.x - min.x) * scale, (max.z - min.z) * scale);
    }

    Vector2f availableSpace(PerchModel.Box box, PerchModel.Face face, float yaw) {
        if (face.edge().lengthSquared() == 0F || face.otherEdge().lengthSquared() == 0F)
            return null;

        var toCube = new Matrix4f(box.pose()).invertAffine().mul(box.placement(face, face.center(), yaw));
        var span = toCube.transformDirection(new Vector3f(this.width, 0F, 0F)).absolute()
                .add(toCube.transformDirection(new Vector3f(0F, 0F, this.depth)).absolute());
        var alongEdge = 1F - span.get(face.edge().maxComponent()) / face.edge().length();
        var alongOtherEdge = 1F - span.get(face.otherEdge().maxComponent()) / face.otherEdge().length();

        if (alongEdge < 0F && !Mth.equal(alongEdge, 0F) || alongOtherEdge < 0F && !Mth.equal(alongOtherEdge, 0F))
            return null;

        return new Vector2f(Math.max(0F, alongEdge), Math.max(0F, alongOtherEdge));
    }
}