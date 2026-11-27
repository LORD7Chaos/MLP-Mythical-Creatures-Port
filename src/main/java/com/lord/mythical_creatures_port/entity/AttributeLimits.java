package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import java.lang.reflect.Field;

public final class AttributeLimits {
    private AttributeLimits() {}

    public static void initialize() {
        RangedAttribute health = (RangedAttribute) SharedMonsterAttributes.MAX_HEALTH;
        double required = Integer.MAX_VALUE;
        if (health.clampValue(required) >= required) return;
        for (String name : new String[]{"maximumValue", "field_111118_b"}) {
            try {
                Field maximum = RangedAttribute.class.getDeclaredField(name);
                maximum.setAccessible(true);
                maximum.setDouble(health, Math.max(required, maximum.getDouble(health)));
                if (health.clampValue(required) >= required) {
                    MythicalCreaturesPort.LOGGER.info("Raised max-health attribute ceiling to {}", required);
                    return;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        MythicalCreaturesPort.LOGGER.error("Unable to raise the max-health attribute ceiling; large bosses may be capped at {}", health.clampValue(required));
    }
}
