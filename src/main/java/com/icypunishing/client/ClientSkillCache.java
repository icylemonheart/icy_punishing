package com.icypunishing.client;

import com.icypunishing.network.ClientboundSkillStatePayload;
import com.icypunishing.skill.SignalOrb;

import java.util.ArrayList;
import java.util.List;

public final class ClientSkillCache {

    public static volatile boolean holdingSkillWeapon;
    public static volatile boolean combatMode;

    private static final List<SignalOrb> orbs = new ArrayList<>();
    private static volatile int energy;
    private static volatile int burstTicks;
    private static volatile int fireBuffTicks;
    private static volatile int rageStacks;
    private static volatile int rageTicks;
    private static volatile int dodgeCooldownTicks;
    private static volatile int dawnBladeTicks;
    private static volatile int lightningStacks;
    private static volatile int lightningTicks;
    private static volatile int ultShadowTicks;
    private static volatile int dawnExtraTicks;
    private static volatile int ultEnergyCost;
    private static volatile int swordAuraTicks;
    private static volatile int swordStacks;
    private static volatile int enhanceTicks;
    private static volatile int enhanceTier;
    private static volatile int crimsonTicks;
    private static volatile int orbBuffStacks;
    private static volatile int ultSwordTicks;
    private static volatile int overload;
    private static volatile int ultFieldTicks;
    private static volatile int polarTicks;
    private static volatile int radiationTicks;
    private static volatile int brandTicks;
    private static volatile int brandTier;
    private static volatile int coreAtkStacks;
    private static volatile int coreAtkTicks;
    private static volatile int polarChain;
    private static volatile boolean yayuPolar;
    private static volatile int yayuUltPoints;
    private static volatile int yayuIceBuffTicks;

    private ClientSkillCache() {
    }

    public static void update(ClientboundSkillStatePayload payload) {
        synchronized (orbs) {
            orbs.clear();
            for (byte id : payload.orbIds()) {
                orbs.add(SignalOrb.byId(id));
            }
        }
        energy = payload.energy();
        burstTicks = payload.burstTicks();
        fireBuffTicks = payload.fireBuffTicks();
        holdingSkillWeapon = payload.holdingSkillWeapon();
        combatMode = payload.combatMode();
        rageStacks = payload.rageStacks();
        rageTicks = payload.rageTicks();
        dodgeCooldownTicks = payload.dodgeCooldownTicks();
        dawnBladeTicks = payload.dawnBladeTicks();
        lightningStacks = payload.lightningStacks();
        lightningTicks = payload.lightningTicks();
        ultShadowTicks = payload.ultShadowTicks();
        dawnExtraTicks = payload.dawnExtraTicks();
        ultEnergyCost = payload.ultEnergyCost();
        swordAuraTicks = payload.swordAuraTicks();
        swordStacks = payload.swordStacks();
        enhanceTicks = payload.enhanceTicks();
        enhanceTier = payload.enhanceTier();
        crimsonTicks = payload.crimsonTicks();
        orbBuffStacks = payload.orbBuffStacks();
        ultSwordTicks = payload.ultSwordTicks();
        overload = payload.overload();
        ultFieldTicks = payload.ultFieldTicks();
        polarTicks = payload.polarTicks();
        radiationTicks = payload.radiationTicks();
        brandTicks = payload.brandTicks();
        brandTier = payload.brandTier();
        coreAtkStacks = payload.coreAtkStacks();
        coreAtkTicks = payload.coreAtkTicks();
        polarChain = payload.polarChain();
        yayuPolar = payload.yayuPolar();
        yayuUltPoints = payload.yayuUltPoints();
        yayuIceBuffTicks = payload.yayuIceBuffTicks();
    }

    public static List<SignalOrb> orbsSnapshot() {
        synchronized (orbs) {
            return List.copyOf(orbs);
        }
    }

    public static int energy() {
        return energy;
    }

    public static int burstTicks() {
        return burstTicks;
    }

    public static int fireBuffTicks() {
        return fireBuffTicks;
    }

    public static int rageStacks() {
        return rageStacks;
    }

    public static int rageTicks() {
        return rageTicks;
    }

    public static int dodgeCooldownTicks() {
        return dodgeCooldownTicks;
    }

    public static int dawnBladeTicks() {
        return dawnBladeTicks;
    }

    public static int lightningStacks() {
        return lightningStacks;
    }

    public static int lightningTicks() {
        return lightningTicks;
    }

    public static int ultShadowTicks() {
        return ultShadowTicks;
    }

    public static int dawnExtraTicks() {
        return dawnExtraTicks;
    }

    public static int ultEnergyCost() {
        return ultEnergyCost > 0 ? ultEnergyCost : com.icypunishing.skill.SkillState.MAX_ENERGY;
    }

    public static int swordAuraTicks() {
        return swordAuraTicks;
    }

    public static int swordStacks() {
        return swordStacks;
    }

    public static int enhanceTicks() {
        return enhanceTicks;
    }

    public static int enhanceTier() {
        return enhanceTier;
    }

    public static int crimsonTicks() {
        return crimsonTicks;
    }

    public static int orbBuffStacks() {
        return orbBuffStacks;
    }

    public static int ultSwordTicks() {
        return ultSwordTicks;
    }

    public static int overload() {
        return overload;
    }

    public static int ultFieldTicks() {
        return ultFieldTicks;
    }

    public static int polarTicks() {
        return polarTicks;
    }

    public static int radiationTicks() {
        return radiationTicks;
    }

    public static int brandTicks() {
        return brandTicks;
    }

    public static int brandTier() {
        return brandTier;
    }

    public static int coreAtkStacks() {
        return coreAtkStacks;
    }

    public static int coreAtkTicks() {
        return coreAtkTicks;
    }

    public static int polarChain() {
        return polarChain;
    }

    public static boolean yayuPolar() {
        return yayuPolar;
    }

    public static int yayuUltPoints() {
        return yayuUltPoints;
    }

    public static int yayuIceBuffTicks() {
        return yayuIceBuffTicks;
    }
}
