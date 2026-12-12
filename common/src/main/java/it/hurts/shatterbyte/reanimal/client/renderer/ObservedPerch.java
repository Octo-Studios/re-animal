package it.hurts.shatterbyte.reanimal.client.renderer;

import it.hurts.shatterbyte.reanimal.common.entity.PerchReport;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.common.entity.VariantAnimal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class ObservedPerch {
    private static final Map<PerchingAnimalEntity, ObservedPerch> PLACEMENTS = new WeakHashMap<>();

    private static final float MIN_PERCH_UPWARD = Mth.cos(PerchingAnimalEntity.MAX_PERCH_TILT * Mth.DEG_TO_RAD);

    private final int hostId;
    private final int seed;
    private final float[] candidateYaws;

    private final float animalWidth;

    private EntityRenderer<?, ?> bodyRenderer;
    private int bodyVariant;
    private List<PerchVolume> bodyVolumes;
    private PerchFootprint footprint;

    private Site site;
    private PerchReport.Result lastReport;
    private Vector3f position;
    private Vector3f normal;
    private Vector3f reportedPosition;
    private Vector3f reportedNormal;

    private ObservedPerch(PerchingAnimalEntity animal, LivingEntity host) {
        this.hostId = host.getId();
        this.animalWidth = animal.getBbWidth();
        this.seed = animal.getPerchSeed();

        var yaw = RandomSource.create(this.seed).nextFloat() * Mth.TWO_PI;
        var alignedYaw = Math.round(yaw / Mth.HALF_PI) * Mth.HALF_PI;

        this.candidateYaws = new float[]{yaw, alignedYaw, alignedYaw + Mth.HALF_PI, alignedYaw - Mth.HALF_PI, alignedYaw + Mth.PI};
    }

    private void updateBody(PerchingAnimalEntity animal, int variant) {
        var seatedAnimal = (PerchingAnimalEntity) animal.getType().create(animal.level(), EntitySpawnReason.LOAD);

        seatedAnimal.setId(-1);
        seatedAnimal.snapTo(animal.position(), 0F, 0F);
        seatedAnimal.setOnGround(true);

        if (seatedAnimal instanceof VariantAnimal variantAnimal)
            variantAnimal.setVariant(variant);

        var model = PerchModel.captureSeated(seatedAnimal);
        var bodyScale = animal.getScale() / seatedAnimal.getScale();

        this.footprint = PerchFootprint.from(model, bodyScale);

        var scale = new Matrix4f().scaling(bodyScale);

        this.bodyVolumes = model.boxes.stream().flatMap(box -> box.visibleVolumes().stream()).map(volume -> volume.transform(scale)).toList();
    }

    private static ObservedPerch getPlacement(PerchingAnimalEntity animal, LivingEntity host) {
        var placement = PLACEMENTS.get(animal);

        if (placement == null || placement.hostId != host.getId() || placement.seed != animal.getPerchSeed()) {
            placement = new ObservedPerch(animal, host);

            PLACEMENTS.put(animal, placement);
        }

        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(animal);
        var variant = animal instanceof VariantAnimal variantAnimal ? variantAnimal.getVariant() : 0;

        if (placement.bodyRenderer != renderer || placement.bodyVariant != variant) {
            placement.updateBody(animal, variant);
            placement.bodyRenderer = renderer;
            placement.bodyVariant = variant;
        }

        return placement;
    }

    public static void tick(PerchingAnimalEntity animal) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.gui.overlay() instanceof LoadingOverlay)
            return;

        if (minecraft.player == null || animal.getPerchObserverId() != minecraft.player.getId()) {
            var placement = PLACEMENTS.get(animal);

            if (placement != null) {
                if (!animal.isPerched())
                    PLACEMENTS.remove(animal);
                else
                    placement.lastReport = null;
            }

            return;
        }

        if (!(animal.level().getEntity(animal.getObservedHostId()) instanceof LivingEntity host)) {
            var placement = PLACEMENTS.get(animal);

            if (placement != null && placement.lastReport == PerchReport.Result.AVAILABLE)
                placement.report(animal, PerchReport.Result.UNREADABLE);

            return;
        }

        var placement = getPlacement(animal, host);

        if (placement.lastReport == PerchReport.Result.BLOCKED || placement.lastReport == PerchReport.Result.UNREADABLE)
            return;

        var model = PerchModel.captureSurfaces(host, 1F, null);
        var result = PerchReport.Result.UNREADABLE;
        var previousPosition = placement.position;
        var previousNormal = placement.normal;

        if (model.readable && !placement.bodyVolumes.isEmpty()) {
            if (placement.footprint != null && placement.site == null)
                placement.selectSite(animal, host, model);

            result = placement.footprint != null && placement.isSiteAvailable(model, animal, host) ? PerchReport.Result.AVAILABLE : PerchReport.Result.BLOCKED;
        }

        if (placement.lastReport != result || result == PerchReport.Result.AVAILABLE
                && placement.surfaceMoved(previousPosition, previousNormal))
            placement.report(animal, result);
    }

    private boolean surfaceMoved(Vector3f previousPosition, Vector3f previousNormal) {
        if (this.position.equals(this.reportedPosition) && this.normal.equals(this.reportedNormal))
            return false;

        if (this.position.equals(previousPosition) && this.normal.equals(previousNormal))
            return true;

        var halfFootSpan = Math.min(this.footprint.width(), this.footprint.depth()) * 0.5F;

        return this.position.distanceSquared(this.reportedPosition) > halfFootSpan * halfFootSpan
                || this.normal.distanceSquared(this.reportedNormal) * Mth.square(this.animalWidth * 0.5F) > halfFootSpan * halfFootSpan;
    }

    private void report(PerchingAnimalEntity animal, PerchReport.Result result) {
        var available = result == PerchReport.Result.AVAILABLE;
        var offset = available ? this.position : new Vector3f();
        var normal = available ? this.normal : new Vector3f();

        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(new PerchReport(animal.getId(), this.hostId, this.seed, result, offset, normal)));

        this.reportedPosition = offset;
        this.reportedNormal = normal;

        this.lastReport = result;
    }

    static Matrix4f render(PerchingAnimalEntity animal, LivingEntity host, float partialTick) {
        var placement = getPlacement(animal, host);

        if (placement.footprint == null)
            return null;

        var model = PerchModel.captureSurfaces(host, partialTick, placement.site == null ? null : placement.site.cube);

        if (placement.site == null)
            placement.selectSite(animal, host, model);
        else if (model.boxes.isEmpty())
            model = PerchModel.captureSurfaces(host, partialTick, null);

        if (placement.site != null) {
            var support = placement.findSupport(model);

            if (support != null)
                return placement.bodyPose(support, placement.site.face, placement.site.anchor, placement.site.yaw);

            if (placement.lastReport == null) {
                placement.site = null;
                placement.position = null;
            }
        }

        return null;
    }

    private void selectSite(PerchingAnimalEntity animal, LivingEntity host, PerchModel model) {
        if (this.footprint == null)
            return;

        var occupiedPerches = new ArrayList<ObservedPerch>();

        for (var other : PerchingAnimalEntity.getPerchedAnimals(host)) {
            if (other == animal)
                continue;

            var placement = getPlacement(other, host);

            if (placement.site == null && (!animal.isPerched() || other.getId() < animal.getId()))
                placement.selectSite(other, host, model);

            if (placement.position != null)
                occupiedPerches.add(placement);
        }

        for (var entry : PLACEMENTS.entrySet()) {
            var other = entry.getKey();
            var placement = entry.getValue();

            if (other != animal && !other.isPerched() && other.level() == host.level() && other.getObservedHostId() == host.getId()
                    && placement.lastReport == PerchReport.Result.AVAILABLE && placement.position != null)
                occupiedPerches.add(placement);
        }

        var random = RandomSource.create(this.seed);
        var bestRank = Long.MIN_VALUE;
        var bestDistance = Double.POSITIVE_INFINITY;
        var rotation = host.yBodyRot * Mth.DEG_TO_RAD;
        var contact = animal.getPerchContact(host).subtract(host.position()).toVector3f().rotateY(rotation);
        var approach = animal.getBoundingBox().getCenter().subtract(host.position()).toVector3f();
        var preferNearest = animal.isPerched() || animal.canClingToPerch();

        for (var box : model.boxes) {
            for (var face : box.faces()) {
                var up = box.up(face);

                if (!animal.canClingToPerch() && up.y < MIN_PERCH_UPWARD)
                    continue;

                var faceWidth = box.pose().transformDirection(face.edge(), new Vector3f()).length();
                var faceDepth = box.pose().transformDirection(face.otherEdge(), new Vector3f()).length();

                for (var yaw : this.candidateYaws) {
                    var space = this.footprint.availableSpace(box, face, yaw);

                    if (space == null)
                        continue;

                    var columns = 2 * Mth.ceil((faceWidth * space.x) / (2F * this.animalWidth));
                    var rows = 2 * Mth.ceil((faceDepth * space.y) / (2F * this.animalWidth));

                    for (var x = 0; x <= columns; x++) {
                        for (var z = 0; z <= rows; z++) {
                            var rank = random.nextLong();

                            if (!preferNearest && rank <= bestRank)
                                continue;

                            var anchor = new Vector3f(face.center())
                                    .fma(columns == 0 ? 0F : ((float) x / columns - 0.5F) * space.x, face.edge())
                                    .fma(rows == 0 ? 0F : ((float) z / rows - 0.5F) * space.y, face.otherEdge());
                            var point = box.pose().transformPosition(anchor, new Vector3f());

                            if (!animal.isPerched() && animal.canClingToPerch() && new Vector3f(approach).sub(point).dot(up) < 0F)
                                continue;

                            var hostRelativePosition = new Vector3f(point).rotateY(rotation);
                            var distance = animal.isPerched() ? hostRelativePosition.distanceSquared(contact) : point.distanceSquared(approach);

                            if (preferNearest && (distance > bestDistance || distance == bestDistance && rank <= bestRank))
                                continue;

                            if (occupiedPerches.stream().anyMatch(other -> this.overlaps(other, hostRelativePosition)))
                                continue;

                            if (animal.canClingToPerch() && !animal.isPerched()) {
                                var entry = new Vector3f(point).fma(this.animalWidth * 0.5F, up);
                                var path = PerchVolume.segment(approach, entry);

                                if (model.boxes.stream().anyMatch(other -> other != box && other.visibleVolumes().stream().anyMatch(path::intersects)))
                                    continue;
                            }

                            if (!this.fits(box, face, anchor, yaw, model, animal, host))
                                continue;

                            var localNormal = new Vector3f(up).rotateY(rotation);

                            this.site = new Site(box.bone(), box.cube(), face, anchor, localNormal, yaw);
                            this.normal = localNormal;
                            this.position = hostRelativePosition;

                            bestRank = rank;
                            bestDistance = distance;
                        }
                    }
                }
            }
        }
    }

    private boolean isSiteAvailable(PerchModel model, PerchingAnimalEntity animal, LivingEntity host) {
        if (this.site == null)
            return false;

        var support = this.findSupport(model);

        if (support == null)
            return false;

        this.normal = support.up(this.site.face).rotateY(host.yBodyRot * Mth.DEG_TO_RAD);

        if ((animal.canClingToPerch() ? this.normal.dot(this.site.initialNormal) : this.normal.y) < MIN_PERCH_UPWARD
                || !this.fits(support, this.site.face, this.site.anchor, this.site.yaw, model, animal, host))
            return false;

        this.position = support.pose().transformPosition(this.site.anchor, new Vector3f()).rotateY(host.yBodyRot * Mth.DEG_TO_RAD);

        for (var other : PerchingAnimalEntity.getPerchedAnimals(host)) {
            if (other == animal || animal.isPerched() && other.getId() > animal.getId())
                continue;

            var otherPerch = getPlacement(other, host);

            if (otherPerch.site == null)
                otherPerch.selectSite(other, host, model);

            if (otherPerch.position != null && this.overlaps(otherPerch, this.position))
                return false;
        }

        return true;
    }

    private PerchModel.Box findSupport(PerchModel model) {
        for (var box : model.boxes) {
            if (box.cube() == this.site.cube && box.bone().equals(this.site.bone) && box.faces().contains(this.site.face)) {
                var space = this.footprint.availableSpace(box, this.site.face, this.site.yaw);

                return space != null && this.site.face.supports(this.site.anchor, space) ? box : null;
            }
        }

        for (var box : model.boxes) {
            if (!this.site.bone.equals(box.bone()) || !box.sharesCubeTransform(this.site.cube))
                continue;

            for (var face : box.faces()) {
                if (!face.normal().equals(this.site.face.normal()))
                    continue;

                var space = this.footprint.availableSpace(box, face, this.site.yaw);

                if (space == null || !face.supports(this.site.anchor, space))
                    continue;

                this.site = new Site(box.bone(), box.cube(), face, this.site.anchor, this.site.initialNormal, this.site.yaw);

                return box;
            }
        }

        return null;
    }

    private boolean overlaps(ObservedPerch other, Vector3f hostRelativePosition) {
        var spacing = (this.animalWidth + other.animalWidth) * 0.5F;

        return hostRelativePosition.distanceSquared(other.position) < spacing * spacing;
    }

    private Matrix4f bodyPose(PerchModel.Box support, PerchModel.Face face, Vector3f anchor, float yaw) {
        var center = this.footprint.center();

        return support.placement(face, anchor, yaw).translate(-center.x, -center.y, -center.z);
    }

    private boolean fits(PerchModel.Box support, PerchModel.Face face, Vector3f anchor, float yaw, PerchModel model, PerchingAnimalEntity animal, LivingEntity host) {
        var pose = this.bodyPose(support, face, anchor, yaw);

        var up = support.up(face);
        var plane = support.pose().transformPosition(anchor, new Vector3f()).dot(up);
        var obstacles = model.boxes.stream().filter(box -> box != support && box.volume().extendsAbove(up, plane))
                .flatMap(box -> box.visibleVolumes().stream()).toList();

        for (var bodyVolume : this.bodyVolumes) {
            var placedVolume = bodyVolume.transform(pose);

            if (!host.level().noBlockCollision(animal, placedVolume.bounds(host.position())))
                return false;

            for (var obstacle : obstacles)
                if (obstacle.intersects(placedVolume))
                    return false;
        }

        return true;
    }

    private record Site(String bone, Object cube, PerchModel.Face face, Vector3f anchor, Vector3f initialNormal, float yaw) {
    }
}
