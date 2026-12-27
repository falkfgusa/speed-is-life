package com.speedislife.time;

import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

/**
 * "Часы" замедленного мира. Сервер всегда работает на 20 TPS, а замедленные
 * объекты получают тик только на части серверных тиков (на "шагах").
 * При замедлении 75% скорость = 0.25, то есть один шаг на 4 тика.
 */
public final class TimeScale {
    private float speed = 1.0F;
    private float acc = 0.0F;
    private boolean step = true;
    private boolean projectilesFast = false;
    private Set<UUID> immune = Set.of();

    public void set(float speed, Set<UUID> immune, boolean projectilesFast) {
        this.speed = speed;
        this.immune = Set.copyOf(immune);
        this.projectilesFast = projectilesFast;
    }

    public void reset() {
        set(1.0F, Set.of(), false);
        acc = 0.0F;
        step = true;
    }

    /** Вызывается один раз в начале каждого тика. */
    public void advance() {
        if (speed >= 1.0F) {
            step = true;
            acc = 0.0F;
            return;
        }
        acc += speed;
        step = acc >= 0.9999F;
        if (step) acc = Math.max(0.0F, acc - 1.0F);
    }

    public boolean isSlowed() { return speed < 1.0F; }
    public float speed() { return speed; }

    /** true - на этом тике мир "стоит". */
    public boolean skipWorld() { return isSlowed() && !step; }

    /** Не замедляется: игрок с Сандевистаном или транспорт, в котором он сидит. */
    public boolean isImmune(Entity entity) {
        if (immune.contains(entity.getUUID())) return true;
        if (projectilesFast && entity instanceof Projectile p && p.getOwner() != null
                && immune.contains(p.getOwner().getUUID())) return true;
        for (Entity passenger : entity.getPassengers()) {
            if (isImmune(passenger)) return true;
        }
        return false;
    }

    public boolean shouldSkip(Entity entity) {
        return skipWorld() && !isImmune(entity);
    }

    /** Доля пути между прошлым и текущим состоянием: даёт плавную картинку. */
    public float smooth(float partialTick) {
        return isSlowed() ? Math.min(1.0F, acc + partialTick * speed) : partialTick;
    }
}
