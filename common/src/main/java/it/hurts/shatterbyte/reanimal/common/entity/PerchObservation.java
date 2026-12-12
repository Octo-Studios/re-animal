package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

public final class PerchObservation {
    private static Function<Entity, Collection<ServerPlayer>> trackingPlayers;

    final LivingEntity host;
    private final Set<ServerPlayer> unavailable = new HashSet<>();

    private ServerPlayer observer;
    private long nextCheck;
    private long replyDeadline;

    private boolean approved;
    private boolean rejected;

    PerchObservation(LivingEntity host) {
        this.host = host;
    }

    public static void setTrackingPlayers(Function<Entity, Collection<ServerPlayer>> trackingPlayerProvider) {
        trackingPlayers = trackingPlayerProvider;
    }

    boolean approved() {
        return this.approved && !this.rejected;
    }

    boolean tick(PerchingAnimalEntity animal, long gameTime) {
        if (this.rejected)
            return false;

        if (this.observer != null && !this.approved && gameTime >= this.replyDeadline)
            this.unavailable.add(this.observer);
        else if (gameTime < this.nextCheck)
            return true;

        this.nextCheck = gameTime + 20;

        var eligibleObservers = new ArrayList<>(trackingPlayers.apply(animal));
        var hostTrackingPlayers = trackingPlayers.apply(this.host);

        eligibleObservers.removeIf(player -> player != this.host && !hostTrackingPlayers.contains(player));

        this.unavailable.retainAll(eligibleObservers);

        eligibleObservers.removeAll(this.unavailable);

        if (eligibleObservers.contains(this.observer))
            return true;

        this.observer = eligibleObservers.stream().min(Comparator.comparingDouble(player -> player.distanceToSqr(this.host))).orElse(null);
        this.approved = false;
        this.replyDeadline = gameTime + 100;

        animal.setPerchObserver(this.observer);

        return this.observer != null || animal.isPerched();
    }

    void report(PerchingAnimalEntity animal, ServerPlayer player, PerchReport report) {
        if (this.observer != player || this.rejected)
            return;

        switch (report.result()) {
            case AVAILABLE -> {
                this.approved = animal.acceptPerchSurface(this.host, report.offset(), report.normal());
                this.rejected = !this.approved;
            }
            case BLOCKED -> this.rejected = true;
            case UNREADABLE -> {
                this.unavailable.add(player);

                this.approved = false;
                this.nextCheck = 0;
            }
        }
    }
}
