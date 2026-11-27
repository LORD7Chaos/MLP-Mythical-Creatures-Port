package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.init.Content;
import com.lord.mythical_creatures_port.config.PortConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemFood;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public abstract class LegacyCreature extends EntityMob {
    public enum Kind {
        BEAR("bear", "Bear", "bear", 3F, 4F, 100, 0.34D, 12, 350, 1024, 1F, 25),
        MOOSE("moose", "Moose", "moose", 2.9F, 2.9F, 30, 0.35D, 5, 40, 512, 1F, 26),
        BUFFALO("buffalo", "MLPBuffalo", "mlpbuffalo", 3.2F, 3.2F, 120, 0.3D, 8, 100, 1024, 1F, 9),
        RHINOCEROS("rhinoceros", "Rhinoceros", "rhinoceros", 4.8F, 4F, 200, 0.4D, 26, 300, 512, 1F, 43),
        TIMBER_WOLF("timber_wolf", "TimberWolf", "timberwolf", 1.5F, 1F, 45, 0.5D, 16, 200, 1024, 0.85F, 116),
        CENTIPEDE("centipede", "Centipede", "centipede", 2F, 1F, 120, 0.45D, 18, 150, 1028, 1F, 84),
        DEMON_SPIDER("demon_spider", "BlackWidow", "blackwidow", 2F, 2.2F, 250, 0.38D, 480, 150, 1024, 1F, 44),
        ARCTIC_SCORPION("arctic_scorpion", "ArcticScorpion", "arcticscorpion", 4F, 2.5F, 650, 0.48D, 125, 3750, 1024, 1F, 114),
        COCKATRICE("cockatrice", "Cockatrice", "cockatrice", 1.5F, 1.25F, 60, 0.25D, 24, 300, 512, 1.1F, 48),
        MANTICORE("manticore", "Manticore", "manticore", 5.5F, 4F, 550, 0.35D, 42, 200, 2048, 1F, 96),
        CRAGADILE("cragadile", "Cragadile", "cragadile", 6F, 2.5F, 750, 0.25D, 175, 2750, 2048, 1F, 31),
        RAINBOW_CENTIPEDE("rainbow_centipede", "GiantCentipede", "giantcentipede", 8.5F, 4F, 950, 0.35D, 65, 2500, 1024, 1F, 98),
        HYDRA("hydra", "MLPHydra", "mlphydra", 9F, 22F, 4250, 0.75D, 250, 10000, 2048, 1F, 42),
        FLAME_DRAGON("flame_dragon", "Garble", "flamedragon", 6.5F, 3.75F, 675, 0.25D, 155, 3750, 1024, 2.2F, 60),
        PHOENIX("phoenix", "Phoenix", "phoenix", 3.5F, 3.25F, 375, 0.95D, 195, 2000, 1024, 1F, 39),
        CRABZILLA("crabzilla", "Crabzilla", "crabzilla", 3.74F, 10F, 2250, 0.25D, 175, 100, 4096, 1F, 64),
        LEVIATHAN("leviathan", "Leviathan", "leviathan", 8F, 4F, 990, 0.35D, 5, 600, 1024, 1F, 39),
        WINDIGO("windigo", "Windigo", "windigo", 25F, 30F, 9750, 1.62D, 1750, 175000, 4096, 1F, 84),
        PARASPRITE("parasprite", "Parasprite", "parasprite", .45F, .45F, 6, 0.32D, 1, 100, 128, .25F, 12),
        SPIKEZILLA("spikezilla", "Spikezilla", "spikezilla", 8F, 35F, 7250, 0.75D, 350, 25000, 4096, .9F, 126),
        URSA_MAJOR("ursa_major", "UrsaMAJOR", "ursamajor", 16F, 35F, 12750, 0.75D, 1650, 10000, 4096, 1F, 52),
        KING_BOWSER("king_bowser", "Kingbowser", "kingbowser", 2.5F, 4.5F, 1500, 0.34D, 275, 120, 512, 1F, 23),
        TWILIGHT_SPARKLE("twilight_sparkle", "Twilicorn", "twilicorn", .75F, 1.25F, 1250, 1.5D, 1, 7555, 256, .75F, 38),
        RAINBOW_DASH("rainbow_dash", "RainbowDash", "dash", .75F, 1F, 1200, 4.95D, 275, 2000, 128, .75F, 39),
        APPLEJACK("applejack", "AppleJack", "applejack", 1F, 1.25F, 1850, 0.35D, 225, 100, 256, .85F, 25),
        THUNDER_HOOVES("thunder_hooves", "ChiefThunderHooves", "cthunderhooves", 5.5F, 5F, 450, 0.35D, 35, 200, 1024, 1.8F, 40),
        YAK_PRINCE("yak_prince", "PrinceYakFur", "princeyakfur", 5F, 5F, 620, 0.4D, 105, 200, 1024, 1.2F, 64),
        MAVIS("mavis", "Mavis", "mavis", .4F, 2.8F, 25, 0.42D, 1, 100, 1024, 1F, 23),
        MOOSE_BIG("moose_big", "MooseBig", "moosebig", 2.2F, 2.6F, 60, 0.4D, 14, 40, 512, 1F, 26),
        SKULL_BOSS("skull_boss", "SkullofDoom", "skullofdoom", 3F, 4F, 550, 0.35D, 1, 1000, 256, 1F, 48),
        IRON_WILL("iron_will", "IronWill", "ironwill", 5F, 6F, 650, 0.4D, 75, 150, 512, 1.6F, 65),
        TOUGH_GUY("tough_guy", "ToughGuy", "toughguy", 1.9F, 3.6F, 60, 0.25D, 19, 40, 1024, 1F, 22),
        DARKNESS("darkness", "Leech", "leech", 1.5F, 1.5F, 45, 0.22D, 0, 100, 256, 1.2F, 23),
        SKULL("skull", "SkullofDoom", "skullofdoom", 1.5F, 2F, 250, 0.35D, 1, 1000, 256, 0.5F, 48),
        DASH_CLOUD("dash_cloud", "DashCloud", "dashcloud", 5F, 5.2F, 120, 0.35D, 1, 100, 128, 2F, 9),
        ROBOT_SOMBRA("robot_sombra", "PonyRobot", "ponyrobot", 2F, 2F, 50, 0.45D, 88, 350, 1024, 1F, 28),
        TWILICORN_MAGIC("twilicorn_magic", "TwilicornOrbs", "twilicornorbs", 0.8F, 0.8F, 2147483647, 0.32D, 750, 100, 128, 0.8F, 27);
        public final String id, modelClass, texture;
        public final float width, height, renderScale;
        public final int health, damage, xp, textureSize, partCount;
        public final double speed;
        Kind(String id,String modelClass,String texture,float width,float height,int health,double speed,int damage,int xp,int textureSize,float renderScale,int partCount) {
            this.id=id; this.modelClass=modelClass; this.texture=texture; this.width=width; this.height=height; this.health=health; this.speed=speed; this.damage=damage; this.xp=xp; this.textureSize=textureSize; this.renderScale=renderScale; this.partCount=partCount;
        }
    }
    private static final DataParameter<Boolean> POSE_ATTACKING = EntityDataManager.createKey(LegacyCreature.class, DataSerializers.BOOLEAN);
    private static final DataParameter<String> PET_OWNER = EntityDataManager.createKey(LegacyCreature.class, DataSerializers.STRING);
    private static final DataParameter<Boolean> PET_STAY = EntityDataManager.createKey(LegacyCreature.class, DataSerializers.BOOLEAN);
    private int ownerHurtTime, ownerAttackTime;
    private boolean provoked;
    private final CreatureAbilities abilities = new CreatureAbilities();
    boolean isProvoked() { return provoked; }
    private CreatureBossBar bossBar;
    private UUID summonerId;
    private UUID summonerPlayerId;
    private int summonLife;
    private boolean playerMagic;
    boolean isPlayerMagic() { return playerMagic && kind()==Kind.TWILICORN_MAGIC; }
    public static boolean launchPlayerMagic(World world, EntityPlayer player) {
        if (world.isRemote) return false;
        LegacyCreature orb = new TwilicornMagic(world);
        double yaw = Math.toRadians(player.rotationYawHead + 15F);
        orb.setLocationAndAngles(player.posX-2.5*Math.sin(yaw),player.posY+1.65,player.posZ+2.5*Math.cos(yaw),player.rotationYaw,player.rotationPitch);
        Vec3d look=player.getLookVec().scale(12.5);
        orb.motionX=look.x+(world.rand.nextFloat()-world.rand.nextFloat())*.05;
        orb.motionY=look.y+(world.rand.nextFloat()-world.rand.nextFloat())*.05;
        orb.motionZ=look.z+(world.rand.nextFloat()-world.rand.nextFloat())*.05;
        orb.playerMagic=true;
        orb.summonerId=player.getUniqueID(); orb.summonerPlayerId=player.getUniqueID(); orb.summonLife=1200; orb.experienceValue=0;
        return world.spawnEntity(orb);
    }
    boolean isReinforcement() { return summonerId != null; }
    boolean hasSummoner(UUID id) { return id != null && id.equals(summonerId); }
    boolean hasSummonedPlayer() { return summonerPlayerId != null; }
    void markReinforcement(LegacyCreature parent, int life) {
        summonerId = parent.getUniqueID();
        summonLife = life;
        experienceValue = 0;
        EntityPlayer owner = parent.petOwner();
        summonerPlayerId = owner == null ? null : owner.getUniqueID();
    }
    private boolean summonAlly(Entity target) {
        if (target == null) return false;
        if (target == this || hasSummoner(target.getUniqueID()) || (summonerPlayerId != null && summonerPlayerId.equals(target.getUniqueID()))) return true;
        if (target instanceof LegacyCreature) {
            LegacyCreature other = (LegacyCreature) target;
            if (other.hasSummoner(getUniqueID()) || (summonerId != null && other.hasSummoner(summonerId))) return true;
            if (summonerPlayerId != null && other.isPet() && summonerPlayerId.toString().equals(other.dataManager.get(PET_OWNER))) return true;
            if (isPet() && other.summonerPlayerId != null && other.summonerPlayerId.toString().equals(dataManager.get(PET_OWNER))) return true;
        }
        if (summonerPlayerId != null && target instanceof net.minecraft.entity.passive.EntityTameable) {
            return summonerPlayerId.equals(((net.minecraft.entity.passive.EntityTameable)target).getOwnerId());
        }
        return false;
    }
    @Override protected void entityInit() {
        super.entityInit();
        dataManager.register(POSE_ATTACKING, false);
        dataManager.register(PET_OWNER, "");
        dataManager.register(PET_STAY, false);
    }
    public boolean isPoseAttacking() { return dataManager.get(POSE_ATTACKING); }
    public boolean isPet() { return !dataManager.get(PET_OWNER).isEmpty(); }
    public boolean isStaying() { return isPet() && dataManager.get(PET_STAY); }
    public boolean isPetOwner(Entity entity) {
        return entity != null && isPet() && dataManager.get(PET_OWNER).equals(entity.getUniqueID().toString());
    }
    public EntityPlayer petOwner() {
        if (!isPet()) return null;
        try { return world.getPlayerEntityByUUID(UUID.fromString(dataManager.get(PET_OWNER))); }
        catch (IllegalArgumentException ex) { return null; }
    }
    public boolean petAlly(Entity entity) {
        if (summonAlly(entity)) return true;
        if (!isPet() || entity == null) return false;
        if (entity == this || isPetOwner(entity)) return true;
        if (entity instanceof LegacyCreature && dataManager.get(PET_OWNER).equals(((LegacyCreature)entity).dataManager.get(PET_OWNER))) return true;
        if (entity instanceof net.minecraft.entity.passive.EntityTameable) {
            UUID owner = ((net.minecraft.entity.passive.EntityTameable)entity).getOwnerId();
            if (owner != null && dataManager.get(PET_OWNER).equals(owner.toString())) return true;
        }
        EntityPlayer owner = petOwner();
        return owner != null && owner.isOnSameTeam(entity);
    }
    @Override public boolean isOnSameTeam(Entity entity) { return petAlly(entity) || super.isOnSameTeam(entity); }
    private boolean acceptsPetOwner() {
        switch(kind()) {
            case APPLEJACK: case TWILIGHT_SPARKLE: case RAINBOW_DASH: case MAVIS: case PHOENIX: return true;
            default: return false;
        }
    }
    private boolean rideablePet() { return kind() == Kind.PHOENIX || kind() == Kind.RAINBOW_DASH; }
    private boolean isModItem(ItemStack stack, String id) { return !stack.isEmpty() && stack.getItem() == Content.ITEMS.get(id); }
    private int tameChance(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        switch(kind()) {
            case APPLEJACK: return isModItem(stack, "apples") ? 1 : 0;
            case TWILIGHT_SPARKLE: return isModItem(stack, "twilight_star") || isModItem(stack, "aurora_gem") ? 1 : 0;
            case RAINBOW_DASH: return isModItem(stack, "lightning_cloud") ? 1 : 0;
            case MAVIS: return isModItem(stack, "diamond_gems") ? 3 : 0;
            case PHOENIX: return stack.getItem() == Items.DIAMOND ? 1 : stack.getItem() == Items.BEEF ? 3 : 0;
            default: return 0;
        }
    }
    private void consumePetItem(EntityPlayer player, ItemStack stack) { if (!player.capabilities.isCreativeMode) stack.shrink(1); }
    private void clearPetCombat() {
        setAttackTarget(null);
        setRevengeTarget(null);
        getNavigator().clearPath();
        shotsRemaining = 0;
        dataManager.set(POSE_ATTACKING, false);
    }
    private void setPetStay(boolean stay) {
        dataManager.set(PET_STAY, stay);
        clearPetCombat();
        if (stay) { motionX = motionY = motionZ = 0; }
    }
    @Override public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (!acceptsPetOwner()) return super.processInteract(player, hand);
        ItemStack stack = player.getHeldItem(hand);
        if (PortConfig.originalAbilities && kind() == Kind.APPLEJACK && !stack.isEmpty() && stack.getItem() == Item.getItemFromBlock(Blocks.HAY_BLOCK)
                && (!isPet() || isPetOwner(player))) {
            if (!world.isRemote) { provoked = true; consumePetItem(player, stack); }
            return true;
        }
        int chance = tameChance(stack);
        if (!isPet()) {
            if (chance == 0) return super.processInteract(player, hand);
            if (!world.isRemote) {
                consumePetItem(player, stack);
                boolean success = rand.nextInt(chance) == 0;
                if (success) {
                    dataManager.set(PET_OWNER, player.getUniqueID().toString());
                    enablePersistence();
                    setHealth(getMaxHealth());
                    ownerHurtTime = player.getRevengeTimer();
                    ownerAttackTime = player.getLastAttackedEntityTime();
                    setPetStay(false);
                }
                world.setEntityState(this, (byte)(success ? 7 : 6));
            }
            return true;
        }
        if (!isPetOwner(player)) return true;
        if (!stack.isEmpty() && stack.getItem() == Items.NAME_TAG) return false;
        boolean release = (kind() == Kind.MAVIS || kind() == Kind.RAINBOW_DASH) && isModItem(stack, "bowser_bone")
            || kind() == Kind.PHOENIX && !stack.isEmpty() && stack.getItem() == Items.BONE;
        boolean food = kind() == Kind.TWILIGHT_SPARKLE && !stack.isEmpty() && stack.getItem() instanceof ItemFood;
        if (release || chance > 0 || food) {
            if (!world.isRemote) {
                if (release) {
                    removePassengers();
                    setPetStay(false);
                    dataManager.set(PET_OWNER, "");
                    world.setEntityState(this, (byte)6);
                } else if (getHealth() < getMaxHealth()) {
                    if (food && chance == 0) heal(((ItemFood)stack.getItem()).getHealAmount(stack) * 1250F);
                    else setHealth(getMaxHealth());
                    world.setEntityState(this, (byte)7);
                } else return true;
                consumePetItem(player, stack);
            }
            return true;
        }
        if (stack.isEmpty() && hand == EnumHand.MAIN_HAND) {
            if (!world.isRemote) {
                if (rideablePet() && !player.isSneaking() && !isBeingRidden()) {
                    setPetStay(false);
                    player.startRiding(this);
                } else if (!isBeingRidden()) setPetStay(!isStaying());
            }
            return true;
        }
        return super.processInteract(player, hand);
    }
    @Override public void handleStatusUpdate(byte id) {
        if (acceptsPetOwner() && (id == 6 || id == 7)) {
            EnumParticleTypes type = id == 7 ? EnumParticleTypes.HEART : EnumParticleTypes.SMOKE_NORMAL;
            for (int i = 0; i < 7; i++) world.spawnParticle(type, posX + (rand.nextDouble()-.5)*width, posY + rand.nextDouble()*height, posZ + (rand.nextDouble()-.5)*width, 0, .05, 0);
        } else {
            super.handleStatusUpdate(id);
            if (world.isRemote && PortConfig.creatureParticles) CreatureParticles.status(this, id, rand);
        }
    }
    @Override public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("OriginalProvoked", provoked);
        tag.setBoolean("PlayerMagic",playerMagic);
        tag.setString("PetOwner", dataManager.get(PET_OWNER));
        tag.setBoolean("PetStay", isStaying());
        if (summonerId != null) {
            tag.setString("SummonerId", summonerId.toString());
            tag.setInteger("SummonLife", summonLife);
            if (summonerPlayerId != null) tag.setString("SummonerPlayerId", summonerPlayerId.toString());
        }
    }
    @Override public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        provoked = tag.getBoolean("OriginalProvoked");
        playerMagic = tag.getBoolean("PlayerMagic");
        try { summonerId = UUID.fromString(tag.getString("SummonerId")); } catch (IllegalArgumentException ex) { summonerId = null; }
        try { summonerPlayerId = UUID.fromString(tag.getString("SummonerPlayerId")); } catch (IllegalArgumentException ex) { summonerPlayerId = null; }
        summonLife = tag.getInteger("SummonLife");
        if (isReinforcement()) experienceValue = 0;
        if (acceptsPetOwner() && tag.hasKey("PetOwner", 8)) {
            String owner = tag.getString("PetOwner");
            try { dataManager.set(PET_OWNER, UUID.fromString(owner).toString()); enablePersistence(); }
            catch (IllegalArgumentException ex) { dataManager.set(PET_OWNER, ""); }
            dataManager.set(PET_STAY, isPet() && tag.getBoolean("PetStay"));
        }
    }
    @Override public boolean getCanSpawnHere() {
        return com.lord.mythical_creatures_port.world.CreatureSpawns.canSpawn(this);
    }
    @Override public boolean isNotColliding() {
        if (!com.lord.mythical_creatures_port.world.CreatureSpawns.aquatic(kind())) return super.isNotColliding();
        return world.checkNoEntityCollision(getEntityBoundingBox(), this)
            && world.getCollisionBoxes(this, getEntityBoundingBox()).isEmpty()
            && !world.isMaterialInBB(getEntityBoundingBox(), net.minecraft.block.material.Material.LAVA);
    }
    @Override public boolean canBreatheUnderwater() {
        return com.lord.mythical_creatures_port.world.CreatureSpawns.aquatic(kind()) || super.canBreatheUnderwater();
    }
    @Override public boolean isCreatureType(net.minecraft.entity.EnumCreatureType type, boolean forSpawnCount) {
        if (forSpawnCount && (isPet() || isReinforcement())) return false;
        return com.lord.mythical_creatures_port.world.CreatureSpawns.countsAs(kind(), type) || (!forSpawnCount && super.isCreatureType(type, false));
    }
    @Override protected boolean canDespawn() { return !isPet() && super.canDespawn(); }
    @Override public void setAttackTarget(EntityLivingBase target) {
        if (target != null && (!CreatureTargeting.validPlayer(target) || petAlly(target) || isStaying() || isPet() && isBeingRidden())) target = null;
        if (target instanceof EntityPlayer && summonerPlayerId != null) {
            EntityPlayer owner = world.getPlayerEntityByUUID(summonerPlayerId);
            if (owner == null || !owner.canAttackPlayer((EntityPlayer)target)) target = null;
        }
        super.setAttackTarget(target);
    }
    private void updatePetDefense() {
        if (!isPet()) return;
        if (isStaying() || isBeingRidden()) { clearPetCombat(); return; }
        EntityPlayer owner = petOwner();
        if (owner == null || !owner.isEntityAlive()) { if (getAttackTarget() != null) setAttackTarget(null); return; }
        if (getDistanceSq(owner) > 64*64) { setAttackTarget(null); return; }
        if (owner.getRevengeTimer() != ownerHurtTime) {
            ownerHurtTime = owner.getRevengeTimer();
            defendAgainst(owner.getRevengeTarget());
        }
        if (owner.getLastAttackedEntityTime() != ownerAttackTime) {
            ownerAttackTime = owner.getLastAttackedEntityTime();
            defendAgainst(owner.getLastAttackedEntity());
        }
        if (petAlly(getAttackTarget())) setAttackTarget(null);
    }
    private void defendAgainst(EntityLivingBase target) {
        if (target == null || !target.isEntityAlive() || petAlly(target) || getDistanceSq(target) > 64*64) return;
        if (target instanceof EntityPlayer && ( ((EntityPlayer)target).capabilities.disableDamage || ((EntityPlayer)target).isSpectator())) return;
        EntityPlayer owner = petOwner();
        if (owner != null && target instanceof EntityPlayer && !owner.canAttackPlayer((EntityPlayer)target)) return;
        setAttackTarget(target);
    }
    @Override public Entity getControllingPassenger() { return rideablePet() && !getPassengers().isEmpty() ? getPassengers().get(0) : null; }
    @Override protected boolean canFitPassenger(Entity passenger) { return rideablePet() && isPetOwner(passenger) && super.canFitPassenger(passenger); }
    @Override public double getMountedYOffset() { return kind() == Kind.PHOENIX ? 3.75D : kind() == Kind.RAINBOW_DASH ? .75D : super.getMountedYOffset(); }
    @Override public void travel(float strafe, float vertical, float forward) {
        Entity passenger = getControllingPassenger();
        if (passenger instanceof EntityLivingBase && isPetOwner(passenger)) {
            EntityLivingBase rider = (EntityLivingBase)passenger;
            rotationYaw = rider.rotationYaw;
            prevRotationYaw = rotationYaw;
            rotationPitch = rider.rotationPitch * .35F;
            renderYawOffset = rotationYaw;
            rotationYawHead = rotationYaw;
            fallDistance = 0;
            if (canPassengerSteer()) {
                float input = rider.moveForward;
                float side = rider.moveStrafing;
                double speed = kind() == Kind.RAINBOW_DASH ? 1.5D : .85D;
                double yaw = Math.toRadians(rider.rotationYaw), pitch = Math.toRadians(rider.rotationPitch);
                double horizontal = Math.cos(pitch)*input;
                motionX = (-Math.sin(yaw)*horizontal + Math.cos(yaw)*side*.6)*speed;
                motionZ = (Math.cos(yaw)*horizontal + Math.sin(yaw)*side*.6)*speed;
                motionY = -Math.sin(pitch)*input*speed;
                if (posY >= world.getHeight()-height-2 && motionY > 0) motionY = 0;
                move(MoverType.SELF, motionX, motionY, motionZ);
            } else { motionX = motionY = motionZ = 0; }
            prevLimbSwingAmount = limbSwingAmount;
            float movement = (float)Math.sqrt((posX-prevPosX)*(posX-prevPosX)+(posZ-prevPosZ)*(posZ-prevPosZ))*4F;
            limbSwingAmount += (Math.min(1F, movement)-limbSwingAmount)*.4F;
            limbSwing += limbSwingAmount;
            return;
        }
        if (kind() == Kind.LEVIATHAN && PortConfig.aquaticMovement && isInWater()) {
            if (!world.isRemote) {
                move(MoverType.SELF, motionX, motionY, motionZ);
                motionX *= .8; motionY *= .8; motionZ *= .8;
                fallDistance = 0;
            }
            prevLimbSwingAmount = limbSwingAmount;
            double dx=posX-prevPosX, dz=posZ-prevPosZ;
            limbSwingAmount += (Math.min(1F,(float)Math.sqrt(dx*dx+dz*dz)*4F)-limbSwingAmount)*.4F;
            limbSwing += limbSwingAmount;
            return;
        }
        if (isStaying()) { super.travel(0, 0, 0); return; }
        super.travel(strafe, vertical, forward);
    }
    private boolean usesFlight() {
        switch(kind()) {
            case DARKNESS: case DASH_CLOUD: case SKULL: case SKULL_BOSS: case TWILICORN_MAGIC:
            case PHOENIX: case FLAME_DRAGON: case PARASPRITE: case WINDIGO:
            case RAINBOW_DASH: case TWILIGHT_SPARKLE: return true;
            default: return false;
        }
    }
    private final CreatureWaterMovement waterMovement = new CreatureWaterMovement();
    private double peakDescentSpeed;
    private int flightAttackCooldown, rangedCooldown, shotsRemaining, originalDamageDelay;
    private net.minecraft.util.math.Vec3d idleFlightTarget;
    private void updateRangedCombat() {
        if (!CreatureCombat.ranged(kind())) return;
        if (rangedCooldown > 0) { rangedCooldown--; return; }
        EntityLivingBase target = getAttackTarget();
        double range = CreatureCombat.range(kind());
        if (target == null || !target.isEntityAlive() || getDistanceSq(target) > range*range || !getEntitySenses().canSee(target)) {
            shotsRemaining = 0;
            return;
        }
        if (shotsRemaining == 0) {
            if (PortConfig.originalAbilities && CreatureCombat.usesRandomStream(kind()) && rand.nextInt(4) != 1) return;
            shotsRemaining = CreatureCombat.burstSize(kind());
        }
        if (CreatureCombat.fire(this, target, shotsRemaining)) {
            shotsRemaining--;
            rangedCooldown = PortConfig.originalAbilities && CreatureCombat.usesRandomStream(kind()) ? 0 : shotsRemaining == 0 ? CreatureCombat.recovery(kind()) : 4;
        } else rangedCooldown = 10;
    }
    private void updateRegeneration() {
        if (getHealth() >= getMaxHealth()) return;
        switch (kind()) {
            case PHOENIX: if(rand.nextInt(12)==1) heal(5F); break;
            case IRON_WILL: if(rand.nextInt(60)==1) heal(1F); break;
            case APPLEJACK: if(rand.nextInt(90)==1) heal(12F); break;
            case MANTICORE: if(rand.nextInt(40)==1) heal(2F); break;
            case ARCTIC_SCORPION: if(rand.nextInt(70)==1) heal(2F); break;
            case COCKATRICE: if(rand.nextInt(250)==1) heal(2F); break;
            case CENTIPEDE: if(rand.nextInt(150)==1) heal(1F); break;
            case CRAGADILE: if(rand.nextInt(150)==1) heal(6F); break;
            case FLAME_DRAGON: if(rand.nextInt(75)==1) heal(4F); break;
            case BUFFALO: if(rand.nextInt(100)==1) heal(2F); break;
            case RHINOCEROS: if(rand.nextInt(60)==1) heal(1F); break;
            case SKULL: if(rand.nextInt(40)==1) heal(1F); break;
            case SPIKEZILLA: if(rand.nextInt(10)==1) heal(2F); break;
            case YAK_PRINCE: if(rand.nextInt(40)==1) heal(4F); break;
            case RAINBOW_DASH:
                if(rand.nextInt(360)==1) heal(50F);
                if(rand.nextInt(180)==1 && getHealth()<300F) heal(75F);
                if(rand.nextInt(90)==1 && getHealth()<300F) heal(75F);
                if(rand.nextInt(45)==1 && getHealth()<150F) heal(75F);
                break;
            case LEVIATHAN: if(rand.nextInt(100)==1) heal(10F); break;
            case CRABZILLA: if(isInWater() && rand.nextInt(100)==1) heal(7F); break;
            case HYDRA: if(rand.nextInt(35)==1) heal(10F); break;
            case URSA_MAJOR: if(rand.nextInt(15)==1) heal(6F); break;
            case MAVIS: if(rand.nextInt(4)==1) heal(1F); break;
            case SKULL_BOSS: if(rand.nextInt(5)==1) heal(1F); break;
            case RAINBOW_CENTIPEDE: if(rand.nextInt(20)==1) heal(1F); break;
            case THUNDER_HOOVES: if(rand.nextInt(100)==1) heal(8F); break;
            case TWILIGHT_SPARKLE: if(rand.nextInt(8)==1) heal(5F); break;
            case WINDIGO:
                if(getHealth()>2500F) { if(rand.nextInt(30)==1) heal(8F); }
                else if(getHealth()>750F) { if(rand.nextInt(20)==1) heal(20F); }
                else if(rand.nextInt(60)==1) heal(30F);
                break;
            default: break;
        }
    }
    private void updateFlight() {
        if (isBeingRidden()) return;
        if (isStaying()) { motionX *= .2; motionY *= .2; motionZ *= .2; return; }
        if(flightAttackCooldown>0) flightAttackCooldown--;
        EntityLivingBase target=getAttackTarget();
        if(target==null || !target.isEntityAlive()) {
            if (isPet()) {
                EntityPlayer owner = petOwner();
                if (owner == null || getDistanceSq(owner) < 16) { motionX*=.6; motionY*=.6; motionZ*=.6; return; }
                Vec3d delta = new Vec3d(owner.posX-posX, owner.posY+1-posY, owner.posZ-posZ);
                Vec3d velocity = delta.normalize().scale(Math.min(1.2, delta.length()*.15));
                motionX += (velocity.x-motionX)*.25; motionY += (velocity.y-motionY)*.25; motionZ += (velocity.z-motionZ)*.25;
                if (collidedHorizontally) motionY = Math.max(motionY,.35);
                rotationYaw = (float)(Math.atan2(delta.z,delta.x)*180/Math.PI)-90F;
                return;
            }
            if (kind()==Kind.TWILICORN_MAGIC && PortConfig.originalAbilities) {
                if (idleFlightTarget==null || collidedHorizontally || rand.nextInt(300)==0 || getDistanceSq(idleFlightTarget.x,idleFlightTarget.y,idleFlightTarget.z)<7.5) {
                    for(int attempt=0;attempt<50;attempt++) {
                        int x=(int)posX+(rand.nextBoolean()?1:-1)*(8+rand.nextInt(10));
                        int z=(int)posZ+(rand.nextBoolean()?1:-1)*(8+rand.nextInt(10));
                        int y=(int)posY+rand.nextInt(20)-10;
                        BlockPos point=new BlockPos(x,y,z);
                        if(y<1 || y>=world.getHeight() || !world.isBlockLoaded(point) || !world.isAirBlock(point)) continue;
                        if(world.rayTraceBlocks(new Vec3d(posX,posY+.75,posZ),new Vec3d(x+.5,y+.5,z+.5),false)!=null) continue;
                        idleFlightTarget=new Vec3d(x,y,z); break;
                    }
                }
                if(idleFlightTarget!=null) {
                    motionX+=(Math.signum(idleFlightTarget.x+.8-posX)*1.8-motionX)*.6;
                    motionY+=(Math.signum(idleFlightTarget.y+.8-posY)*1.8-motionY)*.4;
                    motionZ+=(Math.signum(idleFlightTarget.z+.8-posZ)*1.8-motionZ)*.6;
                    float yaw=(float)(Math.atan2(motionZ,motionX)*90/Math.PI)-30F;
                    rotationYaw+=net.minecraft.util.math.MathHelper.wrapDegrees(yaw-rotationYaw)/8F;
                }
                return;
            }
            if (kind()==Kind.TWILICORN_MAGIC) { motionX*=.8; motionY*=.8; motionZ*=.8; return; }
            if (idleFlightTarget==null || ticksExisted%80==0 || collidedHorizontally || getDistanceSq(idleFlightTarget.x,idleFlightTarget.y,idleFlightTarget.z)<2) {
                double y=Math.max(2,Math.min(world.getHeight()-height-2,posY+rand.nextInt(7)-3));
                idleFlightTarget=new net.minecraft.util.math.Vec3d(posX+rand.nextInt(17)-8,y,posZ+rand.nextInt(17)-8);
            }
            net.minecraft.util.math.Vec3d delta=new net.minecraft.util.math.Vec3d(idleFlightTarget.x-posX,idleFlightTarget.y-posY,idleFlightTarget.z-posZ).normalize().scale(.3);
            motionX+=(delta.x-motionX)*.12; motionY+=(delta.y-motionY)*.12; motionZ+=(delta.z-motionZ)*.12;
            if(collidedHorizontally) motionY=Math.max(motionY,.25);
            return;
        }
        double dx=target.posX-posX, dz=target.posZ-posZ;
        double dy=target.posY+target.height*.5-posY;
        Kind k=kind();
        double speed=k==Kind.DASH_CLOUD?.5:k==Kind.TWILICORN_MAGIC?1.8:k==Kind.DARKNESS?1.2:
            k==Kind.RAINBOW_DASH?2.5:k==Kind.PHOENIX||k==Kind.FLAME_DRAGON?1.75:k==Kind.WINDIGO||k==Kind.TWILIGHT_SPARKLE?1.3:.6;
        double ySpeed=k==Kind.DASH_CLOUD?.7:k==Kind.DARKNESS?1.1:speed;
        if(k==Kind.DASH_CLOUD) dy+=12;
        if(k==Kind.WINDIGO) dy+=8;
        double distance=getDistanceSq(target);
        double range=k==Kind.DASH_CLOUD?25:k==Kind.TWILICORN_MAGIC?12+target.width*.5:k==Kind.DARKNESS?8:Math.max(3,width*.6+target.width*.5);
        if (PortConfig.originalAbilities && k == Kind.PHOENIX) range = 16 + target.width * .5;
        if (PortConfig.originalAbilities && k == Kind.FLAME_DRAGON) range = 19 + target.width * .5;
        if(flightAttackCooldown==0 && distance<range*range && getEntitySenses().canSee(target)) {
            attackEntityAsMob(target); flightAttackCooldown=20;
            if(isDead) return;
        }
        if (k == Kind.TWILICORN_MAGIC && PortConfig.originalAbilities) {
            motionX += (Math.signum((int)target.posX+.8-posX)*1.8-motionX)*.6;
            motionY += (Math.signum((int)(target.posY+target.height*.5)+.8-posY)*1.8-motionY)*.4;
            motionZ += (Math.signum((int)target.posZ+.8-posZ)*1.8-motionZ)*.6;
            float yaw=(float)(Math.atan2(motionZ,motionX)*90/Math.PI)-30F;
            rotationYaw += net.minecraft.util.math.MathHelper.wrapDegrees(yaw-rotationYaw)/8F;
            return;
        }
        double horizontal=Math.sqrt(dx*dx+dz*dz);
        double desiredSpeed=Math.min(speed,horizontal*.2);
        if (CreatureCombat.ranged(k) && horizontal>range && horizontal<12) desiredSpeed=0;
        motionX+=((horizontal>.001?dx/horizontal*desiredSpeed:0)-motionX)*.3;
        motionY+=(Math.max(-ySpeed,Math.min(ySpeed,dy*.2))-motionY)*.2;
        motionZ+=((horizontal>.001?dz/horizontal*desiredSpeed:0)-motionZ)*.3;
        if(collidedHorizontally) motionY=Math.max(motionY,.4);
        rotationYaw+=(net.minecraft.util.math.MathHelper.wrapDegrees((float)(Math.atan2(dz,dx)*180/Math.PI)-90F-rotationYaw))*.2F;
    }
    @Override public void onLivingUpdate() {
        if (!world.isRemote) {
            if (originalDamageDelay > 0) originalDamageDelay--;
            updatePetDefense();
            if (kind()==Kind.URSA_MAJOR || kind()==Kind.SPIKEZILLA) {
                if (!onGround && motionY < 0) peakDescentSpeed = Math.max(peakDescentSpeed,-motionY);
            }
        }
        super.onLivingUpdate();
        if (world.isRemote && PortConfig.creatureParticles) CreatureParticles.tick(this, rand);
        if (!world.isRemote) {
            if (isReinforcement() && --summonLife <= 0) { setDead(); return; }
            if (kind()==Kind.TWILICORN_MAGIC && ticksExisted>1200) { setDead(); return; }
            if (PortConfig.originalTargeting) CreatureTargeting.tick(this);
            if (PortConfig.originalAbilities) abilities.tick(this, rand);
            boolean attacking = getAttackTarget() != null && getAttackTarget().isEntityAlive();
            if (isPoseAttacking() != attacking) dataManager.set(POSE_ATTACKING, attacking);
            if (!isEntityAlive()) { if (bossBar != null) bossBar.clear(); return; }
            if ((kind()==Kind.URSA_MAJOR || kind()==Kind.SPIKEZILLA) && onGround) {
                if (peakDescentSpeed > .95) CreatureSpecialActions.landing(this,peakDescentSpeed);
                peakDescentSpeed=0;
            }
            if (PortConfig.aquaticMovement) {
                if (kind()==Kind.LEVIATHAN && isInWater()) waterMovement.tickLeviathan(this,rand);
                if (kind()==Kind.CRABZILLA) CreatureWaterMovement.seekWater(this,rand);
            }
            CreatureSpecialActions.tick(this,rand);
            if(usesFlight()) updateFlight();
            if (!isStaying() && !isBeingRidden()) updateRangedCombat();
            updateRegeneration();
            if (kind()==Kind.COCKATRICE && !isStaying() && !isBeingRidden()) CreatureSpecialActions.cockatriceGaze(this);
            if (bossBar != null) bossBar.tick(this);
            if (com.lord.mythical_creatures_port.config.PortConfig.reinforcements && !isReinforcement() && !isStaying() && !isBeingRidden()) CreatureReinforcements.tick(this, rand);
        }
    }
    @Override public boolean attackEntityFrom(DamageSource source,float amount) {
        if (petAlly(source.getTrueSource())) return false;
        if (kind()==Kind.TWILICORN_MAGIC && source!=DamageSource.OUT_OF_WORLD) return false;
        if (source == DamageSource.OUT_OF_WORLD) return super.attackEntityFrom(source, amount);
        if (!com.lord.mythical_creatures_port.config.PortConfig.originalDefenses) return super.attackEntityFrom(source, amount);
        Kind k = kind();
        if (CreatureDefense.immune(k, source.getDamageType()) || originalDamageDelay > 0) return false;
        Entity attacker = source.getTrueSource();
        if (attacker instanceof LegacyCreature && ((LegacyCreature) attacker).kind() == k && CreatureDefense.sameSpeciesImmune(k)) return false;
        if (k == Kind.WINDIGO && attacker instanceof EntityLivingBase && attacker.width * attacker.height > 30F
                && !(attacker instanceof Hydra) && !(attacker instanceof UrsaMajor)
                && !(attacker instanceof TwilightSparkle) && !(attacker instanceof RainbowDash) && !(attacker instanceof AppleJack)) amount /= 10F;
        boolean damaged = super.attackEntityFrom(source, CreatureDefense.cap(k, amount));
        if (damaged && !world.isRemote) {
            originalDamageDelay = CreatureDefense.delay(k);
            if (k == Kind.WINDIGO && attacker instanceof EntityPlayer && getHealth() < getMaxHealth() * .9F) provoked = true;
        }
        return damaged;
    }
    @Override public void fall(float distance, float damageMultiplier) {
        if (!com.lord.mythical_creatures_port.config.PortConfig.originalDefenses || !CreatureDefense.fallImmune(kind())) super.fall(distance, damageMultiplier);
    }
    protected LegacyCreature(World world) {
        super(world);
        Kind k=kind(); setSize(k.width,k.height); if(usesFlight()) setNoGravity(true);
        isImmuneToFire = com.lord.mythical_creatures_port.config.PortConfig.originalDefenses && CreatureDefense.fireImmune(k);
        experienceValue=k.xp; setHealth(getMaxHealth());
        if (!world.isRemote && PortConfig.bossBars && CreatureBossBar.supports(k)) bossBar = new CreatureBossBar(this);
    }
    @Override public void addTrackingPlayer(EntityPlayerMP player) {
        super.addTrackingPlayer(player);
        if (bossBar != null) bossBar.track(this, player);
    }
    @Override public void removeTrackingPlayer(EntityPlayerMP player) {
        super.removeTrackingPlayer(player);
        if (bossBar != null) bossBar.untrack(player);
    }
    @Override public void setDead() {
        if (bossBar != null) bossBar.clear();
        super.setDead();
    }
    public abstract Kind kind();
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes(); Kind k=kind();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(k.health);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(k.speed);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(k.damage);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(PortConfig.originalTargeting ? Math.max(CreatureTargeting.range(k), CreatureCombat.ranged(k) ? CreatureCombat.range(k) : 24D) : (CreatureCombat.ranged(k) ? CreatureCombat.range(k) : 24D));
        int armor=0;
        switch(k) {
            case DEMON_SPIDER: armor=20; break;
            case ARCTIC_SCORPION: case CRAGADILE: armor=23; break;
            case COCKATRICE: armor=18; break;
            case MANTICORE: case RAINBOW_CENTIPEDE: armor=22; break;
            case HYDRA: armor=22; break;
            case FLAME_DRAGON: armor=22; break;
            case PHOENIX: armor=20; break;
            case CRABZILLA: armor=23; break;
            case LEVIATHAN: armor=20; break;
            case WINDIGO: armor=25; break;
            case PARASPRITE: armor=12; break;
            case SPIKEZILLA: armor=22; break;
            case URSA_MAJOR: armor=23; break;
            case KING_BOWSER: armor=22; break;
            case TWILIGHT_SPARKLE: armor=22; break;
            case RAINBOW_DASH: armor=21; break;
            case APPLEJACK: armor=23; break;
            case THUNDER_HOOVES: armor=20; break;
            case YAK_PRINCE: armor=21; break;
            case MAVIS: armor=10; break;
            case MOOSE_BIG: armor=16; break;
            case SKULL_BOSS: armor=18; break;
            case IRON_WILL: armor=21; break;
            case TOUGH_GUY: armor=20; break;
            case DARKNESS: armor=24; break;
            case SKULL: armor=16; break;
            case DASH_CLOUD: armor=10; break;
            case ROBOT_SOMBRA: armor=24; break;
            case TWILICORN_MAGIC: armor=25; break;
            default: break;
        }
        if(armor>0) getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(armor);
    }
    @Override protected void initEntityAI() {
        if (acceptsPetOwner()) {
            tasks.addTask(0, new EntityAIBase() {
                { setMutexBits(7); }
                @Override public boolean shouldExecute() { return isStaying() || isBeingRidden(); }
                @Override public void startExecuting() { getNavigator().clearPath(); }
                @Override public void updateTask() { getNavigator().clearPath(); }
            });
            if (!usesFlight()) tasks.addTask(1, new EntityAIBase() {
                { setMutexBits(3); }
                @Override public boolean shouldExecute() {
                    EntityPlayer owner = petOwner();
                    return owner != null && owner.isEntityAlive() && !isStaying() && !isBeingRidden() && getAttackTarget() == null && getDistanceSq(owner) > 16;
                }
                @Override public void updateTask() { EntityPlayer owner = petOwner(); if (owner != null && ticksExisted % 10 == 0) getNavigator().tryMoveToEntityLiving(owner, 1.25D); }
                @Override public void resetTask() { getNavigator().clearPath(); }
            });
        }
        if(!usesFlight() && !(kind()==Kind.LEVIATHAN && PortConfig.aquaticMovement)) {
            tasks.addTask(0,new EntityAISwimming(this));
            tasks.addTask(2,new EntityAIAttackMelee(this,1D,true));
            tasks.addTask(5,new EntityAIWanderAvoidWater(this,1D));
        }
        tasks.addTask(6,new EntityAIWatchClosest(this,EntityPlayer.class,8F));
        tasks.addTask(7,new EntityAILookIdle(this));
        targetTasks.addTask(1,new EntityAIHurtByTarget(this,false));
        if(kind()==Kind.TWILICORN_MAGIC && !PortConfig.originalTargeting) {
            targetTasks.addTask(1,new EntityAINearestAttackableTarget<>(this,Darkness.class,true));
            targetTasks.addTask(2,new EntityAINearestAttackableTarget<>(this,Hydra.class,true));
            targetTasks.addTask(2,new EntityAINearestAttackableTarget<>(this,UrsaMajor.class,true));
        }
        if (kind()!=Kind.MOOSE && kind()!=Kind.PHOENIX && kind()!=Kind.FLAME_DRAGON && kind()!=Kind.CRABZILLA && kind()!=Kind.TWILIGHT_SPARKLE && kind()!=Kind.RAINBOW_DASH && kind()!=Kind.APPLEJACK && kind()!=Kind.MAVIS && kind()!=Kind.MOOSE_BIG) targetTasks.addTask(2,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true) {
            @Override public boolean shouldExecute() { return !hasSummonedPlayer() && !(PortConfig.originalTargeting && CreatureTargeting.supports(kind())) && super.shouldExecute(); }
        });
    }
    @Override protected SoundEvent getAmbientSound() { return CreatureSounds.ambient(this, rand); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return CreatureSounds.hurt(kind()); }
    @Override protected SoundEvent getDeathSound() { return CreatureSounds.death(kind()); }
    @Override public boolean attackEntityAsMob(Entity target) {
        if (petAlly(target) || isStaying() || isPet() && isBeingRidden()) return false;
        if (!world.isRemote && target instanceof EntityLivingBase) {
            EntityLivingBase living=(EntityLivingBase)target;
            if (kind()==Kind.DARKNESS) {
                living.setHealth(living.getHealth()-living.getMaxHealth()/99F);
                return true;
            }
            if (kind()==Kind.TWILICORN_MAGIC) {
                float amount=living instanceof Darkness ? living.getHealth() : living instanceof EntityPlayer ? 40F : living instanceof Hydra || living instanceof UrsaMajor ? 50F : 0F;
                float remaining = Math.max(0F,living.getHealth()-amount);
                if (isPlayerMagic()) {

                    float base = living instanceof EntityPlayer ? Math.max(0F,living.getHealth()-40F) : living instanceof Darkness ? 0F : living.getHealth();
                    remaining = Math.max(0F,base/1.35F-(living instanceof Hydra || living instanceof UrsaMajor ? 50F : 0F));
                }
                boolean weak = remaining < 5F;
                living.setHealth(remaining/1.35F);
                if (weak && PortConfig.originalAbilities && PortConfig.bossAreaAttacks) {
                    net.minecraft.util.math.AxisAlignedBB pulse = new net.minecraft.util.math.AxisAlignedBB(target.posX-2,target.posY-10,target.posZ-2,target.posX+2,target.posY+10,target.posZ+2);
                    for (EntityLivingBase nearby : world.getEntitiesWithinAABB(EntityLivingBase.class,pulse)) {
                        if (nearby==this || !nearby.isEntityAlive() || nearby instanceof TwilicornMagic || petAlly(nearby) || !CreatureTargeting.validPlayer(nearby)) continue;
                        nearby.attackEntityFrom(DamageSource.causeMobDamage(this),5F);
                    }
                }
                world.addWeatherEffect(new net.minecraft.entity.effect.EntityLightningBolt(world,target.posX,target.posY-16,target.posZ,hasSummonedPlayer()));
                setDead();
                return true;
            }
            if (kind()==Kind.DASH_CLOUD) {
                boolean hit=target.attackEntityFrom(DamageSource.causeMobDamage(this),250F);
                world.addWeatherEffect(new net.minecraft.entity.effect.EntityLightningBolt(world,target.posX,target.posY,target.posZ,false));
                return hit;
            }
        }
        boolean hit;
        switch(kind()) {
            case APPLEJACK: hit=target.attackEntityFrom(DamageSource.causeMobDamage(this),275F); break;
            case FLAME_DRAGON: hit=target.attackEntityFrom(DamageSource.causeMobDamage(this),685F); break;
            case PHOENIX: hit=target.attackEntityFrom(DamageSource.IN_FIRE,225F); break;
            case CRABZILLA: hit=target.attackEntityFrom(DamageSource.causeMobDamage(this),475F); break;
            default: hit=super.attackEntityAsMob(target); break;
        }
        if(!hit || world.isRemote || !(target instanceof EntityLivingBase)) return hit;
        EntityLivingBase victim=(EntityLivingBase)target;
        double push=0, lift=0;
        boolean playerOrDead=target.isDead || target instanceof EntityPlayer;
        switch(kind()) {
            case IRON_WILL: push=5; lift=.25; break;
            case TOUGH_GUY: push=1.6; lift=.65; break;
            case SKULL: push=2; lift=-.25; break;
            case ROBOT_SOMBRA: push=5.15; lift=1.15; break;
            case DEMON_SPIDER:
                push=1.2; lift=0.1;
                if(playerOrDead) {
                    victim.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE,1080,9));
                    victim.addPotionEffect(new PotionEffect(MobEffects.NAUSEA,1080,9));
                    victim.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS,1080,9));
                    victim.addPotionEffect(new PotionEffect(MobEffects.WITHER,1080,9));
                    victim.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,1080,9));
                }
                break;
            case ARCTIC_SCORPION:
                push=4.25; lift=.45;
                if(rand.nextInt(3)==1) victim.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,(world.getDifficulty()==EnumDifficulty.EASY?12:6)*80,127));
                break;
            case COCKATRICE:
                push=.25; lift=.05;
                victim.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,200,127));
                break;
            case MANTICORE:
                push=2; lift=1.25;
                if(rand.nextInt(3)==1) victim.addPotionEffect(new PotionEffect(MobEffects.POISON,(world.getDifficulty()==EnumDifficulty.EASY?12:6)*50,4));
                break;
            case CRAGADILE: push=2; lift=2; break;
            case FLAME_DRAGON: push=1.25; lift=.15; break;
            case PHOENIX: push=playerOrDead?-.03:-.15; lift=playerOrDead?.0625:.25; break;
            case CRABZILLA: push=2.6; lift=.75; break;
            case LEVIATHAN: push=.2; lift=-.2; break;
            case WINDIGO: push=4.75; lift=.45+rand.nextFloat()*.25; break;
            case RAINBOW_CENTIPEDE:
                push=3.75; lift=.2;
                if(rand.nextInt(3)==1) victim.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE,(world.getDifficulty()==EnumDifficulty.EASY?12:6)*80,3));
                break;
            default: break;
        }
        if(push!=0 || lift!=0) {
            double angle=Math.atan2(target.posZ-posZ,target.posX-posX);
            if(playerOrDead) lift*=kind()==Kind.CRAGADILE?4:2;
            target.addVelocity(Math.cos(angle)*push,lift,Math.sin(angle)*push);
        }
        return true;
    }
    private void freeWindigoPonies() {
        if (world.isRemote) return;
        EntityPlayer owner = world.getClosestPlayerToEntity(this, 128D);
        LegacyCreature[] ponies = {new TwilightSparkle(world), new RainbowDash(world), new AppleJack(world)};
        for (int index = 0; index < ponies.length; index++) {
            LegacyCreature pony = ponies[index];
            boolean placed = false;
            for (int attempt = 0; attempt < 16; attempt++) {
                double angle = index * Math.PI * 2D / 3D + attempt * Math.PI / 4D;
                double radius = 3D + attempt / 4;
                double x = posX + Math.cos(angle) * radius;
                double z = posZ + Math.sin(angle) * radius;
                double y = Math.max(1D, Math.min(world.getHeight() - pony.height - 1D, posY + (index == 2 ? 5D : 10D)));
                net.minecraft.util.math.BlockPos position = new net.minecraft.util.math.BlockPos(x, y, z);
                if (!world.isBlockLoaded(position)) continue;
                if (index == 2) {
                    net.minecraft.util.math.BlockPos ground = position;
                    while (ground.getY() > 1 && !world.getBlockState(ground.down()).getMaterial().isSolid()) ground = ground.down();
                    if (!world.getBlockState(ground.down()).getMaterial().isSolid()) continue;
                    y = ground.getY();
                }
                pony.setLocationAndAngles(x, y, z, rand.nextFloat() * 360F, 0F);
                if (pony.isNotColliding()) { placed = true; break; }
            }
            if (!placed) continue;
            if (owner != null) {
                pony.dataManager.set(PET_OWNER, owner.getUniqueID().toString());
                pony.enablePersistence();
                pony.setHealth(pony.getMaxHealth());
                pony.ownerHurtTime = owner.getRevengeTimer();
                pony.ownerAttackTime = owner.getLastAttackedEntityTime();
            }
            if (world.spawnEntity(pony) && owner != null) world.setEntityState(pony, (byte)7);
        }
    }
    private void drop(String id,int count) { Item item=Content.ITEMS.get(id); if (item!=null) { while(count>0) { int amount=Math.min(count,item.getItemStackLimit()); dropItem(item,amount); count-=amount; } } }
    @Override protected void dropFewItems(boolean recentlyHit,int looting) {
        if (isReinforcement()) return;
        switch(kind()) {
            case BEAR: drop("bear_fur",23); drop("diamond_gems",16); drop("bear_tooth",6); drop("apples",2); break;
            case MOOSE: drop("balloons",6); drop("apples",6); dropItem(Items.BEEF,6); break;
            case BUFFALO: drop("balloons",1); dropItem(Item.getItemFromBlock(Blocks.LOG),4+rand.nextInt(5)); dropItem(Items.BEEF,4+rand.nextInt(8)); break;
            case RHINOCEROS: drop("rhino_horn",4+rand.nextInt(8)); drop("bone_brick",9+rand.nextInt(5)); dropItem(Items.BEEF,6); if(rand.nextInt(20)==0) drop("apple_axe",1); break;
            case TIMBER_WOLF: dropItem(Item.getItemFromBlock(Blocks.LOG),10+rand.nextInt(12)); if(rand.nextInt(5)==0) drop("dagger",1); break;
            case DEMON_SPIDER: drop("apples",2); drop("balloons",1); dropItem(Items.SPIDER_EYE,8); dropItem(Items.STRING,7); if(rand.nextInt(5)==1) drop("aj_sword",1); if(rand.nextInt(5)==1) drop("egg_demon_spider",1); break;
            case ARCTIC_SCORPION: drop("diamond_gems",10); drop("twilight_star",8); drop("aurora_gem",4); drop("balloons",10); drop("twilicorn_bone",10); drop("derp_muffin",20); drop("stinger",3); drop("arctic_block",24); break;
            case COCKATRICE: dropItem(Items.CHICKEN,4+rand.nextInt(6)); dropItem(Items.POTATO,16+rand.nextInt(6)); if(rand.nextInt(5)==1) drop("crag_scale",1); for(int i=0,n=1+rand.nextInt(5);i<n;i++){int r=rand.nextInt(14);if(r==1) drop("digger",1); else if(r==2) drop("dagger",1);} break;
            case MANTICORE: drop("butterflies",1); drop("bear_fur_block",1); drop("apple_sword",1); int n=4+rand.nextInt(8); drop("cupcakes",n); drop("apple_block",n); break;
            case CRAGADILE: drop("hard_apple",4); drop("aurora_gem",6); drop("twilight_star",4+rand.nextInt(8)); drop("robot_block",8); drop("twilicorn_bone",16); drop("crag_scale",6); break;
            case RAINBOW_CENTIPEDE: drop("rainbow",10+3*(4+rand.nextInt(16))); drop("butterflies",8); drop("robot_block",4+rand.nextInt(28)); drop("antenna",6); if(rand.nextInt(5)==1) drop("egg_centipede",6); break;
            case HYDRA: drop("phoenix_block",50+rand.nextInt(30)); drop("bowser_eye",100+rand.nextInt(160)); drop("bowser_bone",50+rand.nextInt(60)); break;
            case FLAME_DRAGON: drop("bowser_bone",2*(5+rand.nextInt(10))); drop("twilight_star",16+rand.nextInt(6)); break;
            case PHOENIX: drop("phoenix_feather",32); drop("balloons",2+rand.nextInt(6)); if(rand.nextInt(5)==1) drop("phoenix_bow",1); break;
            case CRABZILLA: drop("phoenix_block",2); drop("egg_leviathan",4); drop("egg_parasprite",6); drop("diamond_gems",12); drop("butterflies",12); drop("robot_block",16); break;
            case LEVIATHAN: int amount=12+rand.nextInt(7); drop("apples",amount); drop("balloons",amount); break;
            case WINDIGO: freeWindigoPonies(); drop("twilicorn_item",1); drop("alicorn_sword",2); drop("twilicorn_helmet",1); drop("twilicorn_chestplate",1); drop("twilicorn_leggings",1); drop("twilicorn_boots",1); drop("twilicorn_bow",1); drop("twilicorn_block",768); drop("twilight_star",768+50+rand.nextInt(30)); drop("twilicorn_sword",1); drop("twilicorn_shovel",1); drop("twilicorn_hoe",1); drop("twilicorn_axe",1); drop("twilicorn_pickaxe",1); drop("twi_meat",100+rand.nextInt(160)); break;
            case SPIKEZILLA: drop("hard_apple_block",50+rand.nextInt(30)); drop("twilight_star",3*(100+rand.nextInt(160))); drop("hard_apple",50+rand.nextInt(60)); for (int roll=0, rolls=25+rand.nextInt(15);roll<rolls;roll++) { int prize=rand.nextInt(80); if(prize==0) drop("alicorn_sword",1); else if(prize==1) drop("twilicorn_item",1); } break;
            case URSA_MAJOR: drop("twilight_star",1); drop("ursa_claws",2); drop("yoshi_sword",50+rand.nextInt(30)); drop("bowser_rod",100+rand.nextInt(160)); drop("robot_block",50+rand.nextInt(60)); break;
            case KING_BOWSER: drop("bowser_bone",16*(5+rand.nextInt(10))); drop("bowser_eye",2); break;
            case TWILIGHT_SPARKLE: drop("twilicorn_item",1); drop("twilicorn_helmet",1); drop("twilicorn_chestplate",1); drop("twilicorn_leggings",1); drop("twilicorn_boots",1); drop("twilicorn_bow",1); break;
            case RAINBOW_DASH: drop("dash_meat",6*(16+rand.nextInt(6))); drop("lightning_cloud",2+rand.nextInt(6)); break;
            case APPLEJACK: drop("apples",102); drop("apple_helmet",10); drop("apple_chestplate",10); drop("apple_leggings",10); drop("apple_boots",10); break;
            case THUNDER_HOOVES: drop("balloons",10); drop("butterflies",10); drop("bear_fur",4+rand.nextInt(5)); break;
            case YAK_PRINCE: drop("hard_apple",3); drop("hard_apple_block",1); drop("bear_fur",12+rand.nextInt(5)); drop("balloons",15); drop("yak_horn",2); break;
            case MAVIS: drop("diamond_gems",1); drop("butterflies",1); break;
            case MOOSE_BIG: drop("balloons",10); drop("butterflies",10); drop("diamond_gems",10); drop("bear_fur",10); break;
            case SKULL_BOSS: drop("bone_brick",5*(8+rand.nextInt(6))); drop("bone_ore",8*(16+rand.nextInt(6))); drop("bone_wall",4*(2+rand.nextInt(6))); if(rand.nextInt(5)==1) drop("bowser_bone",5); if(rand.nextInt(5)==1) drop("phoenix_feather",3); break;
            case IRON_WILL: drop("bear_tooth",1); dropItem(Items.GOLDEN_APPLE,1); int ironDrops=2+rand.nextInt(5); dropItem(Items.COOKED_BEEF,ironDrops); dropItem(Items.ARROW,ironDrops); dropItem(Items.APPLE,ironDrops); dropItem(Items.ENDER_EYE,2); for(int i=0,ironCount=1+rand.nextInt(5);i<ironCount;i++){int r=rand.nextInt(20);if(r==2) drop("aj_shovel",1); else if(r==3) drop("aj_sword",1); else if(r==4) drop("hard_apple_block",1);} break;
            case SKULL: drop("bone_brick",3*(8+rand.nextInt(6))); drop("bone_ore",4*(16+rand.nextInt(6))); drop("bone_wall",2*(2+rand.nextInt(6))); break;
            case ROBOT_SOMBRA: dropItem(Item.getItemFromBlock(Blocks.LEVER),8); dropItem(Item.getItemFromBlock(Blocks.IRON_BLOCK),10); dropItem(Items.IRON_INGOT,16); dropItem(Items.REDSTONE,4); dropItem(Items.REPEATER,6); dropItem(Item.getItemFromBlock(Blocks.REDSTONE_BLOCK),2); drop("robot_block",2); if(rand.nextInt(3)==1) dropItem(Item.getItemFromBlock(Blocks.BEACON),1); break;
            case CENTIPEDE: drop("apples",1); drop("balloons",1); drop("antenna",2); if(rand.nextInt(14)==0) drop("dash_meat",1); break;
        }
    }
    private static void register(Object mod,Kind kind,Class<? extends LegacyCreature> type,int id) {
        EntityRegistry.registerModEntity(new ResourceLocation(MythicalCreaturesPort.MOD_ID,kind.id),type,kind.id,id,mod,96,3,true);
    }
    public static void register(Object mod) {
        register(mod, Kind.BEAR, Bear.class, 10);
        register(mod, Kind.MOOSE, Moose.class, 11);
        register(mod, Kind.BUFFALO, Buffalo.class, 12);
        register(mod, Kind.RHINOCEROS, Rhinoceros.class, 13);
        register(mod, Kind.TIMBER_WOLF, TimberWolf.class, 14);
        register(mod, Kind.CENTIPEDE, Centipede.class, 15);
        register(mod, Kind.DEMON_SPIDER, DemonSpider.class, 16);
        register(mod, Kind.ARCTIC_SCORPION, ArcticScorpion.class, 17);
        register(mod, Kind.COCKATRICE, Cockatrice.class, 18);
        register(mod, Kind.MANTICORE, Manticore.class, 19);
        register(mod, Kind.CRAGADILE, Cragadile.class, 20);
        register(mod, Kind.RAINBOW_CENTIPEDE, RainbowCentipede.class, 21);
        register(mod, Kind.HYDRA, Hydra.class, 22);
        register(mod, Kind.FLAME_DRAGON, FlameDragon.class, 23);
        register(mod, Kind.PHOENIX, Phoenix.class, 24);
        register(mod, Kind.CRABZILLA, Crabzilla.class, 25);
        register(mod, Kind.LEVIATHAN, Leviathan.class, 26);
        register(mod, Kind.WINDIGO, Windigo.class, 27);
        register(mod, Kind.PARASPRITE, Parasprite.class, 28);
        register(mod, Kind.SPIKEZILLA, Spikezilla.class, 29);
        register(mod, Kind.URSA_MAJOR, UrsaMajor.class, 30);
        register(mod, Kind.KING_BOWSER, KingBowser.class, 31);
        register(mod, Kind.TWILIGHT_SPARKLE, TwilightSparkle.class, 32);
        register(mod, Kind.RAINBOW_DASH, RainbowDash.class, 33);
        register(mod, Kind.APPLEJACK, AppleJack.class, 34);
        register(mod, Kind.THUNDER_HOOVES, ThunderHooves.class, 35);
        register(mod, Kind.YAK_PRINCE, YakPrince.class, 36);
        register(mod, Kind.MAVIS, Mavis.class, 37);
        register(mod, Kind.MOOSE_BIG, MooseBig.class, 38);
        register(mod, Kind.SKULL_BOSS, SkullBoss.class, 39);
        register(mod, Kind.IRON_WILL, IronWill.class, 40);
        register(mod, Kind.TOUGH_GUY, ToughGuy.class, 41);
        register(mod, Kind.DARKNESS, Darkness.class, 42);
        register(mod, Kind.SKULL, Skull.class, 43);
        register(mod, Kind.DASH_CLOUD, DashCloud.class, 44);
        register(mod, Kind.ROBOT_SOMBRA, RobotSombra.class, 45);
        register(mod, Kind.TWILICORN_MAGIC, TwilicornMagic.class, 46);
    }
    public static final class Bear extends LegacyCreature { public Bear(World world) { super(world); } @Override public Kind kind() { return Kind.BEAR; } }
    public static final class Moose extends LegacyCreature { public Moose(World world) { super(world); } @Override public Kind kind() { return Kind.MOOSE; } }
    public static final class Buffalo extends LegacyCreature { public Buffalo(World world) { super(world); } @Override public Kind kind() { return Kind.BUFFALO; } }
    public static final class Rhinoceros extends LegacyCreature { public Rhinoceros(World world) { super(world); } @Override public Kind kind() { return Kind.RHINOCEROS; } }
    public static final class TimberWolf extends LegacyCreature { public TimberWolf(World world) { super(world); } @Override public Kind kind() { return Kind.TIMBER_WOLF; } }
    public static final class Centipede extends LegacyCreature { public Centipede(World world) { super(world); } @Override public Kind kind() { return Kind.CENTIPEDE; } }
    public static final class DemonSpider extends LegacyCreature { public DemonSpider(World world) { super(world); } @Override public Kind kind() { return Kind.DEMON_SPIDER; } }
    public static final class ArcticScorpion extends LegacyCreature { public ArcticScorpion(World world) { super(world); } @Override public Kind kind() { return Kind.ARCTIC_SCORPION; } }
    public static final class Cockatrice extends LegacyCreature { public Cockatrice(World world) { super(world); } @Override public Kind kind() { return Kind.COCKATRICE; } }
    public static final class Manticore extends LegacyCreature { public Manticore(World world) { super(world); } @Override public Kind kind() { return Kind.MANTICORE; } }
    public static final class Cragadile extends LegacyCreature { public Cragadile(World world) { super(world); } @Override public Kind kind() { return Kind.CRAGADILE; } }
    public static final class RainbowCentipede extends LegacyCreature { public RainbowCentipede(World world) { super(world); } @Override public Kind kind() { return Kind.RAINBOW_CENTIPEDE; } }

    public static final class Hydra extends LegacyCreature { public Hydra(World world) { super(world); } @Override public Kind kind() { return Kind.HYDRA; } }
    public static final class FlameDragon extends LegacyCreature { public FlameDragon(World world) { super(world); } @Override public Kind kind() { return Kind.FLAME_DRAGON; } }
    public static final class Phoenix extends LegacyCreature { public Phoenix(World world) { super(world); } @Override public Kind kind() { return Kind.PHOENIX; } }
    public static final class Crabzilla extends LegacyCreature { public Crabzilla(World world) { super(world); } @Override public Kind kind() { return Kind.CRABZILLA; } }
    public static final class Leviathan extends LegacyCreature { public Leviathan(World world) { super(world); } @Override public Kind kind() { return Kind.LEVIATHAN; } }
    public static final class Windigo extends LegacyCreature { public Windigo(World world) { super(world); } @Override public Kind kind() { return Kind.WINDIGO; } }
    public static final class Parasprite extends LegacyCreature { public Parasprite(World world) { super(world); } @Override public Kind kind() { return Kind.PARASPRITE; } }
    public static final class Spikezilla extends LegacyCreature { public Spikezilla(World world) { super(world); } @Override public Kind kind() { return Kind.SPIKEZILLA; } }

    public static final class UrsaMajor extends LegacyCreature { public UrsaMajor(World world) { super(world); } @Override public Kind kind() { return Kind.URSA_MAJOR; } }
    public static final class KingBowser extends LegacyCreature { public KingBowser(World world) { super(world); } @Override public Kind kind() { return Kind.KING_BOWSER; } }
    public static final class TwilightSparkle extends LegacyCreature { public TwilightSparkle(World world) { super(world); } @Override public Kind kind() { return Kind.TWILIGHT_SPARKLE; } }
    public static final class RainbowDash extends LegacyCreature { public RainbowDash(World world) { super(world); } @Override public Kind kind() { return Kind.RAINBOW_DASH; } }
    public static final class AppleJack extends LegacyCreature { public AppleJack(World world) { super(world); } @Override public Kind kind() { return Kind.APPLEJACK; } }
    public static final class ThunderHooves extends LegacyCreature { public ThunderHooves(World world) { super(world); } @Override public Kind kind() { return Kind.THUNDER_HOOVES; } }
    public static final class YakPrince extends LegacyCreature { public YakPrince(World world) { super(world); } @Override public Kind kind() { return Kind.YAK_PRINCE; } }
    public static final class Mavis extends LegacyCreature { public Mavis(World world) { super(world); } @Override public Kind kind() { return Kind.MAVIS; } }
    public static final class MooseBig extends LegacyCreature { public MooseBig(World world) { super(world); } @Override public Kind kind() { return Kind.MOOSE_BIG; } }
    public static final class SkullBoss extends LegacyCreature { public SkullBoss(World world) { super(world); } @Override public Kind kind() { return Kind.SKULL_BOSS; } }
    public static final class IronWill extends LegacyCreature { public IronWill(World world) { super(world); } @Override public Kind kind() { return Kind.IRON_WILL; } }
    public static final class ToughGuy extends LegacyCreature { public ToughGuy(World world) { super(world); } @Override public Kind kind() { return Kind.TOUGH_GUY; } }
    public static final class Darkness extends LegacyCreature { public Darkness(World world) { super(world); } @Override public Kind kind() { return Kind.DARKNESS; } }
    public static final class Skull extends LegacyCreature { public Skull(World world) { super(world); } @Override public Kind kind() { return Kind.SKULL; } }
    public static final class DashCloud extends LegacyCreature { public DashCloud(World world) { super(world); } @Override public Kind kind() { return Kind.DASH_CLOUD; } }
    public static final class RobotSombra extends LegacyCreature { public RobotSombra(World world) { super(world); } @Override public Kind kind() { return Kind.ROBOT_SOMBRA; } }
    public static final class TwilicornMagic extends LegacyCreature { public TwilicornMagic(World world) { super(world); } @Override public Kind kind() { return Kind.TWILICORN_MAGIC; } }
}
