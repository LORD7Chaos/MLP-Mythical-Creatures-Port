package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public final class MagicShot extends EntityThrowable {
    public enum Kind {
        PHOENIX(450, 4.8F, 20, 0, 0, 0, 0, 1.5F, EnumParticleTypes.FLAME),
        TWILICORN(750, 6.3F, 0, 1.5F, 0, 0, 0, 1.1F, EnumParticleTypes.SPELL_WITCH),
        MAVIS(125, 2.7F, 0, 0, 0, 0, 0, 1.2F, EnumParticleTypes.CRIT_MAGIC),
        FIRE(350, 2.7F, 0, 4, 0, 0, 0, 2.5F, EnumParticleTypes.FLAME),
        RAINBOW(250, 7.2F, 0, 0, 0, 0, 0, 1, EnumParticleTypes.FIREWORKS_SPARK),
        TWILIGHT(5, 12.5F, 0, 0, 0, 0, 2, .8F, EnumParticleTypes.SPELL_WITCH),
        SLASH_BONE(600, 12, 60, 0, 95, 1.25, 0, .33F, EnumParticleTypes.CRIT),
        SLASH_TWILIGHT(700, 15, 0, 0, 250, 2.75, 0, .33F, EnumParticleTypes.CRIT),
        SLASH_DASH(175, 15, 0, 0, 250, 1, 8, .33F, EnumParticleTypes.CRIT),
        SLASH_APPLE(950, 9, 0, 0, 85, 1, 0, .33F, EnumParticleTypes.CRIT),
        SLASH_ALICORN(1750, 18, 0, 0, 750, 4.75, 0, .33F, EnumParticleTypes.CRIT),
        SLASH_URSA(2000, 18, 0, 0, 750, 0, 32, .33F, EnumParticleTypes.CRIT),
        BOSS_TWILIGHT(9750, 1.4F, 0, 2.5F, 0, 0, 0, 2F, EnumParticleTypes.SPELL_WITCH),
        WINDIGO_POWER(750, 1.4F, 0, 3F, 0, 0, 0, 2.2F, EnumParticleTypes.FIREWORKS_SPARK),
        BOWSER_FIREBALL(345, 1.4F, 10, 4, 0, 0, 0, .3125F, EnumParticleTypes.FLAME),
        HYDRA_FIREBALL(950, 1.4F, 60, 4, 0, 0, 0, 3F, EnumParticleTypes.FLAME),
        HYDRA_HEAVY(950, 1.4F, 60, 12, 0, 0, 0, 8F, EnumParticleTypes.FLAME),
        DRAGON_FIREBALL(950, 1.4F, 60, 6, 0, 0, 0, 1F, EnumParticleTypes.FLAME),
        WINDIGO_HEAVY(7500, 1.4F, 120, 16, 0, 0, 0, 4F, EnumParticleTypes.FLAME),
        WINDIGO_MAGIC(9750, 1.4F, 10, 7, 0, 0, 0, 18F, EnumParticleTypes.FLAME),
        TWILIGHT_FIREBALL(2750, 1.4F, 0, 4, 0, 0, 0, 1F, EnumParticleTypes.SPELL_WITCH),
        APPLE_PROJECTILE(450, 2.4F, 0, 0, 0, 0, 0, 2.5F, EnumParticleTypes.CRIT),
        SLASH_CRYSTAL(950, 9, 0, 0, 85, 1, 0, .33F, EnumParticleTypes.CRIT),
        SKULL_FIREBALL(250, 1.4F, 32, 1, 0, 0, 0, 2F, EnumParticleTypes.FLAME);

        final float damage, speed, explosion, size;
        final int fireSeconds;
        final double rangeSquared, knockback, splash;
        final EnumParticleTypes particle;
        Kind(float damage, float speed, int fireSeconds, float explosion, double rangeSquared, double knockback, double splash, float size, EnumParticleTypes particle) {
            this.damage = damage; this.speed = speed; this.fireSeconds = fireSeconds; this.explosion = explosion;
            this.rangeSquared = rangeSquared; this.knockback = knockback; this.splash = splash; this.size = size; this.particle = particle;
        }
    }

    private static final DataParameter<Integer> TYPE = EntityDataManager.createKey(MagicShot.class, DataSerializers.VARINT);
    private static final DataParameter<Float> ACCEL_X = EntityDataManager.createKey(MagicShot.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> ACCEL_Y = EntityDataManager.createKey(MagicShot.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> ACCEL_Z = EntityDataManager.createKey(MagicShot.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> ACCEL_READY = EntityDataManager.createKey(MagicShot.class, DataSerializers.BOOLEAN);
    private int flightAge;
    private void setAcceleration(double x, double y, double z) {
        dataManager.set(ACCEL_X, (float)x);
        dataManager.set(ACCEL_Y, (float)y);
        dataManager.set(ACCEL_Z, (float)z);
        dataManager.set(ACCEL_READY, true);
    }
    private void aimAcceleration(double x, double y, double z) {
        double length = Math.sqrt(x*x+y*y+z*z);
        if (length > 1.0E-8) setAcceleration(x/length*.1, y/length*.1, z/length*.1);
        else setAcceleration(0,0,0);
    }
    public MagicShot(World world) { super(world); setSize(.33F, .33F); }
    private MagicShot(World world, EntityLivingBase shooter, Kind type) {
        super(world, shooter);
        dataManager.set(TYPE, type.ordinal());
        setSize(type.size, type.size);
    }
    @Override protected void entityInit() { super.entityInit(); dataManager.register(TYPE, 0);
        dataManager.register(ACCEL_X, 0F); dataManager.register(ACCEL_Y, 0F); dataManager.register(ACCEL_Z, 0F);
        dataManager.register(ACCEL_READY, false); }
    public Kind kind() { int i = dataManager.get(TYPE); return Kind.values()[i >= 0 && i < Kind.values().length ? i : 0]; }
    @Override public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (TYPE.equals(key)) setSize(kind().size, kind().size);
    }
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(new ResourceLocation(MythicalCreaturesPort.MOD_ID, "magic_shot"), MagicShot.class, "magic_shot", 1, mod, 96, 1, true);
    }
    public static boolean fire(World world, EntityLivingBase shooter, Kind type) {
        if (world.isRemote) return false;
        MagicShot shot = new MagicShot(world, shooter, type);
        Vec3d look = shooter.getLookVec();
        double advance = type == Kind.SLASH_CRYSTAL ? 3.5 : type == Kind.TWILIGHT ? 2.5 : type.rangeSquared > 0 ? 2.0 : .4;
        double yaw = Math.toRadians(shooter.rotationYawHead + (type.rangeSquared > 0 ? 0 : type == Kind.TWILIGHT ? 15 : 45));
        double y = type == Kind.SLASH_CRYSTAL ? -.2 : type == Kind.TWILIGHT ? 1.65 : type.rangeSquared > 0 ? 1.55 : 1.25;
        shot.setLocationAndAngles(shooter.posX - Math.sin(yaw)*advance, shooter.posY+y, shooter.posZ + Math.cos(yaw)*advance, shooter.rotationYaw, shooter.rotationPitch);
        if(type.rangeSquared>0) shot.shoot(look.x,look.y,look.z,type.speed,.1F);
        else shot.shoot(look.x,look.y,look.z,type.speed,1F);
        shot.prevRotationYaw = shot.rotationYaw;
        shot.prevRotationPitch = shot.rotationPitch;
        return world.spawnEntity(shot);
    }
    public static boolean fireAt(World world, EntityLivingBase shooter, EntityLivingBase target, Kind type, float speed) {
        if (world.isRemote || !target.isEntityAlive()) return false;
        MagicShot shot = new MagicShot(world, shooter, type);
        LegacyCreature.Kind species = shooter instanceof LegacyCreature ? ((LegacyCreature)shooter).kind() : null;
        double[] muzzle = ProjectileFlight.muzzle(type.name(), species == null ? "" : species.name());
        double x, y, z;
        if (muzzle != null) {
            double yaw = Math.toRadians(shot.bossFireball() ? shooter.rotationYaw : shooter.rotationYawHead);
            x = shooter.posX - Math.sin(yaw)*muzzle[0];
            y = shooter.posY + muzzle[1];
            z = shooter.posZ + Math.cos(yaw)*muzzle[0];
        } else {
            y = shooter.posY + shooter.getEyeHeight();
            Vec3d aim = new Vec3d(target.posX-shooter.posX,target.posY+target.height*.5-y,target.posZ-shooter.posZ);
            if ((aim.x*aim.x+aim.y*aim.y+aim.z*aim.z) < .0001) return false;
            Vec3d direction = aim.normalize();
            double offset = shooter.width*.5 + type.size*.5 + .3;
            if ((aim.x*aim.x+aim.y*aim.y+aim.z*aim.z) <= offset*offset) return false;
            x = shooter.posX+direction.x*offset; y += direction.y*offset; z = shooter.posZ+direction.z*offset;
        }
        shot.setLocationAndAngles(x,y,z,shooter.rotationYaw,shot.bossFireball()?0F:shooter.rotationPitch);
        double dx = target.posX-x, dz = target.posZ-z;
        if (shot.bossFireball()) {
            double dy = target.posY + target.height*.5-y;
            if (species == LegacyCreature.Kind.KING_BOWSER || species == LegacyCreature.Kind.SKULL || species == LegacyCreature.Kind.SKULL_BOSS || species == LegacyCreature.Kind.FLAME_DRAGON) {
                dx += 5*(world.rand.nextFloat()-world.rand.nextFloat());
                dy += 3*(world.rand.nextFloat()-world.rand.nextFloat());
                dz += 5*(world.rand.nextFloat()-world.rand.nextFloat());
            }
            shot.aimAcceleration(dx,dy,dz);
            shot.motionX=shot.motionY=shot.motionZ=0;
        } else {
            double dy = target.posY + .25-y;
            double horizontal = Math.sqrt(dx*dx+dz*dz);
            float spread = ProjectileFlight.spread(type.name(),species==null?"":species.name());
            shot.shoot(dx, dy + horizontal*.2, dz, speed, spread);
        }
        if (world.spawnEntity(shot)) {
            shooter.playSound(type == Kind.APPLE_PROJECTILE || type == Kind.BOSS_TWILIGHT ? SoundEvents.ENTITY_ARROW_SHOOT : SoundEvents.ENTITY_BLAZE_SHOOT, .75F, 1F);
            return true;
        }
        return false;
    }
    private boolean bossFireball() { return kind() == Kind.SKULL_FIREBALL || kind().ordinal() >= Kind.BOWSER_FIREBALL.ordinal() && kind().ordinal() <= Kind.TWILIGHT_FIREBALL.ordinal(); }
    @Override protected float getGravityVelocity() { return bossFireball() ? 0F : .03F; }
    @Override public void onUpdate() {
        boolean accelerating = bossFireball();
        if (accelerating && !world.isRemote && !dataManager.get(ACCEL_READY)) aimAcceleration(motionX,motionY,motionZ);

        super.onUpdate();
        if (isDead) return;
        Kind k = kind();
        if (accelerating && dataManager.get(ACCEL_READY)) {
            double baseDrag = isInWater() ? (double).8F : (double).99F;
            double drag = isInWater() ? (double).8F : (double).95F;
            motionX = ProjectileFlight.afterThrowableDrag(motionX,baseDrag,dataManager.get(ACCEL_X),drag);
            motionY = ProjectileFlight.afterThrowableDrag(motionY,baseDrag,dataManager.get(ACCEL_Y),drag);
            motionZ = ProjectileFlight.afterThrowableDrag(motionZ,baseDrag,dataManager.get(ACCEL_Z),drag);
        }
        if (world.isRemote) {
            if (k.rangeSquared == 0) spawnTrail(k);
            return;
        }
        EntityLivingBase owner = getThrower();
        if (++flightAge >= (accelerating ? 600 : 200) || (accelerating && owner != null && !owner.isEntityAlive()) || (k.rangeSquared > 0 && (owner == null || getDistanceSq(owner) > k.rangeSquared * 2))) setDead();
    }
    private void spawnTrail(Kind k) {
        EnumParticleTypes first = k.particle, second = k.particle;
        switch (k) {
            case APPLE_PROJECTILE: first = EnumParticleTypes.HEART; second = EnumParticleTypes.VILLAGER_HAPPY; break;
            case MAVIS: first = EnumParticleTypes.PORTAL; second = EnumParticleTypes.CRIT_MAGIC; break;
            case TWILICORN: case BOSS_TWILIGHT: first = EnumParticleTypes.SPELL_WITCH; second = EnumParticleTypes.PORTAL; break;
            case RAINBOW: first = EnumParticleTypes.SPELL_INSTANT; second = EnumParticleTypes.SPELL; break;
            default: break;
        }
        for (int i=0; i<16; i++) {
            world.spawnParticle(i%2==0 ? first : second, posX, posY, posZ,
                rand.nextGaussian()*.1, rand.nextGaussian()*.1, rand.nextGaussian()*.1);
        }
    }
    private boolean protectedPetTarget(Entity target, EntityLivingBase owner) {
        if (owner instanceof LegacyCreature && ((LegacyCreature)owner).petAlly(target)) return true;
        if (!(target instanceof LegacyCreature)) return false;
        LegacyCreature.Kind species = ((LegacyCreature)target).kind();
        if (bossFireball() && (CreatureTargeting.pony(species) || species==LegacyCreature.Kind.HYDRA)) return true;
        switch (kind()) {
            case SKULL_FIREBALL: return species == LegacyCreature.Kind.SKULL || species == LegacyCreature.Kind.SKULL_BOSS;
            case FIRE: case BOWSER_FIREBALL: return species == LegacyCreature.Kind.KING_BOWSER;
            case MAVIS: return species == LegacyCreature.Kind.MAVIS;
            case WINDIGO_POWER: return species == LegacyCreature.Kind.WINDIGO || species == LegacyCreature.Kind.ARCTIC_SCORPION || species == LegacyCreature.Kind.DARKNESS || species == LegacyCreature.Kind.TWILICORN_MAGIC;
            case BOSS_TWILIGHT: return species == LegacyCreature.Kind.TWILIGHT_SPARKLE || species == LegacyCreature.Kind.TWILICORN_MAGIC;
            case APPLE_PROJECTILE: return species == LegacyCreature.Kind.APPLEJACK || species == LegacyCreature.Kind.RAINBOW_DASH || species == LegacyCreature.Kind.TWILIGHT_SPARKLE;
            case RAINBOW: return species == LegacyCreature.Kind.RAINBOW_DASH || species == LegacyCreature.Kind.TWILIGHT_SPARKLE
                || species == LegacyCreature.Kind.APPLEJACK || species == LegacyCreature.Kind.TWILICORN_MAGIC;
            case HYDRA_FIREBALL: case HYDRA_HEAVY: return species == LegacyCreature.Kind.HYDRA;
            case DRAGON_FIREBALL: return species == LegacyCreature.Kind.FLAME_DRAGON;
            default: return false;
        }
    }
    private static final class LegacyFireDamage extends net.minecraft.util.EntityDamageSourceIndirect {
        LegacyFireDamage(Entity projectile, EntityLivingBase owner) {
            super("fireball",projectile,owner);
            setFireDamage(); setProjectile();
        }
    }
    private void hurt(Entity target, Kind k, EntityLivingBase owner) {
        if (protectedPetTarget(target, owner)) return;
        if (target == owner || target == this || target instanceof MagicShot) return;
        if (k == Kind.TWILIGHT && target instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)target;
            if (living instanceof net.minecraft.entity.player.EntityPlayer) living.setHealth(Math.max(0F,living.getHealth()-40F));
            living.setHealth(living.getHealth()/1.35F);
            world.addWeatherEffect(new EntityLightningBolt(world,living.posX,living.posY-16,living.posZ,isPetShot(owner)));
            return;
        }
        DamageSource source = bossFireball() ? new LegacyFireDamage(this,owner) : DamageSource.causeThrownDamage(this, owner);
        if (k.rangeSquared > 0 && owner instanceof net.minecraft.entity.player.EntityPlayer)
            source = DamageSource.causePlayerDamage((net.minecraft.entity.player.EntityPlayer) owner);
        if (k == Kind.SLASH_DASH) source = DamageSource.OUT_OF_WORLD;
        if (k == Kind.SLASH_URSA) source = DamageSource.GENERIC;
        if (owner instanceof net.minecraft.entity.player.EntityPlayer && (k==Kind.PHOENIX || k==Kind.TWILICORN || k==Kind.MAVIS || k==Kind.RAINBOW || k==Kind.APPLE_PROJECTILE || k==Kind.BOSS_TWILIGHT)) source=DamageSource.causePlayerDamage((net.minecraft.entity.player.EntityPlayer)owner);
        if (bossFireball() && k!=Kind.TWILIGHT_FIREBALL) {

            target.attackEntityFrom(source,120F);
            target.setFire(32);
        }
        boolean literal = k==Kind.TWILIGHT_FIREBALL && com.lord.mythical_creatures_port.config.PortConfig.literalTwilightFireball;
        target.attackEntityFrom(source,literal?250F:k.damage);
        if (literal) target.setFire(10);
        else if (k.fireSeconds > 0) target.setFire(k.fireSeconds);
        if (bossFireball() && k!=Kind.TWILIGHT_FIREBALL && k!=Kind.HYDRA_FIREBALL && k!=Kind.SKULL_FIREBALL) {
            target.attackEntityFrom(source,250F);
            target.setFire(10);
        }
        if (k.rangeSquared > 0 && owner != null) {
            double upward = k == Kind.SLASH_BONE ? .25 : k == Kind.SLASH_TWILIGHT ? .35 : .45;
            Vec3d direction = new Vec3d(target.posX-owner.posX, 0, target.posZ-owner.posZ).normalize();
            target.addVelocity(direction.x*k.knockback, target.isDead ? upward*2 : upward, direction.z*k.knockback);
            target.velocityChanged = true;
        }
    }
    private boolean isPetShot(EntityLivingBase owner) {
        return owner instanceof LegacyCreature && (((LegacyCreature)owner).isPet() || ((LegacyCreature)owner).isReinforcement());
    }
    private void slashSplash(Kind k, EntityLivingBase owner, Entity direct, Vec3d center) {
        if (world.getDifficulty() == net.minecraft.world.EnumDifficulty.PEACEFUL) return;
        net.minecraft.util.math.AxisAlignedBB box = new net.minecraft.util.math.AxisAlignedBB(
            center.x-k.splash, center.y-10, center.z-k.splash, center.x+k.splash, center.y+10, center.z+k.splash);
        for (EntityLivingBase target : world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            if (target == direct || target == owner || !target.isEntityAlive() || target instanceof net.minecraft.entity.player.EntityPlayer
                || protectedPetTarget(target, owner)) continue;
            if (target instanceof LegacyCreature && ((LegacyCreature)target).kind() == LegacyCreature.Kind.RAINBOW_DASH) continue;
            target.attackEntityFrom(DamageSource.OUT_OF_WORLD, k.damage);
            Vec3d away = new Vec3d(target.posX-center.x, 0, target.posZ-center.z).normalize();
            target.addVelocity(away.x*1.2, .15, away.z*1.2);
            target.velocityChanged = true;
        }
    }
    @Override protected void onImpact(RayTraceResult hit) {
        if (world.isRemote) return;
        Kind k = kind(); EntityLivingBase owner = getThrower();
        if (hit.entityHit instanceof MagicShot || (owner != null && hit.entityHit == owner) || protectedPetTarget(hit.entityHit, owner)) return;
        Vec3d impact = hit.hitVec != null ? hit.hitVec : new Vec3d(posX,posY,posZ);
        if (k.rangeSquared > 0 && (owner == null || owner.getDistanceSq(impact.x,impact.y,impact.z) >= k.rangeSquared)) { setDead(); return; }
        setPosition(impact.x,impact.y,impact.z);
        if (hit.entityHit != null) hurt(hit.entityHit, k, owner);
        if ((k == Kind.SLASH_DASH || k == Kind.SLASH_URSA) && hit.entityHit != null) {
            slashSplash(k, owner, hit.entityHit, new Vec3d(hit.entityHit.posX,hit.entityHit.posY,hit.entityHit.posZ));
        } else if (k.splash > 0 && k == Kind.TWILIGHT) {
            for (EntityLivingBase target : world.getEntitiesWithinAABB(EntityLivingBase.class, getEntityBoundingBox().grow(k.splash))) {
                if (target != hit.entityHit && target != owner && getDistanceSq(target) <= k.splash*k.splash) hurt(target, k, owner);
            }
        }
        if (hit.entityHit instanceof LegacyCreature && CreatureTargeting.pony(((LegacyCreature)hit.entityHit).kind())) {
            if (k==Kind.MAVIS || k==Kind.BOSS_TWILIGHT || k==Kind.WINDIGO_POWER) { setDead(); return; }
            if (k==Kind.APPLE_PROJECTILE) return;
        }
        boolean petShot = isPetShot(owner);
        if (k.explosion > 0 && !petShot) {
            boolean grief=world.getGameRules().getBoolean("mobGriefing");
            if (bossFireball()) world.newExplosion(null,posX,posY,posZ,k.explosion,grief,grief);
            else world.createExplosion(this,posX,posY,posZ,k.explosion,grief);
        }
        if (k == Kind.TWILICORN || k == Kind.BOSS_TWILIGHT) world.addWeatherEffect(new EntityLightningBolt(world, posX, posY+1, posZ, petShot));
        if (k.rangeSquared == 0) {
            world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.5F, 1F);
            if (world instanceof net.minecraft.world.WorldServer) ((net.minecraft.world.WorldServer)world).spawnParticle(k.particle, posX, posY, posZ, 40, .6, .6, .6, .1);
        }
        setDead();
    }
    @Override public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt); nbt.setInteger("MagicType", kind().ordinal()); nbt.setInteger("FlightAge",flightAge);
        if (dataManager.get(ACCEL_READY)) {
            nbt.setFloat("LegacyAccelX",dataManager.get(ACCEL_X)); nbt.setFloat("LegacyAccelY",dataManager.get(ACCEL_Y)); nbt.setFloat("LegacyAccelZ",dataManager.get(ACCEL_Z));
        }
    }
    @Override public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt); int i = nbt.getInteger("MagicType"); dataManager.set(TYPE, i >= 0 && i < Kind.values().length ? i : 0); setSize(kind().size, kind().size);
        flightAge=Math.max(0,nbt.getInteger("FlightAge"));
        if(nbt.hasKey("LegacyAccelX",99)) setAcceleration(nbt.getFloat("LegacyAccelX"),nbt.getFloat("LegacyAccelY"),nbt.getFloat("LegacyAccelZ"));
    }
}
