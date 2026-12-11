package it.hurts.shatterbyte.reanimal.client.renderer;

import it.hurts.shatterbyte.reanimal.common.entity.PerchReport;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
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
    private final float yaw;

    private final float animalWidth;

    private EntityRenderer<?, ?> bodyRenderer;
    private List<PerchVolume> bodyVolumes;
    private float bodyBottom;

    private Site site;
    private PerchReport.Result lastReport;
    private Vector3f position;

    private ObservedPerch(PerchingAnimalEntity animal, LivingEntity host) {
        this.hostId = host.getId();
        this.animalWidth = animal.getBbWidth();
        this.seed = animal.getPerchSeed();
        this.yaw = RandomSource.create(this.seed).nextFloat() * Mth.TWO_PI;
    }

    private void updateBody(PerchingAnimalEntity animal) {
        var seatedAnimal = (PerchingAnimalEntity) animal.getType().create(animal.level(), EntitySpawnReason.LOAD);

        seatedAnimal.setId(-1);
        seatedAnimal.snapTo(animal.position(), 0F, 0F);
        seatedAnimal.setOnGround(true);

        var model = PerchModel.capture(seatedAnimal, 1F, null, false, true);

        this.bodyVolumes = new ArrayList<>();

        if (model.boxes.isEmpty())
            return;

        var scale = new Matrix4f().scaling(animal.getScale() / seatedAnimal.getScale());

        this.bodyBottom = Float.POSITIVE_INFINITY;

        for (var box : model.boxes) {
            var volume = box.volume().transform(scale);

            this.bodyVolumes.add(volume);
            this.bodyBottom = Math.min(this.bodyBottom, volume.bottom());
        }

        var halfSpan = animal.getPerchFootSpan() * animal.getScale() * 0.5F;

        this.bodyVolumes.add(new PerchVolume(new Matrix4f(), new Vector3f(-halfSpan, this.bodyBottom, -halfSpan), new Vector3f(halfSpan, this.bodyBottom, halfSpan)));
    }

    private static ObservedPerch getPlacement(PerchingAnimalEntity animal, LivingEntity host) {
        var placement = PLACEMENTS.get(animal);

        if (placement == null || placement.hostId != host.getId() || placement.seed != animal.getPerchSeed()) {
            placement = new ObservedPerch(animal, host);

            PLACEMENTS.put(animal, placement);
        }

        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(animal);

        if (placement.bodyRenderer != renderer) {
            placement.updateBody(animal);
            placement.bodyRenderer = renderer;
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

        var model = PerchModel.capture(host, 1F, null, false, false);
        var result = PerchReport.Result.UNREADABLE;

        if (model.readable && !placement.bodyVolumes.isEmpty()) {
            if (placement.site == null)
                placement.selectSite(animal, host, model);

            result = placement.isSiteAvailable(model, animal, host) ? PerchReport.Result.AVAILABLE : PerchReport.Result.BLOCKED;
        }

        if (placement.lastReport != result)
            placement.report(animal, result);
    }

    private void report(PerchingAnimalEntity animal, PerchReport.Result result) {
        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(new PerchReport(animal.getId(), this.hostId, this.seed, result)));

        this.lastReport = result;
    }

    static Matrix4f render(PerchingAnimalEntity animal, LivingEntity host, float partialTick) {
        var placement = getPlacement(animal, host);
        var model = PerchModel.capture(host, partialTick, placement.site == null ? null : placement.site.cube, false, false);

        if (placement.site == null)
            placement.selectSite(animal, host, model);
        else if (model.boxes.isEmpty())
            model = PerchModel.capture(host, partialTick, null, false, false);

        if (placement.site != null) {
            var support = placement.findSupport(model, animal);

            if (support != null)
                return support.placement(placement.site.face, placement.site.anchor, placement.yaw).translate(0F, -placement.bodyBottom, 0F);

            if (placement.lastReport == null) {
                placement.site = null;
                placement.position = null;
            }
        }

        return null;
    }

    private void selectSite(PerchingAnimalEntity animal, LivingEntity host, PerchModel model) {
        var footSpan = animal.getPerchFootSpan() * animal.getScale();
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

        for (var box : model.boxes) {
            for (var face : box.faces()) {
                if (box.up(face).y < MIN_PERCH_UPWARD)
                    continue;

                var faceWidth = box.pose().transformDirection(face.edge(), new Vector3f()).length();
                var faceDepth = box.pose().transformDirection(face.otherEdge(), new Vector3f()).length();

                if (faceWidth < footSpan || faceDepth < footSpan)
                    continue;

                var columns = 2 * Mth.ceil((faceWidth - footSpan) / (2F * this.animalWidth));
                var rows = 2 * Mth.ceil((faceDepth - footSpan) / (2F * this.animalWidth));

                for (var x = 0; x <= columns; x++) {
                    for (var z = 0; z <= rows; z++) {
                        var rank = random.nextLong();

                        if (rank <= bestRank)
                            continue;

                        var anchor = new Vector3f(face.center())
                                .fma(columns == 0 ? 0F : ((float) x / columns - 0.5F) * (1F - footSpan / faceWidth), face.edge())
                                .fma(rows == 0 ? 0F : ((float) z / rows - 0.5F) * (1F - footSpan / faceDepth), face.otherEdge());
                        var hostRelativePosition = box.pose().transformPosition(anchor, new Vector3f()).rotateY(host.yBodyRot * Mth.DEG_TO_RAD);

                        if (occupiedPerches.stream().anyMatch(other -> this.overlaps(other, hostRelativePosition)))
                            continue;

                        if (!this.fits(box, face, anchor, model))
                            continue;

                        this.site = new Site(box.bone(), box.cube(), face, anchor);
                        this.position = hostRelativePosition;

                        bestRank = rank;
                    }
                }
            }
        }
    }

    private boolean isSiteAvailable(PerchModel model, PerchingAnimalEntity animal, LivingEntity host) {
        if (this.site == null)
            return false;

        var support = this.findSupport(model, animal);

        if (support == null || support.up(this.site.face).y < MIN_PERCH_UPWARD || !this.fits(support, this.site.face, this.site.anchor, model))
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

    private PerchModel.Box findSupport(PerchModel model, PerchingAnimalEntity animal) {
        for (var box : model.boxes) {
            if (this.site.cube == box.cube() && this.site.bone.equals(box.bone()))
                return box;
        }

        var candidates = model.boxes.stream().filter(box -> this.site.bone.equals(box.bone()) && box.sharesCubeTransform(this.site.cube)).toList();
        var footSpan = animal.getPerchFootSpan() * animal.getScale();

        for (var box : candidates) {
            if (this.site.face.equals(box.face(this.site.face.index())) && this.site.face.supports(this.site.anchor, box.pose(), footSpan)) {
                this.site = new Site(box.bone(), box.cube(), this.site.face, this.site.anchor);

                return box;
            }
        }

        for (var box : candidates) {
            for (var face : box.faces()) {
                if (!this.site.face.normal().equals(face.normal()) || !face.supports(this.site.anchor, box.pose(), footSpan))
                    continue;

                this.site = new Site(box.bone(), box.cube(), face, this.site.anchor);

                return box;
            }
        }

        return null;
    }

    private boolean overlaps(ObservedPerch other, Vector3f hostRelativePosition) {
        var spacing = (this.animalWidth + other.animalWidth) * 0.5F;

        return hostRelativePosition.distanceSquared(other.position) < spacing * spacing;
    }

    private boolean fits(PerchModel.Box support, PerchModel.Face face, Vector3f anchor, PerchModel model) {
        var pose = support.placement(face, anchor, this.yaw).translate(0F, -this.bodyBottom, 0F);

        var up = support.up(face);
        var plane = support.pose().transformPosition(anchor, new Vector3f()).dot(up);
        var obstacles = model.boxes.stream().filter(box -> box != support && box.volume().extendsAbove(up, plane)).toList();

        if (obstacles.isEmpty())
            return true;

        for (var bodyVolume : this.bodyVolumes) {
            var placedVolume = bodyVolume.transform(pose);

            for (var box : obstacles) {
                if (box.volume().intersects(placedVolume))
                    return false;
            }
        }

        return true;
    }

    private record Site(String bone, Object cube, PerchModel.Face face, Vector3f anchor) {
    }
}
