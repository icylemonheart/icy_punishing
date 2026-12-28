package com.icypunishing.skill;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public class SkillState {
    public static final int HOTBAR_SLOTS = 8;
    public static final int STORED_SLOTS = 8;
    public static final int MAX_ORBS = HOTBAR_SLOTS + STORED_SLOTS;
    public static final int MAX_ENERGY = 100;

    public static final int MAX_OVERLOAD = 60;

    private final List<SignalOrb> orbs = new ArrayList<>(MAX_ORBS);
    private int energy;
    private boolean combatMode;
    private int burstTicks;
    private int fireBuffTicks;
    private float fireRatio;

    public static final long NO_TIME = -100_000L;

    private long lastTripleGameTime = NO_TIME;
    private long lastCombatGameTime = NO_TIME;
    private long combatCooldownUntil = NO_TIME;
    private long lastDodgeGameTime = NO_TIME;
    private int rageStacks;
    private int rageTicks;

    private int skillMilestone;
    private int dodgeCooldownTicks;

    private int dawnBladeTicks;

    private int lightningStacks;

    private int lightningTicks;

    private int ultShadowTicks;

    private int dawnExtraTicks;

    private int thunderChargeTicks;

    private int ultRefundTicks;

    private int swordAuraTicks;

    private int superArmorTicks;

    private int swordStacks;

    private int enhanceTicks;

    private int enhanceTier;

    private int crimsonTicks;

    private int orbBuffStacks;

    private int orbBuffTicks;

    private int ultSwordTicks;

    private int blueTripleTicks;

    private boolean deployEnergyGranted;

    private long auraOrbReadyTime = NO_TIME;

    private int ultLockTicks;

    private double ultLockX;
    private double ultLockY;
    private double ultLockZ;

    private int overload;

    private int ultFieldTicks;

    private int polarTicks;

    private int radiationTicks;

    private int brandTicks;

    private int brandTier;

    private int coreAtkStacks;

    private int coreAtkTicks;

    private int polarChain;

    private boolean yayuPolar;

    private int yayuUltPoints;

    private long yayuPolarCooldownUntil = NO_TIME;

    private int yayuIceBuffTicks;

    private boolean yayuDeployInit;

    public List<SignalOrb> getOrbs() {
        return orbs;
    }

    public int getEnergy() {
        return energy;
    }

    public boolean isCombatMode() {
        return combatMode;
    }

    public void setCombatMode(boolean combatMode) {
        this.combatMode = combatMode;
    }

    public int getBurstTicks() {
        return burstTicks;
    }

    public void setBurstTicks(int burstTicks) {
        this.burstTicks = burstTicks;
    }

    public int getFireBuffTicks() {
        return fireBuffTicks;
    }

    public void setFireBuffTicks(int fireBuffTicks) {
        this.fireBuffTicks = fireBuffTicks;
    }

    public float getFireRatio() {
        return fireRatio;
    }

    public void setFireRatio(float fireRatio) {
        this.fireRatio = fireRatio;
    }

    public long getLastTripleGameTime() {
        return lastTripleGameTime;
    }

    public void setLastTripleGameTime(long lastTripleGameTime) {
        this.lastTripleGameTime = lastTripleGameTime;
    }

    public long getLastCombatGameTime() {
        return lastCombatGameTime;
    }

    public void setLastCombatGameTime(long lastCombatGameTime) {
        this.lastCombatGameTime = lastCombatGameTime;
    }

    public long getCombatCooldownUntil() {
        return combatCooldownUntil;
    }

    public void setCombatCooldownUntil(long combatCooldownUntil) {
        this.combatCooldownUntil = combatCooldownUntil;
    }

    public long getLastDodgeGameTime() {
        return lastDodgeGameTime;
    }

    public void setLastDodgeGameTime(long lastDodgeGameTime) {
        this.lastDodgeGameTime = lastDodgeGameTime;
    }

    public int getRageStacks() {
        return rageStacks;
    }

    public void setRageStacks(int rageStacks) {
        this.rageStacks = rageStacks;
    }

    public int getRageTicks() {
        return rageTicks;
    }

    public void setRageTicks(int rageTicks) {
        this.rageTicks = rageTicks;
    }

    public int getSkillMilestone() {
        return skillMilestone;
    }

    public void setSkillMilestone(int skillMilestone) {
        this.skillMilestone = skillMilestone;
    }

    public int getDodgeCooldownTicks() {
        return dodgeCooldownTicks;
    }

    public void setDodgeCooldownTicks(int dodgeCooldownTicks) {
        this.dodgeCooldownTicks = dodgeCooldownTicks;
    }

    public int getDawnBladeTicks() {
        return dawnBladeTicks;
    }

    public void setDawnBladeTicks(int dawnBladeTicks) {
        this.dawnBladeTicks = dawnBladeTicks;
    }

    public int getLightningStacks() {
        return lightningStacks;
    }

    public void setLightningStacks(int lightningStacks) {
        this.lightningStacks = Math.max(0, lightningStacks);
    }

    public int getLightningTicks() {
        return lightningTicks;
    }

    public void setLightningTicks(int lightningTicks) {
        this.lightningTicks = lightningTicks;
    }

    public int getUltShadowTicks() {
        return ultShadowTicks;
    }

    public void setUltShadowTicks(int ultShadowTicks) {
        this.ultShadowTicks = ultShadowTicks;
    }

    public int getDawnExtraTicks() {
        return dawnExtraTicks;
    }

    public void setDawnExtraTicks(int dawnExtraTicks) {
        this.dawnExtraTicks = dawnExtraTicks;
    }

    public int getThunderChargeTicks() {
        return thunderChargeTicks;
    }

    public void setThunderChargeTicks(int thunderChargeTicks) {
        this.thunderChargeTicks = thunderChargeTicks;
    }

    public int getUltRefundTicks() {
        return ultRefundTicks;
    }

    public void setUltRefundTicks(int ultRefundTicks) {
        this.ultRefundTicks = ultRefundTicks;
    }

    public int getSwordAuraTicks() {
        return swordAuraTicks;
    }

    public void setSwordAuraTicks(int swordAuraTicks) {
        this.swordAuraTicks = Math.max(0, swordAuraTicks);
    }

    public int getSuperArmorTicks() {
        return superArmorTicks;
    }

    public void setSuperArmorTicks(int superArmorTicks) {
        this.superArmorTicks = Math.max(0, superArmorTicks);
    }

    public int getSwordStacks() {
        return swordStacks;
    }

    public void setSwordStacks(int swordStacks) {
        this.swordStacks = Math.max(0, Math.min(2, swordStacks));
    }

    public int getEnhanceTicks() {
        return enhanceTicks;
    }

    public void setEnhanceTicks(int enhanceTicks) {
        this.enhanceTicks = Math.max(0, enhanceTicks);
    }

    public int getEnhanceTier() {
        return enhanceTier;
    }

    public void setEnhanceTier(int enhanceTier) {
        this.enhanceTier = enhanceTier;
    }

    public int getCrimsonTicks() {
        return crimsonTicks;
    }

    public void setCrimsonTicks(int crimsonTicks) {
        this.crimsonTicks = Math.max(0, crimsonTicks);
    }

    public int getOrbBuffStacks() {
        return orbBuffStacks;
    }

    public void setOrbBuffStacks(int orbBuffStacks) {
        this.orbBuffStacks = Math.max(0, Math.min(10, orbBuffStacks));
    }

    public int getOrbBuffTicks() {
        return orbBuffTicks;
    }

    public void setOrbBuffTicks(int orbBuffTicks) {
        this.orbBuffTicks = Math.max(0, orbBuffTicks);
    }

    public int getUltSwordTicks() {
        return ultSwordTicks;
    }

    public void setUltSwordTicks(int ultSwordTicks) {
        this.ultSwordTicks = Math.max(0, ultSwordTicks);
    }

    public int getBlueTripleTicks() {
        return blueTripleTicks;
    }

    public void setBlueTripleTicks(int blueTripleTicks) {
        this.blueTripleTicks = Math.max(0, blueTripleTicks);
    }

    public boolean isDeployEnergyGranted() {
        return deployEnergyGranted;
    }

    public void setDeployEnergyGranted(boolean deployEnergyGranted) {
        this.deployEnergyGranted = deployEnergyGranted;
    }

    public long getAuraOrbReadyTime() {
        return auraOrbReadyTime;
    }

    public void setAuraOrbReadyTime(long auraOrbReadyTime) {
        this.auraOrbReadyTime = auraOrbReadyTime;
    }

    public int getUltLockTicks() {
        return ultLockTicks;
    }

    public void startUltLock(int ticks, double x, double y, double z) {
        this.ultLockTicks = ticks;
        this.ultLockX = x;
        this.ultLockY = y;
        this.ultLockZ = z;
    }

    public void tickUltLock() {
        if (ultLockTicks > 0) {
            ultLockTicks--;
        }
    }

    public void clearUltLock() {
        this.ultLockTicks = 0;
    }

    public double getUltLockX() {
        return ultLockX;
    }

    public double getUltLockY() {
        return ultLockY;
    }

    public double getUltLockZ() {
        return ultLockZ;
    }

    public int getOverload() {
        return overload;
    }

    public void setOverload(int overload) {
        this.overload = Math.max(0, Math.min(MAX_OVERLOAD, overload));
    }

    public int getUltFieldTicks() {
        return ultFieldTicks;
    }

    public void setUltFieldTicks(int ultFieldTicks) {
        this.ultFieldTicks = Math.max(0, ultFieldTicks);
    }

    public int getPolarTicks() {
        return polarTicks;
    }

    public void setPolarTicks(int polarTicks) {
        this.polarTicks = Math.max(0, polarTicks);
    }

    public int getRadiationTicks() {
        return radiationTicks;
    }

    public void setRadiationTicks(int radiationTicks) {
        this.radiationTicks = Math.max(0, radiationTicks);
    }

    public int getBrandTicks() {
        return brandTicks;
    }

    public void setBrandTicks(int brandTicks) {
        this.brandTicks = Math.max(0, brandTicks);
    }

    public int getBrandTier() {
        return brandTier;
    }

    public void setBrandTier(int brandTier) {
        this.brandTier = Math.max(0, Math.min(3, brandTier));
    }

    public int getCoreAtkStacks() {
        return coreAtkStacks;
    }

    public void setCoreAtkStacks(int coreAtkStacks) {
        this.coreAtkStacks = Math.max(0, Math.min(3, coreAtkStacks));
    }

    public int getCoreAtkTicks() {
        return coreAtkTicks;
    }

    public void setCoreAtkTicks(int coreAtkTicks) {
        this.coreAtkTicks = Math.max(0, coreAtkTicks);
    }

    public int getPolarChain() {
        return polarChain;
    }

    public void setPolarChain(int polarChain) {
        this.polarChain = Math.max(0, Math.min(3, polarChain));
    }

    public boolean isYayuPolar() {
        return yayuPolar;
    }

    public void setYayuPolar(boolean yayuPolar) {
        this.yayuPolar = yayuPolar;
    }

    public int getYayuUltPoints() {
        return yayuUltPoints;
    }

    public void setYayuUltPoints(int yayuUltPoints) {
        this.yayuUltPoints = Math.max(0, Math.min(4, yayuUltPoints));
    }

    public long getYayuPolarCooldownUntil() {
        return yayuPolarCooldownUntil;
    }

    public void setYayuPolarCooldownUntil(long yayuPolarCooldownUntil) {
        this.yayuPolarCooldownUntil = yayuPolarCooldownUntil;
    }

    public int getYayuIceBuffTicks() {
        return yayuIceBuffTicks;
    }

    public void setYayuIceBuffTicks(int yayuIceBuffTicks) {
        this.yayuIceBuffTicks = Math.max(0, yayuIceBuffTicks);
    }

    public boolean isYayuDeployInit() {
        return yayuDeployInit;
    }

    public void setYayuDeployInit(boolean yayuDeployInit) {
        this.yayuDeployInit = yayuDeployInit;
    }

    public void convertAllOrbs(SignalOrb orb) {
        orbs.replaceAll(o -> orb);
    }

    public void sortGrouped() {
        orbs.sort(java.util.Comparator.comparingInt(o -> o.id));
    }

    public boolean addOrb(SignalOrb orb) {
        if (orbs.size() >= MAX_ORBS) {
            return false;
        }
        orbs.add(orb);
        return true;
    }

    public SignalOrb orbAt(int index) {
        return index >= 0 && index < orbs.size() ? orbs.get(index) : null;
    }

    public int consumeAt(int index) {
        SignalOrb color = orbAt(index);
        if (color == null) {
            return 0;
        }
        int start = index;
        while (start - 1 >= 0 && orbs.get(start - 1) == color) {
            start--;
        }
        int end = index;
        int limit = Math.min(orbs.size(), HOTBAR_SLOTS) - 1;
        while (end + 1 <= limit && orbs.get(end + 1) == color) {
            end++;
        }

        if (end - start + 1 > 3) {
            int s = Math.max(start, Math.min(index - 1, end - 2));
            start = s;
            end = s + 2;
        }
        int consumed = end - start + 1;
        orbs.subList(start, end + 1).clear();
        return consumed;
    }

    public int consumeOne(int index) {
        if (orbAt(index) == null) {
            return 0;
        }
        orbs.remove(index);
        return 1;
    }

    public void addEnergy(int v) {
        energy = Math.max(0, Math.min(MAX_ENERGY, energy + v));
    }

    public void setEnergy(int energy) {
        this.energy = Math.max(0, Math.min(MAX_ENERGY, energy));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (SignalOrb orb : orbs) {
            CompoundTag o = new CompoundTag();
            o.putInt("c", orb.id);
            list.add(o);
        }
        tag.put("orbs", list);
        tag.putInt("energy", energy);
        tag.putBoolean("combat", combatMode);
        tag.putInt("burst", burstTicks);
        tag.putInt("fire", fireBuffTicks);
        tag.putFloat("fireRatio", fireRatio);
        tag.putLong("lastTriple", lastTripleGameTime);
        tag.putLong("lastCombat", lastCombatGameTime);
        tag.putLong("combatCd", combatCooldownUntil);
        tag.putLong("lastDodge", lastDodgeGameTime);
        tag.putInt("rageStacks", rageStacks);
        tag.putInt("rageTicks", rageTicks);
        tag.putInt("skillMilestone", skillMilestone);
        tag.putInt("dodgeCd", dodgeCooldownTicks);
        tag.putInt("dawnBlade", dawnBladeTicks);
        tag.putInt("lightStacks", lightningStacks);
        tag.putInt("lightTicks", lightningTicks);
        tag.putInt("ultShadow", ultShadowTicks);
        tag.putInt("dawnExtra", dawnExtraTicks);
        tag.putInt("thunderCharge", thunderChargeTicks);
        tag.putInt("ultRefund", ultRefundTicks);
        tag.putInt("swordAura", swordAuraTicks);
        tag.putInt("swordStacks", swordStacks);
        tag.putInt("enhanceTicks", enhanceTicks);
        tag.putInt("enhanceTier", enhanceTier);
        tag.putInt("crimsonTicks", crimsonTicks);
        tag.putInt("orbBuffStacks", orbBuffStacks);
        tag.putInt("orbBuffTicks", orbBuffTicks);
        tag.putInt("ultSword", ultSwordTicks);
        tag.putInt("blueTriple", blueTripleTicks);
        tag.putBoolean("deployEnergy", deployEnergyGranted);
        tag.putLong("auraOrbReady", auraOrbReadyTime);
        tag.putInt("overload", overload);
        tag.putInt("ultField", ultFieldTicks);
        tag.putInt("polar", polarTicks);
        tag.putInt("radiation", radiationTicks);
        tag.putInt("brandTicks", brandTicks);
        tag.putInt("brandTier", brandTier);
        tag.putInt("coreAtkStacks", coreAtkStacks);
        tag.putInt("coreAtkTicks", coreAtkTicks);
        tag.putInt("polarChain", polarChain);
        tag.putBoolean("yayuPolar", yayuPolar);
        tag.putInt("yayuUltPoints", yayuUltPoints);
        tag.putLong("yayuPolarCd", yayuPolarCooldownUntil);
        tag.putInt("yayuIceBuff", yayuIceBuffTicks);
        tag.putBoolean("yayuDeployInit", yayuDeployInit);
        return tag;
    }

    public static SkillState load(CompoundTag tag) {
        SkillState state = new SkillState();
        ListTag list = tag.getList("orbs", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            state.orbs.add(SignalOrb.byId(list.getCompound(i).getInt("c")));
        }
        state.energy = tag.getInt("energy");
        state.combatMode = tag.getBoolean("combat");
        state.burstTicks = tag.getInt("burst");
        state.fireBuffTicks = tag.getInt("fire");
        state.fireRatio = tag.getFloat("fireRatio");
        state.lastTripleGameTime = clampTime(readTime(tag, "lastTriple"));
        state.lastCombatGameTime = clampTime(readTime(tag, "lastCombat"));
        state.combatCooldownUntil = clampTime(readTime(tag, "combatCd"));
        state.lastDodgeGameTime = clampTime(readTime(tag, "lastDodge"));
        state.rageStacks = tag.getInt("rageStacks");
        state.rageTicks = tag.getInt("rageTicks");
        state.skillMilestone = tag.getInt("skillMilestone");
        state.dodgeCooldownTicks = tag.getInt("dodgeCd");
        state.dawnBladeTicks = tag.getInt("dawnBlade");
        state.lightningStacks = tag.getInt("lightStacks");
        state.lightningTicks = tag.getInt("lightTicks");
        state.ultShadowTicks = tag.getInt("ultShadow");
        state.dawnExtraTicks = tag.getInt("dawnExtra");
        state.thunderChargeTicks = tag.getInt("thunderCharge");
        state.ultRefundTicks = tag.getInt("ultRefund");
        state.swordAuraTicks = tag.getInt("swordAura");
        state.swordStacks = tag.getInt("swordStacks");
        state.enhanceTicks = tag.getInt("enhanceTicks");
        state.enhanceTier = tag.getInt("enhanceTier");
        state.crimsonTicks = tag.getInt("crimsonTicks");
        state.orbBuffStacks = tag.getInt("orbBuffStacks");
        state.orbBuffTicks = tag.getInt("orbBuffTicks");
        state.ultSwordTicks = tag.getInt("ultSword");
        state.blueTripleTicks = tag.getInt("blueTriple");
        state.deployEnergyGranted = tag.getBoolean("deployEnergy");
        state.auraOrbReadyTime = clampTime(readTime(tag, "auraOrbReady"));
        state.overload = Math.max(0, Math.min(MAX_OVERLOAD, tag.getInt("overload")));
        state.ultFieldTicks = tag.getInt("ultField");
        state.polarTicks = tag.getInt("polar");
        state.radiationTicks = tag.getInt("radiation");
        state.brandTicks = tag.getInt("brandTicks");
        state.brandTier = tag.getInt("brandTier");
        state.coreAtkStacks = tag.getInt("coreAtkStacks");
        state.coreAtkTicks = tag.getInt("coreAtkTicks");
        state.polarChain = tag.getInt("polarChain");
        state.yayuPolar = tag.getBoolean("yayuPolar");
        state.yayuUltPoints = Math.max(0, Math.min(4, tag.getInt("yayuUltPoints")));
        state.yayuPolarCooldownUntil = clampTime(readTime(tag, "yayuPolarCd"));
        state.yayuIceBuffTicks = tag.getInt("yayuIceBuff");
        state.yayuDeployInit = tag.getBoolean("yayuDeployInit");
        return state;
    }

    private static long readTime(CompoundTag tag, String key) {
        return tag.contains(key) ? tag.getLong(key) : NO_TIME;
    }

    private static long clampTime(long value) {
        return value < NO_TIME ? NO_TIME : value;
    }

    public static final Codec<SkillState> CODEC = CompoundTag.CODEC.xmap(SkillState::load, SkillState::save);
}
