package it.hurts.shatterbyte.reanimal.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.mixin.client.GeoEntityRendererAccessor;
import it.hurts.shatterbyte.reanimal.mixin.client.LivingEntityRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.RenderUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class PerchModel implements VertexConsumer {
    private final boolean referencePose;
    private final Object selectedCube;

    final Set<String> supportBones;
    final List<Box> boxes = new ArrayList<>();
    boolean readable;
    private PerchTexture texture;

    private PerchModel(Object selectedCube, Set<String> supportBones, boolean referencePose) {
        this.referencePose = referencePose;
        this.selectedCube = selectedCube;
        this.supportBones = supportBones;
    }

    static PerchModel capture(LivingEntity entity, float partialTick, Object selectedCube, boolean referencePose) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);

        return capture(renderer, entity, partialTick, selectedCube, referencePose, false, null);
    }

    static PerchModel captureSeated(PerchingAnimalEntity animal) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(animal);

        if (renderer instanceof GeoEntityRenderer<?> geoRenderer && geoRenderer.getGeoModel() instanceof PerchingModel model)
            return capture(renderer, animal, 1F, null, false, true, model.getPerchSupportBones());

        return new PerchModel(null, Set.of(), false);
    }

    static PerchModel captureSurfaces(LivingEntity host, float partialTick, Object selectedCube) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(host);

        return capture(renderer, host, partialTick, selectedCube, false, true, null);
    }

    private static <T extends LivingEntity> PerchModel capture(EntityRenderer<? super T> renderer, T entity, float partialTick, Object selectedCube, boolean referencePose, boolean readTexture, Set<String> supportBones) {
        var model = new PerchModel(selectedCube, supportBones, referencePose);

        var poseStack = new PoseStack();
        var offset = renderer.getRenderOffset(entity, partialTick);

        poseStack.translate(offset.x, offset.y, offset.z);

        if (readTexture)
            model.texture = PerchTexture.get(renderer.getTextureLocation(entity));

        var bodyRot = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        var yaw = Mth.wrapDegrees(Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot) - bodyRot);
        var pitch = entity.getViewXRot(partialTick);

        var speed = entity.isPassenger() ? 0F : Math.min(1F, entity.walkAnimation.speed(partialTick));
        var swing = entity.isPassenger() ? 0F : entity.walkAnimation.position(partialTick) * (entity.isBaby() ? 3F : 1F);

        if (renderer instanceof GeoEntityRenderer<?> geo && entity instanceof GeoAnimatable animatable)
            model.captureGeo(geo, animatable, poseStack, partialTick, swing, speed, bodyRot, yaw, pitch);
        else if (renderer instanceof LivingEntityRenderer<?, ?> living) {
            if (living instanceof PlayerRenderer playerRenderer && entity instanceof AbstractClientPlayer player)
                playerRenderer.setModelProperties(player);

            var access = (LivingEntityRendererAccessor) living;
            var age = access.reanimal$getBob(entity, partialTick);

            var entityModel = (EntityModel<T>) living.getModel();

            access.reanimal$setupRotations(entity, poseStack, age, bodyRot, partialTick);
            poseStack.scale(-1F, -1F, 1F);
            access.reanimal$scale(entity, poseStack, partialTick);
            poseStack.translate(0F, -1.501F, 0F);

            entityModel.attackTime = entity.getAttackAnim(partialTick);
            entityModel.riding = entity.isPassenger();
            entityModel.young = entity.isBaby();

            entityModel.prepareMobModel(entity, swing, speed, partialTick);
            entityModel.setupAnim(entity, swing, speed, age, yaw, pitch);

            entityModel.renderToBuffer(poseStack, model, 0, 0, 1F, 1F, 1F, 1F);
        }

        return model;
    }

    private <T extends Entity & GeoAnimatable> void captureGeo(GeoEntityRenderer<T> renderer, GeoAnimatable animatable, PoseStack poseStack, float partialTick, float swing, float speed, float bodyRot, float yaw, float pitch) {
        var entity = (T) animatable;

        if (this.supportBones == null)
            ((GeoEntityRendererAccessor<T>) renderer).reanimal$applyRotations(entity, poseStack, entity.tickCount + partialTick, bodyRot, partialTick);

        var geoModel = renderer.getGeoModel();
        var baked = geoModel.getBakedModel(geoModel.getModelResource(entity, renderer));

        if (!this.referencePose) {
            var moving = (Math.abs(entity.getDeltaMovement().x) + Math.abs(entity.getDeltaMovement().z)) * 0.5D >= renderer.getMotionAnimThreshold(entity) && speed != 0F;
            var state = new AnimationState<>(entity, swing, speed, partialTick, moving);

            var id = renderer.getInstanceId(entity);

            state.setData(DataTickets.TICK, entity.getTick(entity));
            state.setData(DataTickets.ENTITY, entity);
            state.setData(DataTickets.ENTITY_MODEL_DATA, new EntityModelData(entity.isPassenger(), ((LivingEntity) entity).isBaby(), -yaw, -pitch));

            geoModel.addAdditionalStateData(entity, id, state::setData);

            geoModel.handleAnimations(entity, id, state);
        }

        this.readable = true;

        for (var bone : baked.topLevelBones())
            this.visitBone(bone, poseStack, this.referencePose);
    }

    public void capturePart(ModelPart root, PoseStack poseStack) {
        if (!this.referencePose) {
            this.visitPart(root, poseStack);

            return;
        }

        var parts = root.getAllParts().toList();
        var poses = parts.stream().map(ModelPart::storePose).toList();

        parts.forEach(ModelPart::resetPose);

        this.visitPart(root, poseStack);

        for (var index = 0; index < parts.size(); index++)
            parts.get(index).loadPose(poses.get(index));
    }

    private void visitPart(ModelPart root, PoseStack poseStack) {
        this.readable = true;

        root.visit(poseStack, (pose, path, index, cube) -> {
            if (this.selectedCube != null && this.selectedCube != cube)
                return;

            var part = root;

            if (!part.visible)
                return;

            for (var name : path.split("/")) {
                if (name.isEmpty())
                    continue;

                part = part.getChild(name);

                if (!part.visible)
                    return;
            }

            if (part.skipDraw)
                return;

            var texture = this.textureFor(path);
            var faces = new ArrayList<Face>();
            var visible = texture == null ? faces : new ArrayList<Face>();

            for (var faceIndex = 0; faceIndex < cube.polygons.length; faceIndex++) {
                var polygon = cube.polygons[faceIndex];
                var vertices = polygon.vertices;

                var face = Face.fromVertices(faceIndex, vertex(vertices[0]), vertex(vertices[1]), vertex(vertices[3]), new Vector3f(polygon.normal));

                faces.add(face);

                if (texture != null)
                    texture.addVisible(visible, face, vertices[0].u, vertices[0].v, vertices[1].u, vertices[1].v, vertices[3].u, vertices[3].v);
            }

            this.addBox(path, cube, pose, faces, visible);
        });
    }

    private static Vector3f vertex(ModelPart.Vertex vertex) {
        return new Vector3f(vertex.pos).div(16F);
    }

    private void visitBone(GeoBone bone, PoseStack poseStack, boolean referencePose) {
        if (!referencePose && (bone.getScaleX() == 0F || bone.getScaleY() == 0F || bone.getScaleZ() == 0F))
            return;

        poseStack.pushPose();

        if (referencePose) {
            var initial = bone.getInitialSnapshot();

            RenderUtils.translateToPivotPoint(poseStack, bone);
            poseStack.mulPose(new Quaternionf().rotationZYX(initial.getRotZ(), initial.getRotY(), initial.getRotX()));
            RenderUtils.translateAwayFromPivotPoint(poseStack, bone);
        } else
            RenderUtils.prepMatrixForBone(poseStack, bone);

        if (!bone.isHidden()) {
            var texture = this.textureFor(bone.getName());

            for (var cube : bone.getCubes()) {
                if (cube.quads() == null || this.selectedCube != null && this.selectedCube != cube)
                    continue;

                poseStack.pushPose();

                RenderUtils.translateToPivotPoint(poseStack, cube);
                RenderUtils.rotateMatrixAroundCube(poseStack, cube);
                RenderUtils.translateAwayFromPivotPoint(poseStack, cube);

                var faces = new ArrayList<Face>();
                var visible = texture == null ? faces : new ArrayList<Face>();

                for (var faceIndex = 0; faceIndex < cube.quads().length; faceIndex++) {
                    var quad = cube.quads()[faceIndex];

                    if (quad == null)
                        continue;

                    var vertices = quad.vertices();

                    var face = Face.fromVertices(faceIndex, vertex(vertices[0]), vertex(vertices[1]), vertex(vertices[3]), quad.normal());

                    faces.add(face);

                    if (texture != null)
                        texture.addVisible(visible, face, vertices[0].texU(), vertices[0].texV(), vertices[1].texU(), vertices[1].texV(), vertices[3].texU(), vertices[3].texV());
                }

                this.addBox(bone.getName(), cube, poseStack.last(), faces, visible);

                poseStack.popPose();
            }
        }

        if (!bone.isHidingChildren()) {
            for (var child : bone.getChildBones())
                this.visitBone(child, poseStack, referencePose);
        }

        poseStack.popPose();
    }

    private static Vector3f vertex(GeoVertex vertex) {
        return vertex.position();
    }

    private PerchTexture textureFor(String bone) {
        return this.supportBones == null || this.supportBones.contains(bone) ? this.texture : null;
    }

    private void addBox(String bone, Object cube, PoseStack.Pose pose, List<Face> faces, List<Face> visible) {
        if (visible.isEmpty())
            return;

        var poseMatrix = new Matrix4f(pose.pose());
        var volume = volume(poseMatrix, faces);
        var visibleVolumes = faces.equals(visible) ? List.of(volume) : visible.stream().map(face -> volume(poseMatrix, List.of(face))).toList();

        this.boxes.add(new Box(bone, cube, poseMatrix, new Matrix3f(pose.normal()), visible, volume, visibleVolumes));
    }

    private static PerchVolume volume(Matrix4f pose, List<Face> faces) {
        var min = new Vector3f(Float.POSITIVE_INFINITY);
        var max = new Vector3f(Float.NEGATIVE_INFINITY);

        for (var face : faces) {
            var faceHalfExtent = new Vector3f(face.edge).absolute().add(new Vector3f(face.otherEdge).absolute()).mul(0.5F);

            min.min(new Vector3f(face.center).sub(faceHalfExtent));
            max.max(new Vector3f(face.center).add(faceHalfExtent));
        }

        return new PerchVolume(pose, min, max);
    }

    record Face(int index, Vector3f center, Vector3f normal, Vector3f edge, Vector3f otherEdge) {
        static Face fromVertices(int index, Vector3f firstVertex, Vector3f secondVertex, Vector3f fourthVertex, Vector3f normal) {
            return new Face(index, new Vector3f(secondVertex).add(fourthVertex).mul(0.5F), normal, new Vector3f(secondVertex).sub(firstVertex), new Vector3f(fourthVertex).sub(firstVertex));
        }

        Face section(float start, float end, float otherStart, float otherEnd) {
            var center = new Vector3f(this.center)
                    .fma((start + end - 1F) * 0.5F, this.edge)
                    .fma((otherStart + otherEnd - 1F) * 0.5F, this.otherEdge);

            return new Face(this.index, center, this.normal, new Vector3f(this.edge).mul(Math.abs(end - start)),
                    new Vector3f(this.otherEdge).mul(Math.abs(otherEnd - otherStart)));
        }

        boolean supports(Vector3f anchor, Vector2f availableSpace) {
            var offset = new Vector3f(anchor).sub(this.center);

            if (offset.dot(this.normal) != 0F)
                return false;

            return this.fitsAlong(this.edge, offset, availableSpace.x) && this.fitsAlong(this.otherEdge, offset, availableSpace.y);
        }

        private boolean fitsAlong(Vector3f edge, Vector3f offset, float availableSpace) {
            var axis = edge.maxComponent();
            var distance = Math.abs(2F * offset.get(axis) / edge.get(axis));

            return distance <= availableSpace || Mth.equal(distance, availableSpace);
        }
    }

    record Box(String bone, Object cube, Matrix4f pose, Matrix3f normals, List<Face> faces, PerchVolume volume, List<PerchVolume> visibleVolumes) {
        boolean sharesCubeTransform(Object previousCube) {
            if (this.cube instanceof GeoCube current && previousCube instanceof GeoCube previous) {
                var rotation = current.rotation();
                var hasRotation = rotation.x != 0D || rotation.y != 0D || rotation.z != 0D;

                return rotation.equals(previous.rotation()) && (!hasRotation || current.pivot().equals(previous.pivot()));
            }

            return this.cube.getClass() == previousCube.getClass();
        }

        Face face(int index) {
            for (var face : this.faces) {
                if (face.index == index)
                    return face;
            }

            return null;
        }

        Face top() {
            var topFaceIndex = -1;
            var highestNormalY = 0F;

            for (var face : this.faces) {
                var normalY = this.up(face).y;

                if (normalY > highestNormalY) {
                    topFaceIndex = face.index;
                    highestNormalY = normalY;
                }
            }

            return this.face(topFaceIndex);
        }

        Vector3f up(Face face) {
            return this.normals.transform(face.normal, new Vector3f()).normalize();
        }

        Matrix4f placement(Face face, Vector3f anchor, float yaw) {
            var up = this.up(face);
            var forward = this.pose.transformDirection(new Vector3f(0F, 0F, 1F).rotate(new Quaternionf().rotationTo(new Vector3f(0F, 1F, 0F), face.normal)));
            var right = up.cross(forward, new Vector3f()).normalize();

            return new Matrix4f(new Matrix3f(right, up, right.cross(up, new Vector3f())))
                    .setTranslation(this.pose.transformPosition(anchor, new Vector3f()))
                    .rotateY(yaw);
        }
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        return this;
    }

    @Override
    public void endVertex() {
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
    }

    @Override
    public void unsetDefaultColor() {
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        return this;
    }
}
