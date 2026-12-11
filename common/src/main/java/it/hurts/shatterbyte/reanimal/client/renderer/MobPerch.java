package it.hurts.shatterbyte.reanimal.client.renderer;

import com.geckolib.constant.dataticket.DataTicket;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

public final class MobPerch {
    public static final DataTicket<Matrix4f> TRANSFORM = DataTicket.create("reanimal_mob_perch", Matrix4f.class);

    private static final Map<Entity, Attachment> ATTACHMENTS = new WeakHashMap<>();

    private MobPerch() {
    }

    public static Matrix4f extract(LivingEntity animal, EntityRenderState animalState, float partialTick) {
        if (animal instanceof PerchingAnimalEntity perched) {
            var host = perched.getPerchHost();

            return host == null ? null : relativeToAnimal(ObservedPerch.render(perched, host, partialTick), host, animalState, partialTick);
        }

        if (!(animal.getVehicle() instanceof LivingEntity host)) {
            ATTACHMENTS.remove(animal);

            return null;
        }

        return extractAttachment(animal, host, animalState, partialTick, null);
    }

    public static Matrix4f extract(GlowStickEntity stick, EntityRenderState stickState, float partialTick) {
        var host = stick.getAttachedEntity();

        if (host == null) {
            ATTACHMENTS.remove(stick);

            return null;
        }

        var attachmentPoint = stick.getPosition(partialTick).subtract(host.getPosition(partialTick));

        return extractAttachment(stick, host, stickState, partialTick, attachmentPoint.toVector3f());
    }

    private static Matrix4f extractAttachment(Entity animal, LivingEntity host, EntityRenderState animalState, float partialTick, Vector3f attachmentPoint) {
        var attachment = ATTACHMENTS.get(animal);

        if (attachment == null || attachment.hostId != host.getId()) {
            var model = PerchModel.capture(host, partialTick, null, attachmentPoint == null, false);
            var target = attachmentPoint == null ? host.getPassengerRidingPosition(animal).subtract(host.position()).toVector3f() : attachmentPoint;
            var bestScore = Float.NEGATIVE_INFINITY;

            for (var box : model.boxes) {
                var topFace = box.top();

                for (var face : box.faces()) {
                    if (attachmentPoint == null && face != topFace)
                        continue;

                    var edge = box.pose().transformDirection(face.edge(), new Vector3f());
                    var otherEdge = box.pose().transformDirection(face.otherEdge(), new Vector3f());

                    if (edge.lengthSquared() == 0F || otherEdge.lengthSquared() == 0F)
                        continue;

                    var anchor = new Vector3f(face.center());
                    var center = box.pose().transformPosition(anchor, new Vector3f());
                    var offsetFromCenter = new Vector3f(target).sub(center);
                    float score;

                    if (attachmentPoint == null) {
                        var up = box.up(face);

                        offsetFromCenter.y -= offsetFromCenter.dot(up) / up.y;

                        if (Math.abs(offsetFromCenter.dot(edge)) > edge.lengthSquared() * 0.5F
                                || Math.abs(offsetFromCenter.dot(otherEdge)) > otherEdge.lengthSquared() * 0.5F)
                            continue;

                        score = center.y + offsetFromCenter.y;
                    } else {
                        anchor.fma(Mth.clamp(offsetFromCenter.dot(edge) / edge.lengthSquared(), -0.5F, 0.5F), face.edge()).fma(Mth.clamp(offsetFromCenter.dot(otherEdge) / otherEdge.lengthSquared(), -0.5F, 0.5F), face.otherEdge());

                        score = -box.pose().transformPosition(anchor, new Vector3f()).distanceSquared(attachmentPoint);
                    }

                    if (score > bestScore) {
                        bestScore = score;

                        attachment = new Attachment(host.getId(), box.bone(), box.cube(), face.index(), anchor);
                    }
                }
            }

            if (attachment == null || attachment.hostId != host.getId())
                return null;

            ATTACHMENTS.put(animal, attachment);
        }

        var model = PerchModel.capture(host, partialTick, attachment.cube, false, false);

        for (var box : model.boxes) {
            if (!box.bone().equals(attachment.bone))
                continue;

            var face = attachmentPoint == null ? box.top() : box.face(attachment.face);

            if (face != null)
                return relativeToAnimal(box.placement(face, attachmentPoint == null ? face.center() : attachment.anchor, 0F), host, animalState, partialTick);
        }

        ATTACHMENTS.remove(animal);

        return null;
    }

    private static Matrix4f relativeToAnimal(Matrix4f pose, LivingEntity host, EntityRenderState animalState, float partialTick) {
        if (pose == null)
            return null;

        return new Matrix4f().translation(
                (float) (Mth.lerp(partialTick, host.xOld, host.getX()) - animalState.x),
                (float) (Mth.lerp(partialTick, host.yOld, host.getY()) - animalState.y),
                (float) (Mth.lerp(partialTick, host.zOld, host.getZ()) - animalState.z)).mul(pose);
    }

    private record Attachment(int hostId, String bone, Object cube, int face, Vector3f anchor) {
    }
}
