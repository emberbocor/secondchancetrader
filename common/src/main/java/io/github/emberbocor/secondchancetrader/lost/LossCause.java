package io.github.emberbocor.secondchancetrader.lost;

import org.jetbrains.annotations.Nullable;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

/**
 * The ways a death drop can be lost. The id is the name used in the config.
 */
public enum LossCause {
    DESPAWN("despawn"),
    LAVA("lava"),
    FIRE("fire"),
    CACTUS("cactus"),
    EXPLOSION("explosion"),
    VOID("void");

    private final String id;

    LossCause(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    @Nullable
    public static LossCause byId(String id) {
        for (LossCause cause : values()) {
            if (cause.id.equals(id)) {
                return cause;
            }
        }
        return null;
    }

    /**
     * @return the cause for damage that destroyed an item entity, or null when that damage does not count
     */
    @Nullable
    static LossCause of(DamageSource source) {
        if (source.is(DamageTypes.LAVA)) {
            return LAVA;
        }
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)) {
            return FIRE;
        }
        if (source.is(DamageTypes.CACTUS)) {
            return CACTUS;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            return EXPLOSION;
        }
        return null;
    }
}
