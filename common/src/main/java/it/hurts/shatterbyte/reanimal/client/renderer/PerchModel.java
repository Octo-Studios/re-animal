package it.hurts.shatterbyte.reanimal.client.renderer;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoVertex;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class PerchModel {
    private final Object selectedCube;

    final Set<String> supportBones;
    final List<Box> boxes = new ArrayList<>();
    boolean readable;
    private PerchTexture texture;

    private PerchModel(Object selectedCube, Set<String> supportBones) {
        this.selectedCube = selectedCube;
        this.supportBones = supportBones;
    }

    static PerchModel capture(LivingEntity entity, float partialTick, Object selectedCube, boolean referencePose) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);

        return capture(renderer, entity, partialTick, selectedCube, referencePose, false, null);
    }

    static PerchModel captureSeated(PerchingAnimalEntity animal) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(animal);

        if (renderer instanceof GeoEntityRenderer<?, ?> geoRenderer && geoRenderer.getGeoModel() instanceof PerchingModel model)
            return capture(renderer, animal, 1F, null, false, true, model.getPerchSupportBones());

        return new PerchModel(null, Set.of());
    }

    static PerchModel captureSurfaces(LivingEntity host, float partialTick, Object selectedCube) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(host);

        return capture(renderer, host, partialTick, selectedCube, false, true, null);
    }

    private static <T extends LivingEntity, R extends EntityRenderState> PerchModel capture(EntityRenderer<? super T, R> renderer, T entity, float partialTick, Object selectedCube, boolean referencePose, boolean readTexture, Set<String> supportBones) {
        var model = new PerchModel(selectedCube, supportBones);
        var renderState = renderer.createRenderState(entity, partialTick);
        var poseStack = new PoseStack();
        var cameraState = new CameraRenderState();
        var renderOffset = renderer.getRenderOffset(renderState);

        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);

        if (renderer instanceof GeoEntityRenderer<?, R> geoRenderer) {
            var renderPassInfo = RenderPassInfo.create(geoRenderer, renderState, poseStack, cameraState, false);

            if (readTexture)
                model.texture = PerchTexture.get(geoRenderer.getGeoModel().getTextureResource(renderState));

            geoRenderer.scaleModelForRender(renderPassInfo, 1F, 1F);

            if (supportBones == null)
                geoRenderer.adjustRenderPose(renderPassInfo);

            renderPassInfo.captureModelRenderPose();
            renderPassInfo.renderPosed(() -> {
                var rootBones = renderPassInfo.model().topLevelBones();

                if (rootBones.length == 0)
                    model.readable = true;

                for (var bone : rootBones)
                    model.visitBone(bone, poseStack, referencePose);
            });
        } else {
            var collector = new SubmitNodeStorage() {
                private final SubmitNodeCollection collection = new SubmitNodeCollection(this) {
                    @Override
                    public <S> void submitModel(Model<? super S> submittedModel, S modelState, PoseStack modelPoseStack, RenderType renderType, int lightCoords, int overlayCoords, int tintedColor, TextureAtlasSprite sprite, int outlineColor, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
                        if (readTexture)
                            model.texture = PerchTexture.get(renderType, sprite);

                        submittedModel.setupAnim(modelState);

                        var root = submittedModel.root();

                        if (referencePose) {
                            var parts = root.getAllParts();
                            var savedPoses = parts.stream().map(ModelPart::storePose).toList();

                            parts.forEach(ModelPart::resetPose);

                            model.visitPart(root, modelPoseStack);

                            for (var partIndex = 0; partIndex < parts.size(); partIndex++)
                                parts.get(partIndex).loadPose(savedPoses.get(partIndex));
                        } else
                            model.visitPart(root, modelPoseStack);
                    }
                };

                @Override
                public SubmitNodeCollection order(int order) {
                    return this.collection;
                }
            };

            renderer.submit(renderState, poseStack, collector, cameraState);
        }

        return model;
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
                var vertices = polygon.vertices();

                var face = Face.fromVertices(faceIndex, vertex(vertices[0]), vertex(vertices[1]), vertex(vertices[3]), new Vector3f(polygon.normal()));

                faces.add(face);

                if (texture != null)
                    texture.addVisible(visible, face, vertices[0].u(), vertices[0].v(), vertices[1].u(), vertices[1].v(), vertices[3].u(), vertices[3].v());
            }

            this.addBox(path, cube, pose, faces, visible);
        });
    }

    private static Vector3f vertex(ModelPart.Vertex vertex) {
        return new Vector3f(vertex.worldX(), vertex.worldY(), vertex.worldZ());
    }

    private void visitBone(GeoBone bone, PoseStack poseStack, boolean referencePose) {
        if (bone instanceof CuboidGeoBone)
            this.readable = true;

        var snapshot = bone.frameSnapshot;

        if (snapshot != null && (snapshot.getScaleX() == 0F || snapshot.getScaleY() == 0F || snapshot.getScaleZ() == 0F))
            return;

        poseStack.pushPose();

        if (referencePose)
            bone.frameSnapshot = null;

        RenderUtil.prepMatrixForBone(poseStack, bone);

        bone.frameSnapshot = snapshot;

        if (bone instanceof CuboidGeoBone cuboid && (snapshot == null || !snapshot.isHidden())) {
            var texture = this.textureFor(bone.name());

            for (var cube : cuboid.cubes) {
                if (cube.quads() == null || this.selectedCube != null && this.selectedCube != cube)
                    continue;

                poseStack.pushPose();

                cube.translateToPivotPoint(poseStack);
                cube.rotate(poseStack);
                cube.translateAwayFromPivotPoint(poseStack);

                var faces = new ArrayList<Face>();
                var visible = texture == null ? faces : new ArrayList<Face>();

                for (var faceIndex = 0; faceIndex < cube.quads().length; faceIndex++) {
                    var quad = cube.quads()[faceIndex];

                    if (quad == null)
                        continue;

                    var vertices = quad.vertices();

                    var face = Face.fromVertices(faceIndex, vertex(vertices[0]), vertex(vertices[1]), vertex(vertices[3]), quad.normalVec());

                    faces.add(face);

                    if (texture != null)
                        texture.addVisible(visible, face, vertices[0].texU(), vertices[0].texV(), vertices[1].texU(), vertices[1].texV(), vertices[3].texU(), vertices[3].texV());
                }

                this.addBox(bone.name(), cube, poseStack.last(), faces, visible);

                poseStack.popPose();
            }
        }

        if (snapshot == null || !snapshot.areChildrenHidden()) {
            for (var child : bone.children())
                this.visitBone(child, poseStack, referencePose);
        }

        poseStack.popPose();
    }

    private static Vector3f vertex(GeoVertex vertex) {
        return new Vector3f(vertex.posX(), vertex.posY(), vertex.posZ());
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
}
