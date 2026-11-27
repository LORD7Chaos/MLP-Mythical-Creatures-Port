package com.lord.mythical_creatures_port.entity;

final class ProjectileFlight {
    private ProjectileFlight() {}
    static double afterThrowableDrag(double current, double previousDrag, double acceleration, double drag) {
        return (current / previousDrag + acceleration) * drag;
    }
    static double[] muzzle(String kind, String species) {
        switch (species) {
            case "HYDRA": return new double[]{22,29};
            case "URSA_MAJOR": return new double[]{22,19};
            case "WINDIGO": return kind.equals("WINDIGO_MAGIC") ? new double[]{1.5,1.75} : new double[]{36,14};
            case "SKULL": case "SKULL_BOSS": return new double[]{3,-.5};
            case "KING_BOWSER": return new double[]{3,2.5};
            case "FLAME_DRAGON": return new double[]{3,1};
            case "APPLEJACK": case "RAINBOW_DASH": return new double[]{1.5,1.75};
            case "MAVIS": return new double[]{2.5,1.75};
            case "TWILIGHT_SPARKLE": return kind.equals("TWILIGHT_FIREBALL") ? new double[]{1,1} : new double[]{1.5,1.95};
            case "SPIKEZILLA":
                if(kind.equals("FIRE")) return new double[]{18,65};
                if(kind.equals("MAVIS")) return new double[]{20,52};
                if(kind.equals("PHOENIX")) return new double[]{20,58};
                if(kind.equals("WINDIGO_POWER")) return new double[]{22,58};
                return null;
            default: return null;
        }
    }
    static float spread(String kind,String species) {
        if (species.equals("SPIKEZILLA")) return kind.equals("MAVIS")?27.5F:25.5F;
        switch (kind) {
            case "APPLE_PROJECTILE": return 7.5F;
            case "RAINBOW": return 10F;
            case "MAVIS": case "BOSS_TWILIGHT": return 5F;
            default: return 0F;
        }
    }
}
