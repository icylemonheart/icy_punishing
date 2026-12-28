package com.icypunishing.client.pgrfx;

import com.icypunishing.client.IcyPunishingClient;
import com.icypunishing.client.obj.ObjKatanaRenderer;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class PgrFxInstance {

    private static final float GRAVITY = -9.81f;
    private static final double MAX_DIST_SQ = 512.0 * 512.0;
    private static final float STEP = 1f / 60f;

    private static final float LOOP_ONLY_LIFETIME = 7.5f;

    public static final int FOLLOW_ENTITY_BASE = 100000;

    public static final int FOLLOW_SCALE_BASE = 150000;

    public static final int FOLLOW_FORWARD = 200000;

    public static final int FOLLOW_FORWARD_RIGID = 200001;

    public static final int FOLLOW_FORWARD_RIGID_BASE = 210000;
    private static final float RIGID_FLY_SPEED = 2.0f;

    private static final float RIGID_SPIN_SPEED = 7.5f;

    private static final float FORWARD_SPEED = 15f;
    private static final float FORWARD_FLY_TIME = 0.78f;

    private static final float GPU_SPRITE_SIZE = 0.11f;

    private static final float HL_BLADE_BASE_Y = 0.587f;
    private static final float HL_BLADE_TIP_Y = 3.54f;
    private static final float HL_ROOT_BASE_Y = -0.1656f;
    private static final float HL_ROOT_TIP_Y = 1.0961f;
    private static final float HL_LEN_SCALE =
            (HL_BLADE_TIP_Y - HL_BLADE_BASE_Y) / (HL_ROOT_TIP_Y - HL_ROOT_BASE_Y);

    private static final float[] HL_CURVE_Y = {
            0.587f, 0.80f, 1.10f, 1.30f, 1.60f, 2.00f, 2.50f, 2.80f, 3.10f, 3.30f, 3.45f, 3.54f};
    private static final float[] HL_CURVE_X = {
            0.064f, 0.060f, 0.043f, 0.041f, 0.033f, 0.018f, -0.024f, -0.056f, -0.093f, -0.125f, -0.150f, -0.155f};

    private final PgrFxPackage pkg;
    private final long startNanos;
    private Vec3 origin;
    private final float yaw;
    private final float yawRad;

    private final float pitchRad;
    private float[] yawQuat;
    private final int followId;
    private final boolean attachWeapon;
    private final int attachEntityId;

    private final int followEntityId;
    private Vec3 followOffset;

    private final boolean forwardFly;

    private final boolean forwardRigid;

    private float rigidSpinApplied;
    private final Vec3 origin0;

    private final float visualScale;

    private final float durationCap;

    private final boolean screenOnly;

    private boolean hasWeaponMat;

    private final Matrix4f weaponWorldMat = new Matrix4f();

    private float attachNodeScale = 1f;
    private final Vector3f tmpVec = new Vector3f();
    private final float duration;
    private final float lifeTime;
    private final Random rng;

    private final float[][] nodePos;
    private final float[][] nodeRot;
    private final float[][] nodeWorldScale;
    private final float[][] nodeLocalScale;
    private final PgrFxPackage.ClipNode[] clipNodes;

    private final List<EmitterRt> emitters = new ArrayList<>();
    private final List<MeshRt> meshRts = new ArrayList<>();
    private final List<GpuRt> gpuRts = new ArrayList<>();
    private final List<DeadTrail> deadTrails = new ArrayList<>();

    private float simTime;
    private boolean wantDotMode;
    private boolean wantHardDot;

    private static final class Particle {
        float birth;
        float life;
        Vec3 pos;
        Vec3 vel;
        float sizeX, sizeY, sizeZ;
        float rotX, rotY, rotZ;
        float[] startColor;
        float sizeRnd, colorRnd, limitRnd, uvRnd, trailRnd;
        float trailLife;
        boolean trailOn;
        List<TrailPoint> trail;
        float[] spawnDir;
        boolean alignToDir;
    }

    private static final class TrailPoint {
        Vec3 pos;
        float time;
    }

    private static final class DeadTrail {
        List<TrailPoint> points;
        float baseWidth;
        MaterialRt mat;
        PgrFxPackage.Emitter def;
        float[] color;
    }

    private static final class BurstEvt {
        float time;
        int count;
        float prob;
        boolean fired;
    }

    private static final class MaterialRt {
        int srcFactor, dstFactor;
        boolean zwrite;
        int ztest = GL11.GL_LEQUAL;
        boolean cull;
        float brightness = 1f;
        boolean depthFade;
        float depthFadeDistance = 1f;
        float[] tint = {1, 1, 1, 1};
        float brightR = 1f, brightG = 1f, brightB = 1f;
        float customAlpha = 1f;
        boolean useDissolve, useMask, useFlow;
        boolean useSecond;

        float dissThr = -1f;

        float dissThrStatic = 0.5f;
        boolean useMainTex = true;
        boolean useVertexAlpha = true, useVertexRgb = true;
        boolean useRim;
        float[] rimColor = {0, 0, 0, 1};
        float rimRange, rimSharpness, rimInverse, rimUseAdvance;
        float[] mainST = {1, 1, 0, 0};
        float[] mainRot = {1, 0, 0, 1};
        float[] maskST = {1, 1, 0, 0};
        float[] maskRot = {1, 0, 0, 1};
        float[] dissST = {1, 1, 0, 0};
        float[] dissRot = {1, 0, 0, 1};
        float[] flowST = {1, 1, 0, 0};
        float[] flowSpeed = {0, 0, 0, 0};
        float flowIntensity, flowMul = 1f;
        float[] alphaSel = {0, 0, 0, 1};
        float[] remap = {1, 1, 0, 0};
        float dissolveSoftness = 0.5f;
        float[] dissColor = {0, 0, 0, 0};
        String texName = "_white";
        String maskTexName, dissTexName, flowTexName, secondTexName;
        boolean distortion;
        float distortRate = 0.2f, distortX = 0.5f, distortY = 0.5f, heatForce = 1f;
        float[] distortRot = {1, 0, 0, 1};
        float boost = 1f;

        boolean postEnabled;
        float[] addExposure = ZERO_EXPOSURE;
        float[] addGrade = NEUTRAL_GRADE;

        float[] themeTint = {1f, 1f, 1f};

        float hdrCeil = DEFAULT_HDR_CEIL;
    }

    private static final float[] ZERO_EXPOSURE = {0f, 1f, 1f, 1f};
    private static final float[] NEUTRAL_GRADE = {1f, 1f, 0.5f, 0f};
    private static final float DEFAULT_HDR_CEIL = 6f;

    private static final float[] DAWN_YELLOW_TINT = {1.0f, 0.58f, 0.20f};
    private static final float DAWN_YELLOW_HDR_CEIL = 1.6f;

    private static final float[] DAWN_RED_TINT = {1.0f, 0.45f, 0.18f};
    private static final float DAWN_RED_HDR_CEIL = 1.6f;

    private static final class SubRt {
        EmitterRt target;
        int type;
        float prob;
    }

    private static final class EmitterRt {
        PgrFxPackage.Emitter def;
        MaterialRt mat;
        int srcIndex;
        List<SubRt> subs = new ArrayList<>();
        float startDelay;
        float endTime;
        float rateAcc;
        float scrollU, scrollV;
        float[] nodePosR;
        float[] nodeRotR;
        float[] sizeMul;
        float[] triCdf;
        float triTotal;
        List<BurstEvt> burstEvts = new ArrayList<>();
        List<Particle> particles = new ArrayList<>();
    }

    private static final class MeshRt {
        PgrFxPackage.MeshRenderer def;
        PgrFxPackage.Mesh mesh;
        MaterialRt mat;
        float startDelay;
        float endTime;
        PgrFxPackage.ClipNode clip;
        float scrollU, scrollV;
        float[] nodePosR;
        float[] nodeRotR;
        float[] nodeScaleR;
    }

    private static final class GpuRt {
        PgrFxPackage.GpuPlayer def;
        MaterialRt mat;
        float endTime;
        float[] nodePosR;
        float[] nodeRotR;
        float[] nodeScaleR;

        boolean pointCloud;
    }

    public PgrFxInstance(PgrFxPackage pkg, Vec3 origin, float yaw, int followId, long now) {
        this(pkg, origin, yaw, followId, now, 0f);
    }

    public PgrFxInstance(PgrFxPackage pkg, Vec3 origin, float yaw, int followId, long now, float durationCap) {
        this(pkg, origin, yaw, 0f, followId, now, durationCap);
    }

    public PgrFxInstance(PgrFxPackage pkg, Vec3 origin, float yaw, float pitch, int followId, long now,
                         float durationCap) {
        this.pkg = pkg;
        this.startNanos = now;
        this.origin = origin;
        this.yaw = yaw;
        this.yawRad = (float) Math.toRadians(yaw);
        this.pitchRad = (float) Math.toRadians(pitch);

        double halfYaw = (Math.PI - Math.toRadians(yaw)) * 0.5;
        this.yawQuat = new float[]{0, (float) Math.sin(halfYaw), 0, (float) Math.cos(halfYaw)};

        if (followId == FOLLOW_FORWARD && Math.abs(pitch) > 1.0E-3f) {
            double halfPitch = Math.toRadians(-pitch) * 0.5;
            float[] qPitch = {(float) Math.sin(halfPitch), 0f, 0f, (float) Math.cos(halfPitch)};
            this.yawQuat = mul(yawQuat, qPitch);
        }
        this.followId = followId;
        this.attachWeapon = followId < 0;
        this.attachEntityId = followId < 0 ? -followId : 0;
        this.followEntityId = followId >= FOLLOW_ENTITY_BASE && followId < FOLLOW_SCALE_BASE
                ? followId - FOLLOW_ENTITY_BASE : 0;
        this.visualScale = followId >= FOLLOW_SCALE_BASE && followId < FOLLOW_FORWARD
                ? Math.max(0.1f, (followId - FOLLOW_SCALE_BASE) / 100f)
                : followId >= FOLLOW_FORWARD_RIGID_BASE
                ? Math.max(0.2f, Math.min(3f, (followId - FOLLOW_FORWARD_RIGID_BASE) / 100f)) : 1f;
        this.forwardFly = followId == FOLLOW_FORWARD;
        this.forwardRigid = followId == FOLLOW_FORWARD_RIGID || followId >= FOLLOW_FORWARD_RIGID_BASE;
        this.origin0 = origin;
        this.lifeTime = pkg.lifeTime();
        this.durationCap = durationCap;
        this.rng = new Random(now ^ (long) (origin.x * 1000) ^ ((long) yaw << 32) ^ ((long) followId << 16));

        int n = pkg.nodes.size();
        nodePos = new float[n][3];
        nodeRot = new float[n][4];
        nodeWorldScale = new float[n][3];
        nodeLocalScale = new float[n][3];
        clipNodes = new PgrFxPackage.ClipNode[n];
        computeNodes();
        if (pkg.clip != null && pkg.clip.nodes != null) {
            for (PgrFxPackage.ClipNode cn : pkg.clip.nodes) {
                if (cn.node >= 0 && cn.node < n) {
                    clipNodes[cn.node] = cn;
                }
            }
        }

        this.screenOnly = "r2_attack51pingmu".equals(pkg.effectId);
        if (this.screenOnly) {
            this.duration = lifeTime;
            return;
        }

        float dur = lifeTime;

        boolean pureLoop = pkg.duration <= 0f && (pkg.effectSettings == null
                || pkg.effectSettings.stream().allMatch(s -> s.lifeTime <= 0f));
        float loopSpan = pureLoop ? LOOP_ONLY_LIFETIME : Math.max(0.05f, lifeTime);
        EmitterRt[] byIndexOf = new EmitterRt[pkg.emitters.size()];
        for (int ei = 0; ei < pkg.emitters.size(); ei++) {
            PgrFxPackage.Emitter e = pkg.emitters.get(ei);
            if (!e.enabled || e.render == null || e.initial == null) {
                continue;
            }
            MaterialRt mat = resolveMaterial(firstMaterial(e.render));
            if (mat == null) {
                continue;
            }
            if (isPersistentQiliu(e)) {

                PgrFxPackage.MeshRenderer mr = new PgrFxPackage.MeshRenderer();
                mr.node = e.node;
                mr.mesh = e.render.mesh;
                mr.enabled = true;
                MeshRt prt = new MeshRt();
                prt.def = mr;
                prt.mesh = e.render.mesh;
                prt.mat = mat;
                prt.startDelay = 0f;
                prt.endTime = lifeTime;
                prt.clip = null;
                prt.nodePosR = nodePos[e.node];
                prt.nodeRotR = nodeRot[e.node];
                float[] qScale = e.scalingMode == 1 ? nodeLocalScale[e.node] : nodeWorldScale[e.node];
                float qAvg = (Math.abs(qScale[0]) + Math.abs(qScale[1]) + Math.abs(qScale[2])) / 3f;
                float qs0 = e.initial.size != null ? e.initial.size.random(rng) : 1f;
                if (e.initial.size3D) {
                    float qsY = e.initial.sizeY != null ? e.initial.sizeY.random(rng) : qs0;
                    float qsZ = e.initial.sizeZ != null ? e.initial.sizeZ.random(rng) : qs0;
                    prt.nodeScaleR = new float[]{qs0 * qAvg, qsY * qAvg, qsZ * qAvg};
                } else {
                    float qAll = qs0 * qAvg;
                    prt.nodeScaleR = new float[]{qAll, qAll, qAll};
                }
                resolveScrollMesh(prt, e.node);
                meshRts.add(prt);
                continue;
            }
            EmitterRt rt = new EmitterRt();
            rt.def = e;
            rt.mat = mat;
            rt.srcIndex = ei;
            byIndexOf[ei] = rt;
            rt.startDelay = e.startDelay != null ? Math.max(0f, e.startDelay.random(rng)) : 0f;
            rt.nodePosR = nodePos[e.node];
            rt.nodeRotR = nodeRot[e.node];
            float[] sc = e.scalingMode == 1 ? nodeLocalScale[e.node] : nodeWorldScale[e.node];
            rt.sizeMul = new float[]{sc[0], sc[1], sc[2]};
            initShapeMesh(rt);
            resolveScroll(rt, e.node);
            long maxLife = (long) Math.ceil(curveMax(e.initial.life)) + 1;
            rt.endTime = rt.startDelay + (e.looping ? loopSpan : Math.max(0.01f, e.length)) + maxLife;
            if (e.emission != null && e.emission.enabled) {
                if (e.emission.bursts != null) {
                    for (PgrFxPackage.Burst b : e.emission.bursts) {
                        int cycles = Math.max(1, b.cycles);
                        float interval = b.interval > 0.001f ? b.interval : 0f;
                        for (int c = 0; c < cycles; c++) {
                            float t = b.t + c * interval;
                            if (t <= e.length + 0.02f || e.looping) {
                                BurstEvt ev = new BurstEvt();
                                ev.time = t;
                                ev.count = Math.max(1, Math.round(b.count != null ? b.count.random(rng) : 1f));
                                ev.prob = b.prob > 0 ? b.prob : 1f;
                                rt.burstEvts.add(ev);
                            }
                        }
                    }
                }
            }
            emitters.add(rt);
            dur = Math.max(dur, rt.endTime + 0.2f);
        }

        for (EmitterRt rt : emitters) {
            if (rt.def.subEmitters == null || rt.def.subEmitters.subs == null) {
                continue;
            }
            for (PgrFxPackage.SubRef sr : rt.def.subEmitters.subs) {
                if (sr.emitter >= 0 && sr.emitter < byIndexOf.length && byIndexOf[sr.emitter] != null) {
                    SubRt sub = new SubRt();
                    sub.target = byIndexOf[sr.emitter];
                    sub.type = sr.type;
                    sub.prob = sr.prob;
                    rt.subs.add(sub);
                }
            }
        }

        for (PgrFxPackage.MeshRenderer mr : pkg.meshRenderers) {
            if (!mr.enabled || mr.mesh == null || mr.mesh.v == null || mr.mesh.i == null
                    || mr.mesh.i.length < 3 || mr.node < 0 || mr.node >= n) {
                continue;
            }
            if (isDefaultPlaceholderMaterial(mr.mainMaterial())) {
                continue;
            }
            MaterialRt mat = resolveMaterial(mr.mainMaterial());
            if (mat == null || mat.distortion) {
                continue;
            }
            MeshRt rt = new MeshRt();
            rt.def = mr;
            rt.mesh = mr.mesh;
            rt.mat = mat;
            rt.startDelay = 0f;
            rt.endTime = lifeTime;
            rt.clip = clipNodes[mr.node];
            rt.nodePosR = nodePos[mr.node];
            rt.nodeRotR = nodeRot[mr.node];
            rt.nodeScaleR = nodeWorldScale[mr.node];
            resolveScrollMesh(rt, mr.node);
            meshRts.add(rt);
        }

        for (PgrFxPackage.GpuPlayer gp : pkg.gpuPlayers) {
            if (gp.frames == null || gp.frames.isEmpty() || gp.node < 0 || gp.node >= n) {
                continue;
            }
            MaterialRt mat = resolveMaterial(gp.material);
            if (mat == null || mat.distortion) {
                continue;
            }
            if (gp.intensity != null) {
                mat.boost = gp.intensity;
            }
            GpuRt rt = new GpuRt();
            rt.def = gp;
            rt.mat = mat;
            rt.nodePosR = nodePos[gp.node];
            rt.nodeRotR = nodeRot[gp.node];
            rt.nodeScaleR = nodeWorldScale[gp.node];
            rt.pointCloud = isPointCloudFrames(gp.frames);
            if (rt.pointCloud) {

                PgrFxPackage.Material gm = gp.material;
                if (gm != null) {
                    mat.brightR = gm.fl("_R_Intensity", 1f);
                    mat.brightG = gm.fl("_G_Intensity", 1f);
                    mat.brightB = gm.fl("_B_Intensity", 1f);
                    mat.boost *= gm.fl("_ColorIntensity", 1f) * gm.fl("_Intensity", 1f);
                    String mainTex = gm.texName("_MainTex");
                    mat.useMainTex = mainTex != null;
                    mat.texName = mainTex != null ? mainTex.toLowerCase(Locale.ROOT) : "_white";
                    mat.alphaSel = new float[]{0f, 0f, 0f, 1f};
                    mat.tint = new float[]{1f, 1f, 1f, 1f};
                    mat.useDissolve = false;
                    mat.useMask = false;
                    mat.useFlow = false;
                    mat.useRim = false;
                    mat.useVertexAlpha = true;
                    mat.useVertexRgb = true;
                }
                if (!mat.useMainTex) {

                    mat.srcFactor = GlStateManager.SourceFactor.ONE.value;
                    mat.dstFactor = GlStateManager.DestFactor.ZERO.value;
                    mat.zwrite = false;
                    mat.ztest = GL11.GL_LEQUAL;
                    mat.cull = false;
                }

            }
            float fps = gp.fps > 1f ? gp.fps : 60f;
            float lastF = gp.frames.get(gp.frames.size() - 1).f;
            rt.endTime = gp.delay + Math.max(0.05f, lastF / fps) + 0.05f;
            gpuRts.add(rt);
            dur = Math.max(dur, rt.endTime + 0.1f);
        }
        for (PgrFxPackage.RadialBlur rb : pkg.radialBlurs) {
            dur = Math.max(dur, rb.delay + rb.duration);
        }
        for (PgrFxPackage.SceneColor sc : pkg.sceneColors) {
            dur = Math.max(dur, sc.delay + sc.duration);
        }

        this.duration = durationCap > 0f ? Math.min(dur, Math.max(0.05f, durationCap - 0.5f)) : dur;
    }

    private static PgrFxPackage.Material firstMaterial(PgrFxPackage.Render render) {
        if (render == null || render.materials == null) {
            return null;
        }
        for (PgrFxPackage.Material m : render.materials) {
            if (m != null) {
                return m;
            }
        }
        return null;
    }

    private static boolean isDefaultPlaceholderMaterial(PgrFxPackage.Material m) {
        if (m == null) {
            return true;
        }
        String nm = m.name != null ? m.name.toLowerCase(Locale.ROOT) : "";
        if (!nm.contains("defaultmaterial")) {
            return false;
        }
        boolean noTex = m.textures == null || m.textures.isEmpty();
        List<String> kws = m.state != null ? m.state.keywords : null;
        return noTex && (kws == null || kws.isEmpty());
    }

    private static boolean isPersistentQiliu(PgrFxPackage.Emitter e) {
        return e != null && "qiliu".equalsIgnoreCase(e.name) && e.render != null && e.render.mode == 4
                && e.render.mesh != null && e.render.mesh.v != null && e.render.mesh.i != null
                && e.render.mesh.i.length >= 3 && e.node >= 0;
    }

    private static boolean isPointCloudFrames(List<PgrFxPackage.GpuFrame> frames) {
        if (frames == null) {
            return false;
        }
        for (PgrFxPackage.GpuFrame fr : frames) {
            if (fr == null || fr.mesh == null || fr.mesh.v == null) {
                continue;
            }
            float[] v = fr.mesh.v;
            int quads = v.length / 12;
            if (quads <= 0) {
                continue;
            }
            int checked = Math.min(quads, 8);
            int deg = 0;
            for (int q = 0; q < checked; q++) {
                int o = q * 12;
                boolean same = true;
                for (int k = 1; k < 4; k++) {
                    if (Math.abs(v[o + k * 3] - v[o]) > 1.0E-5f
                            || Math.abs(v[o + k * 3 + 1] - v[o + 1]) > 1.0E-5f
                            || Math.abs(v[o + k * 3 + 2] - v[o + 2]) > 1.0E-5f) {
                        same = false;
                        break;
                    }
                }
                if (same) {
                    deg++;
                }
            }
            return deg >= checked - 1;
        }
        return false;
    }

    private void initShapeMesh(EmitterRt rt) {
        PgrFxPackage.Shape sh = rt.def.shape;
        if (sh == null || !sh.enabled || (sh.type != 6 && sh.type != 13) || sh.mesh == null
                || sh.mesh.v == null || sh.mesh.i == null || sh.mesh.i.length < 3) {
            return;
        }
        PgrFxPackage.Mesh m = sh.mesh;
        int tris = m.i.length / 3;
        float[] cdf = new float[tris];
        float total = 0f;
        for (int t = 0; t < tris; t++) {
            int i0 = m.i[t * 3], i1 = m.i[t * 3 + 1], i2 = m.i[t * 3 + 2];
            if (i0 * 3 + 2 >= m.v.length || i1 * 3 + 2 >= m.v.length || i2 * 3 + 2 >= m.v.length) {
                cdf[t] = total;
                continue;
            }
            float ax = m.v[i1 * 3] - m.v[i0 * 3], ay = m.v[i1 * 3 + 1] - m.v[i0 * 3 + 1], az = m.v[i1 * 3 + 2] - m.v[i0 * 3 + 2];
            float bx = m.v[i2 * 3] - m.v[i0 * 3], by = m.v[i2 * 3 + 1] - m.v[i0 * 3 + 1], bz = m.v[i2 * 3 + 2] - m.v[i0 * 3 + 2];
            float cx = ay * bz - az * by, cy = az * bx - ax * bz, cz = ax * by - ay * bx;
            total += 0.5f * (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
            cdf[t] = total;
        }
        rt.triCdf = cdf;
        rt.triTotal = total;
    }

    private void computeNodes() {
        int n = pkg.nodes.size();

        for (int i = 0; i < n; i++) {
            PgrFxPackage.Node nd = pkg.nodes.get(i);
            PgrFxPackage.Vec3 p = nd.pos != null ? nd.pos : zero();
            PgrFxPackage.Quat q = nd.rot != null ? nd.rot : new PgrFxPackage.Quat();
            PgrFxPackage.Vec3 s = nd.scale != null ? nd.scale : unit();
            float lx = p.x, ly = p.y, lz = -p.z;
            float[] lr = {-q.x, -q.y, q.z, q.w};
            float[] ls = {s.x, s.y, s.z};
            nodeLocalScale[i] = ls;
            Integer parent = nd.parent;
            if (parent == null || parent < 0 || parent >= n || parent == i) {
                nodePos[i] = new float[]{lx, ly, lz};
                nodeRot[i] = lr;
                nodeWorldScale[i] = new float[]{ls[0], ls[1], ls[2]};
            } else {
                float[] ps = nodeWorldScale[parent];
                float[] ppos = nodePos[parent];
                float[] prot = nodeRot[parent];
                float[] rotated = rotate(prot, new float[]{lx * ps[0], ly * ps[1], lz * ps[2]});
                nodePos[i] = new float[]{ppos[0] + rotated[0], ppos[1] + rotated[1], ppos[2] + rotated[2]};
                nodeRot[i] = mul(prot, lr);
                nodeWorldScale[i] = new float[]{ps[0] * ls[0], ps[1] * ls[1], ps[2] * ls[2]};
            }
        }
        if (visualScale != 1f) {
            for (int i = 0; i < n; i++) {
                nodePos[i][0] *= visualScale;
                nodePos[i][1] *= visualScale;
                nodePos[i][2] *= visualScale;
            }
        }
    }

    private static PgrFxPackage.Vec3 zero() {
        return new PgrFxPackage.Vec3();
    }

    private static PgrFxPackage.Vec3 unit() {
        PgrFxPackage.Vec3 v = new PgrFxPackage.Vec3();
        v.x = v.y = v.z = 1;
        return v;
    }

    private MaterialRt resolveMaterial(PgrFxPackage.Material m) {
        if (m == null) {
            return null;
        }
        MaterialRt rt = new MaterialRt();
        PgrFxPackage.MaterialState st = m.state;
        String matName = m.name != null ? m.name.toLowerCase(Locale.ROOT) : "";
        String main = m.texName("_MainTex");
        boolean noiseOnly = m.texName("_NoiseTex") != null && (m.texName("_MaskTex") != null
                || (m.state != null && m.state.keywords != null && m.state.keywords.contains("MASK")));
        if (main == null && (matName.startsWith("normal") || matName.startsWith("distort")
                || matName.startsWith("niuqu") || noiseOnly)) {
            rt.distortion = true;
            String noise = m.texName("_NoiseTex");
            rt.texName = noise != null ? noise.toLowerCase(Locale.ROOT) : "_white";
            rt.mainST = texST(m, "_NoiseTex");
            rt.distortRate = m.fl("_DistortionRate", 0.2f);
            rt.distortX = m.fl("_DistortionX", 0.5f);
            rt.distortY = m.fl("_DistortionY", 0.5f);
            rt.heatForce = m.fl("_HeatForce", 1f);
            rt.distortRot = m.col("_NoiseRotationParams", new float[]{1, 0, 0, 1});
            return rt;
        }
        rt.srcFactor = st != null && st.src != null
                ? blendFactor(Math.round(st.src), true)
                : GlStateManager.SourceFactor.SRC_ALPHA.value;
        rt.dstFactor = st != null && st.dst != null
                ? blendFactor(Math.round(st.dst), false)
                : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA.value;
        rt.zwrite = st != null && st.zwrite != null && st.zwrite > 0.5f;
        rt.ztest = st != null && st.ztest != null ? unityZTest(Math.round(st.ztest)) : GL11.GL_LEQUAL;
        rt.cull = st != null && st.cull != null && Math.round(st.cull) != 0;
        rt.brightness = Math.max(0f, m.fl("_EffectBrightness", 1f));
        rt.brightR = m.fl("_EffectBrightnessR", 1f);
        rt.brightG = m.fl("_EffectBrightnessG", 1f);
        rt.brightB = m.fl("_EffectBrightnessB", 1f);

        if (m.fl("_AdditionalExposureSwitchLocal", 0f) > 0.5f) {
            rt.postEnabled = true;
            float exp = Math.max(0.05f, m.fl("_AdditionalExposure", 1f));
            rt.addExposure = new float[]{
                    (float) Math.pow(exp, 0.25f),
                    Math.max(0f, m.fl("_AdditionalExposureR", 1f)),
                    Math.max(0f, m.fl("_AdditionalExposureG", 1f)),
                    Math.max(0f, m.fl("_AdditionalExposureB", 1f))};
            if (m.fl("_AdditionalExposureColorCorrectLocal", 0f) > 0.5f) {
                rt.addGrade = new float[]{
                        Math.max(0f, m.fl("_AdditionalExposureSaturation", 1f)),
                        Math.max(0f, m.fl("_AdditionalExposureContrast", 1f)),
                        m.fl("_AdditionalExposureContrastPivot", 0.5f),
                        1f};
            }
        }

        if (pkg.effectId != null && pkg.effectId.startsWith("r2_attack3")) {
            rt.themeTint = DAWN_YELLOW_TINT;
            rt.hdrCeil = DAWN_YELLOW_HDR_CEIL;
        } else if (pkg.effectId != null && pkg.effectId.startsWith("r2_attack1")) {
            rt.themeTint = DAWN_RED_TINT;
            rt.hdrCeil = DAWN_RED_HDR_CEIL;
        }
        rt.customAlpha = m.fl("_CustomAlpha", 1f);
        rt.depthFade = st != null && st.depthFade != null && st.depthFade > 0.5f;
        rt.depthFadeDistance = Math.max(0.01f, m.fl("_SoftParticleFadeDistance",
                st != null && st.depthFadeDistance != null ? st.depthFadeDistance : 1f));
        rt.dissolveSoftness = m.fl("_DissolutionSoftness", 0.5f);
        rt.dissThrStatic = m.fl("_DissolutionThreshold", 0.5f);

        float[] tc = m.col("_TintColor", new float[]{1, 1, 1, 1});
        float[] mc = m.col("_MainTexColor", new float[]{1, 1, 1, 1});
        rt.tint = new float[]{tc[0] * mc[0], tc[1] * mc[1], tc[2] * mc[2], tc[3] * mc[3]};
        rt.alphaSel = m.col("_MainTexAlphaSelectorParams", new float[]{0, 0, 0, 1});
        rt.remap = m.col("_MainTexRemap", new float[]{1, 1, 0, 0});
        rt.dissColor = m.col("_DissolutionColor", new float[]{0, 0, 0, 0});
        rt.rimColor = m.col("_RimColor", new float[]{0, 0, 0, 1});
        rt.rimRange = m.fl("_RimRange", 0f);
        rt.rimSharpness = m.fl("_RimSharpness", 0f);
        rt.rimInverse = m.fl("_RimInverse", 0f);
        rt.rimUseAdvance = m.fl("_RimUseAdvance", 0f);
        rt.mainRot = m.col("_MainRotationParams", new float[]{1, 0, 0, 1});
        rt.maskRot = m.col("_MaskRotationParams", new float[]{1, 0, 0, 1});
        rt.dissRot = m.col("_DissolutionRotationParams", new float[]{1, 0, 0, 1});
        rt.mainST = texST(m, "_MainTex");
        rt.maskST = texST(m, "_MaskTex");
        rt.dissST = texST(m, "_DissolutionTex");
        rt.flowST = texST(m, "_FlowTex");
        rt.flowSpeed = m.col("_FlowSpeed", new float[]{0, 0, 0, 0});
        rt.flowIntensity = m.fl("_FlowIntensity", 0f);
        rt.flowMul = m.fl("IF_MainTexFlowMap", 0f) * m.col("_FlowIntensityToMultiMap", new float[]{1, 1, 1, 1})[0];

        List<String> kws = st != null ? st.keywords : null;
        boolean hasKw = kws != null && !kws.isEmpty();
        if (hasKw) {
            rt.useDissolve = kws.contains("_DISSOLUTION") && m.texName("_DissolutionTex") != null;
            rt.useMask = (kws.contains("_MASKUV0") || kws.contains("_MASKUV1")) && m.texName("_MaskTex") != null;
            rt.useFlow = kws.contains("_FLOWMAP") && m.texName("_FlowTex") != null;
            rt.useSecond = kws.contains("_SECOND_TEX") && m.texName("_SecondTex") != null;
            rt.useMainTex = !kws.contains("_MAINTEX_DISABLE") && main != null;
            rt.useVertexAlpha = !kws.contains("_VERTEX_ALPHA_OFF");
            rt.useVertexRgb = !kws.contains("_VERTEX_RGB_OFF");
            rt.useRim = kws.contains("_RIM_LERP") || kws.contains("_RIM_MASK") || kws.contains("_RIM_LERP_WITH_ALPHA");
        } else {
            rt.useMainTex = main != null;
        }
        rt.texName = main != null ? main.toLowerCase(Locale.ROOT) : "_white";
        if (rt.useMask) {
            rt.maskTexName = m.texName("_MaskTex").toLowerCase(Locale.ROOT);
        }
        if (rt.useDissolve) {
            rt.dissTexName = m.texName("_DissolutionTex").toLowerCase(Locale.ROOT);
        }
        if (rt.useFlow) {
            rt.flowTexName = m.texName("_FlowTex").toLowerCase(Locale.ROOT);
        }
        if (rt.useSecond) {
            rt.secondTexName = m.texName("_SecondTex").toLowerCase(Locale.ROOT);
        }
        return rt;
    }

    private static float[] texST(PgrFxPackage.Material m, String slot) {
        PgrFxPackage.TextureInfo t = m.tex(slot);
        if (t == null) {
            return new float[]{1, 1, 0, 0};
        }
        float sx = t.scale != null && t.scale.length >= 2 ? t.scale[0] : 1f;
        float sy = t.scale != null && t.scale.length >= 2 ? t.scale[1] : 1f;
        float ox = t.offset != null && t.offset.length >= 2 ? t.offset[0] : 0f;
        float oy = t.offset != null && t.offset.length >= 2 ? t.offset[1] : 0f;
        return new float[]{sx, sy, ox, oy};
    }

    private void resolveScroll(EmitterRt rt, int node) {
        PgrFxPackage.Scroller sc = findScroller(node, "_MainTex");
        if (sc != null && sc.speed != null && sc.speed.length >= 2) {
            rt.scrollU = sc.speed[0];
            rt.scrollV = sc.speed[1];
        }
    }

    private void resolveScrollMesh(MeshRt rt, int node) {
        PgrFxPackage.Scroller sc = findScroller(node, "_MainTex");
        if (sc != null && sc.speed != null && sc.speed.length >= 2) {
            rt.scrollU = sc.speed[0];
            rt.scrollV = sc.speed[1];
        }
        if (forwardRigid) {

            if (rt.scrollU != 0f || rt.scrollV != 0f) {
                rt.scrollU *= 2.6f;
                rt.scrollV *= 2.6f;
            } else {
                rt.scrollU = 1.7f;
            }
        }
    }

    private PgrFxPackage.Scroller findScroller(int node, String slot) {
        if (pkg.uvControllers == null) {
            return null;
        }
        int cur = node;
        int guard = 0;
        while (cur >= 0 && cur < pkg.nodes.size() && guard++ < 64) {
            for (PgrFxPackage.UvController uc : pkg.uvControllers) {
                if (uc.node == cur && uc.scrollers != null) {
                    for (PgrFxPackage.Scroller sc : uc.scrollers) {
                        if (slot.equals(sc.textureName)) {
                            return sc;
                        }
                    }
                }
            }
            Integer p = pkg.nodes.get(cur).parent;
            cur = p != null ? p : -1;
        }
        return null;
    }

    private static int unityZTest(int fn) {
        return switch (fn) {
            case 0 -> GL11.GL_ALWAYS;
            case 1 -> GL11.GL_NEVER;
            case 2 -> GL11.GL_LESS;
            case 3 -> GL11.GL_EQUAL;
            case 4 -> GL11.GL_LEQUAL;
            case 5 -> GL11.GL_GREATER;
            case 6 -> GL11.GL_NOTEQUAL;
            case 7 -> GL11.GL_GEQUAL;
            default -> GL11.GL_ALWAYS;
        };
    }

    private static int blendFactor(int mode, boolean src) {
        return switch (mode) {
            case 0 -> GlStateManager.SourceFactor.ZERO.value;
            case 1 -> GlStateManager.SourceFactor.ONE.value;
            case 2 -> src ? GlStateManager.SourceFactor.DST_COLOR.value : GlStateManager.DestFactor.DST_COLOR.value;
            case 3 -> src ? GlStateManager.SourceFactor.SRC_COLOR.value : GlStateManager.DestFactor.SRC_COLOR.value;
            case 4 -> src ? GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR.value
                    : GlStateManager.DestFactor.ONE_MINUS_DST_COLOR.value;
            case 5 -> GlStateManager.SourceFactor.SRC_ALPHA.value;
            case 6 -> src ? GlStateManager.SourceFactor.ONE_MINUS_SRC_COLOR.value
                    : GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR.value;
            case 7 -> src ? GlStateManager.SourceFactor.DST_ALPHA.value : GlStateManager.DestFactor.DST_ALPHA.value;
            case 8 -> src ? GlStateManager.SourceFactor.ONE_MINUS_DST_ALPHA.value
                    : GlStateManager.DestFactor.ONE_MINUS_DST_ALPHA.value;
            case 10 -> src ? GlStateManager.SourceFactor.ONE_MINUS_SRC_ALPHA.value
                    : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA.value;
            default -> src ? GlStateManager.SourceFactor.SRC_ALPHA.value
                    : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA.value;
        };
    }

    private static float curveMax(PgrFxPackage.Curve c) {
        if (c == null) {
            return 1f;
        }
        if (c.mode == 1 && c.keys != null && !c.keys.isEmpty()) {
            float m = 0;
            for (float[] k : c.keys) {
                m = Math.max(m, k[1]);
            }
            return m;
        }
        if (c.mode == 3) {
            return c.max != null ? c.max : (c.min != null ? c.min : 1f);
        }
        if (c.mode == 2 && c.keys != null && !c.keys.isEmpty()) {
            float m = 0;
            for (float[] k : c.keys) {
                m = Math.max(m, k[1]);
            }
            return m;
        }
        return c.value != null ? c.value : 1f;
    }

    private void stepTo(float targetTime) {
        int guard = 0;
        while (simTime + 1e-5f < targetTime && guard++ < 600) {
            float dt = Math.min(STEP, targetTime - simTime);
            step(dt);
        }
    }

    private void step(float dt) {
        float t0 = simTime;
        float t1 = simTime + dt;
        for (EmitterRt er : emitters) {
            float prevLt = t0 - er.startDelay;
            float lt = t1 - er.startDelay;
            if (lt < 0f) {
                continue;
            }
            PgrFxPackage.Emitter e = er.def;
            if (e.emission == null || !e.emission.enabled) {
                continue;
            }

            for (BurstEvt be : er.burstEvts) {
                if (!be.fired && be.time <= lt + 0.0001f) {
                    be.fired = true;
                    float birth = er.startDelay + be.time;
                    for (int k = 0; k < be.count; k++) {
                        if (er.particles.size() >= Math.max(1, e.maxParticles)) {
                            break;
                        }
                        if (be.prob < 1f && rng.nextFloat() > be.prob) {
                            continue;
                        }
                        spawn(er, birth + 0.0001f * k);
                    }
                }
            }
            boolean canEmit = e.looping || lt <= e.length + 0.0001f;
            if (canEmit) {
                if (lt > 0f && (e.looping || lt <= e.length)) {
                    float norm = e.length > 0.0001f ? Math.min(1f, Math.max(0f, lt / e.length)) : 0f;
                    float rate = e.emission.rate != null ? Math.max(0f, e.emission.rate.at(norm)) : 0f;
                    er.rateAcc += rate * dt;
                    int spawnCap = 64;
                    while (er.rateAcc >= 1f && spawnCap-- > 0) {
                        er.rateAcc -= 1f;
                        if (er.particles.size() >= Math.max(1, e.maxParticles)) {
                            er.rateAcc = 0f;
                            break;
                        }
                        spawn(er, t1);
                    }
                }
            }
        }
        for (EmitterRt er : emitters) {
            if (er.particles.isEmpty()) {
                continue;
            }
            PgrFxPackage.Emitter e = er.def;
            Iterator<Particle> it = er.particles.iterator();
            while (it.hasNext()) {
                Particle p = it.next();
                float age = t1 - p.birth;
                if (age <= 0f) {
                    continue;
                }
                if (age >= p.life) {
                    if (p.trailOn && p.trail != null && p.trail.size() >= 2 && e.trail != null && !e.trail.dieWithParticles) {
                        DeadTrail dtl = new DeadTrail();
                        dtl.points = p.trail;
                        dtl.baseWidth = p.sizeX;
                        dtl.mat = er.mat;
                        dtl.def = e;
                        dtl.color = p.startColor;
                        deadTrails.add(dtl);
                    }
                    triggerSubs(er, 2, p.pos, t1);
                    it.remove();
                    continue;
                }
                advanceParticle(er, p, Math.max(0f, t0 - p.birth), age, dt);
            }
        }

        Iterator<DeadTrail> dit = deadTrails.iterator();
        while (dit.hasNext()) {
            DeadTrail dtl = dit.next();
            float life = dtl.points.isEmpty() ? 0f : trailLifeOf(dtl);
            if (dtl.points.isEmpty() || t1 - dtl.points.get(dtl.points.size() - 1).time > life) {
                dit.remove();
            }
        }
        simTime = t1;
    }

    private float trailLifeOf(DeadTrail dtl) {
        PgrFxPackage.Trail tr = dtl.def.trail;
        if (tr == null || tr.lifetime == null) {
            return 0.2f;
        }
        float v = tr.lifetime.at(0f);
        return v > 0.01f ? v : 0.2f;
    }

    private void advanceParticle(EmitterRt er, Particle p, float age0, float age1, float dt) {
        PgrFxPackage.Emitter e = er.def;
        float life = p.life;
        float n1 = Math.min(1f, age1 / life);
        float nm = Math.min(1f, (age0 + age1) * 0.5f / life);
        Vec3 pos = p.pos;
        Vec3 vel = p.vel;

        double ax = 0, ay = 0, az = 0;
        if (e.initial != null && e.initial.gravity != null) {
            float g = e.initial.gravity.at(nm, p.limitRnd);
            ay += GRAVITY * g;
        }
        if (e.forceOverLifetime != null && e.forceOverLifetime.enabled) {
            float fx = e.forceOverLifetime.x != null ? e.forceOverLifetime.x.at(nm, p.sizeRnd) : 0f;
            float fy = e.forceOverLifetime.y != null ? e.forceOverLifetime.y.at(nm, p.sizeRnd) : 0f;
            float fz = e.forceOverLifetime.z != null ? e.forceOverLifetime.z.at(nm, p.sizeRnd) : 0f;
            if (!e.forceOverLifetime.inWorldSpace) {
                float[] f = mul(yawQuat, er.nodeRotR);
                float[] r = rotate(f, new float[]{fx, fy, -fz});
                fx = r[0];
                fy = r[1];
                fz = r[2];
            }
            ax += fx;
            ay += fy;
            az += fz;
        }
        double vx = vel.x + ax * dt;
        double vy = vel.y + ay * dt;
        double vz = vel.z + az * dt;

        if (e.velocityOverLifetime != null && e.velocityOverLifetime.enabled) {
            PgrFxPackage.VelocityOver vy2 = e.velocityOverLifetime;
            float ox = vy2.x != null ? vy2.x.at(nm, p.sizeRnd) : 0f;
            float oy = vy2.y != null ? vy2.y.at(nm, p.sizeRnd) : 0f;
            float oz = vy2.z != null ? vy2.z.at(nm, p.sizeRnd) : 0f;
            if (!vy2.inWorldSpace) {

                float[] r = rotate(mul(yawQuat, er.nodeRotR), new float[]{ox, oy, -oz});
                ox = r[0];
                oy = r[1];
                oz = r[2];
            }
            vx += ox * dt;
            vy += oy * dt;
            vz += oz * dt;
            float radial = vy2.radial != null ? vy2.radial.at(nm, p.sizeRnd) : 0f;
            if (Math.abs(radial) > 1e-4f) {
                double dx = pos.x - origin.x;
                double dz = pos.z - origin.z;
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len > 1e-4) {
                    vx += radial * dx / len * dt;
                    vz += radial * dz / len * dt;
                }
            }
        }
        if (e.noise != null && e.noise.enabled) {
            PgrFxPackage.Noise nz = e.noise;
            float freq = nz.frequency != null ? nz.frequency : 1f;
            float strength = nz.strength != null ? nz.strength.at(n1, p.sizeRnd) : 0f;
            float sY = nz.separateAxes && nz.strengthY != null ? nz.strengthY.at(n1, p.sizeRnd) : strength;
            float sZ = nz.separateAxes && nz.strengthZ != null ? nz.strengthZ.at(n1, p.sizeRnd) : strength;
            float scroll = nz.scrollSpeed != null ? nz.scrollSpeed.at(n1, p.sizeRnd) : 0f;
            float t = age1 * scroll;
            double seed = p.colorRnd * 97.0;
            double nx = noise3((pos.x + seed) * freq + t, (pos.y + seed) * freq, (pos.z + seed) * freq) * 2.0 - 1.0;
            double ny = noise3((pos.x + seed) * freq, (pos.y + seed) * freq + t, (pos.z + seed) * freq) * 2.0 - 1.0;
            double nz2 = noise3((pos.x + seed) * freq, (pos.y + seed) * freq, (pos.z + seed) * freq + t) * 2.0 - 1.0;
            vx += nx * strength * dt;
            vy += ny * sY * dt;
            vz += nz2 * sZ * dt;
        }
        if (e.limitVelocityOverLifetime != null && e.limitVelocityOverLifetime.enabled) {
            PgrFxPackage.LimitVelocity lv = e.limitVelocityOverLifetime;
            float limit = lv.magnitude != null ? lv.magnitude.at(n1, p.limitRnd) : Float.MAX_VALUE;
            if (lv.separateAxis) {
                float lx = lv.x != null ? Math.abs(lv.x.at(n1, p.limitRnd)) : limit;
                float ly = lv.y != null ? Math.abs(lv.y.at(n1, p.limitRnd)) : limit;
                float lz = lv.z != null ? Math.abs(lv.z.at(n1, p.limitRnd)) : limit;
                vx = clampSpeed(vx, lx, lv.dampen, dt);
                vy = clampSpeed(vy, ly, lv.dampen, dt);
                vz = clampSpeed(vz, lz, lv.dampen, dt);
            } else if (limit < Float.MAX_VALUE && limit >= 0f) {
                double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
                if (speed > limit && speed > 1e-6) {
                    float dampen = lv.dampen != null ? lv.dampen : 0f;

                    double k = Math.min(1.0, Math.max(0.0, dampen));
                    double target = limit;
                    double ns = speed + (target - speed) * k;
                    double mul = ns / speed;
                    vx *= mul;
                    vy *= mul;
                    vz *= mul;
                }
                if (lv.drag != null) {
                    float drag = lv.drag.at(n1, p.limitRnd);
                    if (drag > 1e-5f) {
                        double f = Math.max(0.0, 1.0 - drag * dt);
                        vx *= f;
                        vy *= f;
                        vz *= f;
                    }
                }
            }
        }
        pos = new Vec3(pos.x + vx * dt, pos.y + vy * dt, pos.z + vz * dt);
        vel = new Vec3(vx, vy, vz);

        if (e.collision != null && e.collision.enabled && pos.y < origin.y && vel.y < 0) {
            float bounce = e.collision.bounce != null ? e.collision.bounce.at(n1, p.limitRnd) : 0.5f;
            float dampen = e.collision.dampen != null ? e.collision.dampen.at(n1, p.limitRnd) : 0.2f;
            float loss = e.collision.energyLoss != null ? e.collision.energyLoss.at(n1, p.limitRnd) : 0f;
            pos = new Vec3(pos.x, origin.y, pos.z);
            double keep = Math.max(0.0, 1.0 - Math.max(0f, dampen) - Math.max(0f, loss));
            double ny = -vel.y * Math.max(0f, bounce) * keep;
            vel = new Vec3(vel.x * keep, ny, vel.z * keep);
            triggerSubs(er, 1, pos, simTime + dt);
        }

        if (e.rotationOverLifetime != null && e.rotationOverLifetime.enabled) {
            PgrFxPackage.RotOver ro = e.rotationOverLifetime;
            float wx = ro.x != null ? ro.x.at(n1, p.sizeRnd) : 0f;
            float wy = ro.y != null ? ro.y.at(n1, p.sizeRnd) : 0f;
            float wz = ro.z != null ? ro.z.at(n1, p.sizeRnd) : 0f;
            if (ro.separateAxes) {
                p.rotX += wx * dt;
                p.rotY += wy * dt;
                p.rotZ += wz * dt;
            } else {
                p.rotZ += wz * dt;
            }
        }

        if (e.trail != null && e.trail.enabled && p.trailOn) {
            if (p.trail == null) {
                p.trail = new ArrayList<>();
            }
            float minDist = Math.max(0f, e.trail.minVertexDistance);
            if (p.trail.isEmpty() || p.trail.get(p.trail.size() - 1).pos.distanceTo(pos) >= minDist) {
                TrailPoint tp = new TrailPoint();
                tp.pos = pos;
                tp.time = age1;
                p.trail.add(tp);
            }
            long lifeFloor = (long) ((age1 - p.trailLife) * 1000000L);
            while (!p.trail.isEmpty() && p.trail.get(0).time * 1000000L < lifeFloor) {
                p.trail.remove(0);
            }
        }
        p.pos = pos;
        p.vel = vel;
    }

    private static double noise3(double x, double y, double z) {
        long xi = (long) Math.floor(x), yi = (long) Math.floor(y), zi = (long) Math.floor(z);
        double fx = x - xi, fy = y - yi, fz = z - zi;
        double u = fx * fx * fx * (fx * (fx * 6 - 15) + 10);
        double v = fy * fy * fy * (fy * (fy * 6 - 15) + 10);
        double w = fz * fz * fz * (fz * (fz * 6 - 15) + 10);
        double c000 = hash3(xi, yi, zi), c100 = hash3(xi + 1, yi, zi);
        double c010 = hash3(xi, yi + 1, zi), c110 = hash3(xi + 1, yi + 1, zi);
        double c001 = hash3(xi, yi, zi + 1), c101 = hash3(xi + 1, yi, zi + 1);
        double c011 = hash3(xi, yi + 1, zi + 1), c111 = hash3(xi + 1, yi + 1, zi + 1);
        double x00 = c000 + (c100 - c000) * u, x10 = c010 + (c110 - c010) * u;
        double x01 = c001 + (c101 - c001) * u, x11 = c011 + (c111 - c011) * u;
        double y0 = x00 + (x10 - x00) * v, y1 = x01 + (x11 - x01) * v;
        return y0 + (y1 - y0) * w;
    }

    private static double hash3(long x, long y, long z) {
        long h = x * 374761393L + y * 668265263L + z * 2147483647L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= (h >>> 16);
        return (h & 0xFFFFFFL) / (double) 0xFFFFFFL;
    }

    private static double clampSpeed(double v, float limit, Float dampen, float dt) {
        double a = Math.abs(v);
        if (a <= limit || a < 1e-6) {
            return v;
        }
        float d = dampen != null ? dampen : 0f;
        double k = Math.min(1.0, Math.max(0.0, d));
        double na = a + (limit - a) * k;
        return Math.signum(v) * na;
    }

    private void spawn(EmitterRt er, float birth) {
        PgrFxPackage.Emitter e = er.def;
        PgrFxPackage.Initial ini = e.initial;
        Particle p = new Particle();
        p.birth = birth;
        p.life = Math.max(0.02f, ini.life != null ? ini.life.random(rng) : 1f);
        p.sizeRnd = rng.nextFloat();
        p.colorRnd = rng.nextFloat();
        p.limitRnd = rng.nextFloat();
        p.uvRnd = rng.nextFloat();
        p.trailRnd = rng.nextFloat();

        float[] shape = sampleShape(er);

        float[] localDir = {shape[3], shape[4], -shape[5]};
        float[] localPos = {shape[0] * visualScale, shape[1] * visualScale, -shape[2] * visualScale};
        float[] sm = er.sizeMul;
        float[] nodeScale = e.scalingMode == 1 ? nodeLocalScale[e.node] : nodeWorldScale[e.node];
        boolean weaponSpace = attachWeapon && hasWeaponMat;
        float[] rotatedOff = rotate(er.nodeRotR, new float[]{
                localPos[0] * sm[0], localPos[1] * sm[1], localPos[2] * sm[2]});
        float[] rootOff = {
                er.nodePosR[0] + rotatedOff[0], er.nodePosR[1] + rotatedOff[1], er.nodePosR[2] + rotatedOff[2]};
        float[] worldOff;
        float[] dirWorld;
        if (weaponSpace) {

            worldOff = rotate(yawQuat, rootOff);
            worldOff[0] *= attachNodeScale;
            worldOff[1] *= attachNodeScale;
            worldOff[2] *= attachNodeScale;
            dirWorld = rotate(mul(yawQuat, er.nodeRotR), localDir);
        } else {
            worldOff = rotateY(rootOff);

            dirWorld = rotateY(rotate(er.nodeRotR, localDir));
        }
        p.pos = new Vec3(origin.x + worldOff[0], origin.y + worldOff[1], origin.z + worldOff[2]);

        p.spawnDir = dirWorld.clone();
        p.alignToDir = e.shape != null && e.shape.enabled && e.shape.alignToDirection
                && (e.shape.type == 6 || e.shape.type == 13);
        float speed = (ini.speed != null ? ini.speed.random(rng) : 0f) * visualScale;
        p.vel = new Vec3(dirWorld[0] * speed, dirWorld[1] * speed, dirWorld[2] * speed);

        float size = (ini.size != null ? ini.size.random(rng) : 1f) * visualScale;
        float sizeMulAvg = (Math.abs(nodeScale[0]) + Math.abs(nodeScale[1]) + Math.abs(nodeScale[2])) / 3f;
        if (weaponSpace) {
            sizeMulAvg *= attachNodeScale;
        }
        if (ini.size3D) {
            p.sizeX = size * sizeMulAvg;
            p.sizeY = (ini.sizeY != null ? ini.sizeY.random(rng) : size) * sizeMulAvg;
            p.sizeZ = (ini.sizeZ != null ? ini.sizeZ.random(rng) : size) * sizeMulAvg;
        } else {
            p.sizeX = p.sizeY = p.sizeZ = Math.max(0f, size * sizeMulAvg);
        }
        p.startColor = ini.color != null ? ini.color.randomColor(rng) : new float[]{1, 1, 1, 1};
        p.rotX = ini.rotation3D && ini.rotationX != null ? ini.rotationX.random(rng) : 0f;
        p.rotY = ini.rotation3D && ini.rotationY != null ? ini.rotationY.random(rng) : 0f;
        p.rotZ = ini.rotation != null ? ini.rotation.random(rng) : 0f;
        if (ini.randomizeRotationDirection != null && ini.randomizeRotationDirection > 0.01f
                && rng.nextFloat() < Math.min(1f, ini.randomizeRotationDirection)) {
            p.rotZ = -p.rotZ;
        }
        if (e.trail != null && e.trail.enabled && rng.nextFloat() <= Math.max(0f, Math.min(1f, e.trail.ratio))) {
            p.trailOn = true;
            p.trail = new ArrayList<>();
            p.trailLife = e.trail.lifetime != null ? Math.max(0.02f, e.trail.lifetime.random(rng)) : 0.2f;
            TrailPoint tp = new TrailPoint();
            tp.pos = p.pos;
            tp.time = 0f;
            p.trail.add(tp);
        }
        er.particles.add(p);
    }

    private float[] sampleShape(EmitterRt er) {
        PgrFxPackage.Shape sh = er.def.shape;
        float px = 0, py = 0, pz = 0;
        float dx = 0, dy = 0, dz = 1;
        if (sh != null && sh.enabled) {
            float radius = sh.radius != null ? sh.radius.value : 1f;
            float thickness = Math.max(0f, Math.min(1f, sh.radiusThickness));
            float[] dir;
            switch (sh.type) {
                case 0:
                case 1: {
                    dir = randUnitSphere();
                    float rr = sh.type == 1 ? radius : radius * lerp(1f, (float) Math.cbrt(rng.nextDouble()), thickness);
                    px = dir[0] * rr;
                    py = dir[1] * rr;
                    pz = dir[2] * rr;
                    break;
                }
                case 2:
                case 3: {
                    dir = randUnitSphere();
                    if (dir[2] < 0) {
                        dir[2] = -dir[2];
                    }
                    float rr = sh.type == 3 ? radius : radius * lerp(1f, (float) Math.cbrt(rng.nextDouble()), thickness);
                    px = dir[0] * rr;
                    py = dir[1] * rr;
                    pz = dir[2] * rr;
                    break;
                }
                case 4:
                case 7: {
                    double phi = rng.nextDouble() * Math.PI * 2;
                    float rr = radius * (thickness > 0f ? (float) Math.sqrt(lerp(1f, rng.nextFloat(), thickness)) : 1f);
                    px = (float) (Math.cos(phi) * rr);
                    py = (float) (Math.sin(phi) * rr);
                    pz = 0;
                    dir = coneDir(sh.angle);
                    break;
                }
                case 8:
                case 9: {
                    float s = rng.nextFloat();
                    float z = sh.length * s;
                    double phi = rng.nextDouble() * Math.PI * 2;
                    float rr = radius * (1f - s) * (thickness > 0f ? (float) Math.sqrt(rng.nextFloat()) : 1f);
                    px = (float) (Math.cos(phi) * rr);
                    py = (float) (Math.sin(phi) * rr);
                    pz = z;
                    dir = coneDir(sh.angle);
                    break;
                }
                case 10:
                case 11: {
                    double phi = rng.nextDouble() * Math.PI * 2;
                    float rr = radius * (sh.type == 11 || thickness <= 0f ? 1f
                            : (float) Math.sqrt(lerp(1f, rng.nextFloat(), thickness)));
                    px = (float) (Math.cos(phi) * rr);
                    py = (float) (Math.sin(phi) * rr);
                    dir = new float[]{0, 0, 1};
                    break;
                }
                case 5: {

                    px = rng.nextFloat() - 0.5f;
                    py = rng.nextFloat() - 0.5f;
                    pz = rng.nextFloat() - 0.5f;
                    dir = new float[]{0, 0, 1};
                    break;
                }
                case 15: {

                    float ex = sh.scale != null ? Math.max(1e-3f, Math.abs(sh.scale.x)) : 1f;
                    float ey = sh.scale != null ? Math.max(1e-3f, Math.abs(sh.scale.y)) : 1f;
                    float ez = sh.scale != null ? Math.max(1e-3f, Math.abs(sh.scale.z)) : 1f;
                    float ax = ey * ez, ay = ex * ez, az = ex * ey;
                    float pick = rng.nextFloat() * 2f * (ax + ay + az);
                    float su = rng.nextFloat() - 0.5f, sv = rng.nextFloat() - 0.5f;
                    if (pick < 2f * ax) {
                        px = rng.nextBoolean() ? 0.5f : -0.5f;
                        py = su;
                        pz = sv;
                    } else if (pick < 2f * ax + 2f * ay) {
                        px = su;
                        py = rng.nextBoolean() ? 0.5f : -0.5f;
                        pz = sv;
                    } else {
                        px = su;
                        py = sv;
                        pz = rng.nextBoolean() ? 0.5f : -0.5f;
                    }
                    dir = new float[]{0, 0, 1};
                    break;
                }
                case 6:
                case 13: {
                    PgrFxPackage.Mesh sm = sh.mesh;
                    if (sm != null && sm.v != null && sm.i != null && sm.i.length >= 3
                            && er.triCdf != null && er.triCdf.length > 0 && er.triTotal > 1e-8f) {
                        float pick = rng.nextFloat() * er.triTotal;
                        int lo = 0, hi = er.triCdf.length - 1;
                        while (lo < hi) {
                            int mid = (lo + hi) >>> 1;
                            if (er.triCdf[mid] < pick) {
                                lo = mid + 1;
                            } else {
                                hi = mid;
                            }
                        }
                        int i0 = sm.i[lo * 3], i1 = sm.i[lo * 3 + 1], i2 = sm.i[lo * 3 + 2];
                        float r1 = rng.nextFloat(), r2 = rng.nextFloat();
                        if (r1 + r2 > 1f) {
                            r1 = 1f - r1;
                            r2 = 1f - r2;
                        }
                        float w0 = 1f - r1 - r2, w1 = r1, w2 = r2;
                        px = sm.v[i0 * 3] * w0 + sm.v[i1 * 3] * w1 + sm.v[i2 * 3] * w2;
                        py = sm.v[i0 * 3 + 1] * w0 + sm.v[i1 * 3 + 1] * w1 + sm.v[i2 * 3 + 1] * w2;
                        pz = sm.v[i0 * 3 + 2] * w0 + sm.v[i1 * 3 + 2] * w1 + sm.v[i2 * 3 + 2] * w2;
                        if (sm.n != null && sm.n.length >= (Math.max(i0, Math.max(i1, i2)) + 1) * 3) {
                            dx = sm.n[i0 * 3] * w0 + sm.n[i1 * 3] * w1 + sm.n[i2 * 3] * w2;
                            dy = sm.n[i0 * 3 + 1] * w0 + sm.n[i1 * 3 + 1] * w1 + sm.n[i2 * 3 + 1] * w2;
                            dz = sm.n[i0 * 3 + 2] * w0 + sm.n[i1 * 3 + 2] * w1 + sm.n[i2 * 3 + 2] * w2;
                        } else {
                            float ax = sm.v[i1 * 3] - sm.v[i0 * 3], ay = sm.v[i1 * 3 + 1] - sm.v[i0 * 3 + 1], az = sm.v[i1 * 3 + 2] - sm.v[i0 * 3 + 2];
                            float bx = sm.v[i2 * 3] - sm.v[i0 * 3], by = sm.v[i2 * 3 + 1] - sm.v[i0 * 3 + 1], bz = sm.v[i2 * 3 + 2] - sm.v[i0 * 3 + 2];
                            dx = ay * bz - az * by;
                            dy = az * bx - ax * bz;
                            dz = ax * by - ay * bx;
                        }
                        float nl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (nl > 1e-6f) {
                            dx /= nl;
                            dy /= nl;
                            dz /= nl;
                        } else {
                            dx = 0; dy = 0; dz = 1;
                        }
                        dir = new float[]{dx, dy, dz};
                    } else {
                        dir = randUnitSphere();
                    }
                    break;
                }
                default: {
                    dir = randUnitSphere();
                    px = dir[0] * radius;
                    py = dir[1] * radius;
                    pz = dir[2] * radius;
                    break;
                }
            }
            dx = dir[0];
            dy = dir[1];
            dz = dir[2];
            if (sh.randomDirection > 0.001f || sh.sphericalDirection > 0.001f) {
                float[] rd = randUnitSphere();
                float a = Math.min(1f, Math.max(sh.randomDirection, sh.sphericalDirection));
                dx = lerp(dx, rd[0], a);
                dy = lerp(dy, rd[1], a);
                dz = lerp(dz, rd[2], a);
                float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (len > 1e-5f) {
                    dx /= len;
                    dy /= len;
                    dz /= len;
                }
            }
            float[] lp = new float[]{px, py, pz};
            float[] ld = new float[]{dx, dy, dz};
            boolean meshShape = sh.type == 6 || sh.type == 13;
            if (sh.scale != null) {
                lp[0] *= sh.scale.x;
                lp[1] *= sh.scale.y;
                lp[2] *= sh.scale.z;
                if (!meshShape) {
                    ld[0] *= sh.scale.x;
                    ld[1] *= sh.scale.y;
                    ld[2] *= sh.scale.z;
                }
            }
            if (sh.type == 5 || sh.type == 15) {
                float dl = (float) Math.sqrt(ld[0] * ld[0] + ld[1] * ld[1] + ld[2] * ld[2]);
                if (dl > 1e-5f) {
                    ld[0] /= dl;
                    ld[1] /= dl;
                    ld[2] /= dl;
                }
            }
            if (sh.rot != null && (sh.rot.x != 0 || sh.rot.y != 0 || sh.rot.z != 0)) {
                float[] q = quatFromEuler(sh.rot.x, sh.rot.y, sh.rot.z);
                lp = rotate(q, lp);
                ld = rotate(q, ld);
            }
            if (sh.pos != null) {
                lp[0] += sh.pos.x;
                lp[1] += sh.pos.y;
                lp[2] += -sh.pos.z;
            }
            px = lp[0];
            py = lp[1];
            pz = lp[2];
            dx = ld[0];
            dy = ld[1];
            dz = ld[2];
        }
        return new float[]{px, py, pz, dx, dy, dz};
    }

    private float[] coneDir(float angleDeg) {
        double angle = Math.toRadians(Math.max(0f, Math.min(180f, angleDeg)));
        double cosMax = Math.cos(angle);
        double cosA = 1.0 - rng.nextDouble() * (1.0 - cosMax);
        double sinA = Math.sqrt(Math.max(0.0, 1.0 - cosA * cosA));
        double phi = rng.nextDouble() * Math.PI * 2;
        return new float[]{(float) (sinA * Math.cos(phi)), (float) (sinA * Math.sin(phi)), (float) cosA};
    }

    private float[] randUnitSphere() {
        double u = rng.nextDouble() * 2 - 1;
        double phi = rng.nextDouble() * Math.PI * 2;
        double s = Math.sqrt(Math.max(0, 1 - u * u));
        return new float[]{(float) (s * Math.cos(phi)), (float) (s * Math.sin(phi)), (float) u};
    }

    private void triggerSubs(EmitterRt parentEr, int type, Vec3 at, float birth) {
        if (parentEr.subs == null || parentEr.subs.isEmpty()) {
            return;
        }
        for (SubRt sr : parentEr.subs) {
            if (sr.type != type || sr.target == null) {
                continue;
            }
            if (sr.prob < 1f && rng.nextFloat() > sr.prob) {
                continue;
            }
            EmitterRt target = sr.target;
            if (target.particles.size() >= Math.max(1, target.def.maxParticles)) {
                continue;
            }
            spawn(target, birth);
            if (!target.particles.isEmpty()) {
                Particle np = target.particles.get(target.particles.size() - 1);
                np.pos = new Vec3(at.x, at.y, at.z);
                np.vel = Vec3.ZERO;
            }
        }
    }

    public void renderDistortion(PoseStack pose, Vec3 cam, long now, float partialTick) {
        if (screenOnly) {
            return;
        }
        Matrix4f mat = pose.last().pose();
        updateFollowEntity(partialTick);
        updateAttachment(mat, cam, partialTick);
        updateForwardFly(now);
        if (followId != 0 && origin.distanceToSqr(cam) > MAX_DIST_SQ) {
            return;
        }
        float elapsed = (now - startNanos) / 1.0e9f;
        if (elapsed < 0f) {
            return;
        }
        stepTo(elapsed);
        Minecraft mc = Minecraft.getInstance();
        var camera = mc.gameRenderer.getMainCamera();
        var lv = camera.getLeftVector();
        var up0 = camera.getUpVector();
        Vec3 rightV = new Vec3(-lv.x, -lv.y, -lv.z);
        Vec3 upV = new Vec3(up0.x, up0.y, up0.z);
        float[] size = new float[3];
        for (EmitterRt er : emitters) {
            MaterialRt m = er.mat;
            if (!m.distortion || er.particles.isEmpty()) {
                continue;
            }
            ShaderInstance shader = IcyPunishingClient.PGR_DISTORT;
            if (shader == null) {
                continue;
            }
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            GlStateManager._depthFunc(GL11.GL_LEQUAL);
            RenderSystem.setShader(() -> shader);
            setVec4(shader, "NoiseST", m.mainST);
            setVec4(shader, "NoiseRot", m.distortRot);
            setUniform(shader, "DistortRate", m.distortRate);
            setUniform(shader, "HeatForce", m.heatForce);
            var dxy = shader.getUniform("DistortXY");
            if (dxy != null) {
                dxy.set(m.distortX, m.distortY);
            }
            bindTex(mc, 0, m.texName);
            BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_TEX_COLOR);
            boolean any = false;
            for (Particle p : er.particles) {
                float age = elapsed - p.birth;
                if (age < 0 || age >= p.life) {
                    continue;
                }
                any = true;
                float n = age / p.life;
                float[] col = particleColor(er, p, n);
                particleSize(er, p, n, size);
                float r = clamp(col[0]), g = clamp(col[1]), b = clamp(col[2]), a = clamp(col[3]);
                Vec3 center = new Vec3(p.pos.x - cam.x, p.pos.y - cam.y, p.pos.z - cam.z);
                float cs = (float) Math.cos(p.rotZ), sn = (float) Math.sin(p.rotZ);
                Vec3 r2 = rightV.scale(cs).add(upV.scale(sn));
                Vec3 u2 = upV.scale(cs).subtract(rightV.scale(sn));
                Vec3 rVec = r2.scale(size[0] * 0.5f);
                Vec3 uVec = u2.scale(size[1] * 0.5f);
                quadAxis(buf, mat, center, rVec, uVec, r, g, b, a, 0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f);
            }
            if (any) {
                MeshData data = buf.build();
                if (data != null) {
                    BufferUploader.drawWithShader(data);
                }
            }
            finishDraw();
        }
    }

    public float[] sampleWorldLight(float elapsed, Vec3 cam) {
        float[] best = null;
        if (pkg.pointLights != null) {
            for (PgrFxPackage.PointLight l : pkg.pointLights) {
                if (elapsed < l.delay || elapsed > l.delay + l.time || l.node < 0 || l.node >= pkg.nodes.size()) {
                    continue;
                }
                float t = l.time > 1e-4f ? (elapsed - l.delay) / l.time : 1f;
                float fade = Math.min(1f, Math.min((elapsed - l.delay) / 0.12f, (l.delay + l.time - elapsed) / 0.35f));
                fade *= (float) Math.sin(Math.PI * Math.min(1f, Math.max(0f, t)));
                if (fade <= 0.001f) {
                    continue;
                }
                float[] np = nodePos[l.node];
                float[] off = rotate(yawQuat, np);
                float wx = (float) (origin.x + off[0] - cam.x);
                float wy = (float) (origin.y + off[1] - cam.y);
                float wz = (float) (origin.z + off[2] - cam.z);
                float intensity = (l.intensity > 0f ? l.intensity : 1f) * fade * 0.9f;
                float[] c = l.color != null && l.color.length >= 3 ? l.color : new float[]{1, 1, 1};
                float radius = l.radius > 0.1f ? l.radius : 10f;
                float[] cur = new float[]{wx, wy, wz, intensity, c[0], c[1], c[2], radius};
                if (best == null || cur[3] > best[3]) {
                    best = cur;
                }
            }
        }
        if (pkg.sphereLights != null) {
            for (PgrFxPackage.SphereLight l : pkg.sphereLights) {
                if (elapsed < l.Delay || elapsed > l.Delay + l.Duration || l.Duration <= 1e-4f) {
                    continue;
                }
                float t = (elapsed - l.Delay) / l.Duration;
                float inten;
                if (l.LightIntensityMode != null && l.LightIntensityMode < 0.5f) {
                    inten = l.IntensityConstant != null ? l.IntensityConstant : 1f;
                } else {
                    inten = l.Intensity != null ? l.Intensity.at(t) : 0f;
                }
                if (inten <= 0.001f) {
                    continue;
                }
                float radius;
                if (l.OutterRadiusMode != null && l.OutterRadiusMode < 0.5f) {
                    radius = l.OutterRadiusConstant != null ? l.OutterRadiusConstant : 1.8f;
                } else {
                    radius = l.OutterRadius != null ? l.OutterRadius.at(t) : 1.8f;
                }
                float[] c = l.Color != null ? new float[]{l.Color.r, l.Color.g, l.Color.b} : new float[]{1, 1, 1};
                float[] off = nodePos.length > 0 ? rotate(yawQuat, nodePos[0]) : new float[]{0, 0, 0};
                float wx = (float) (origin.x + off[0] - cam.x);
                float wy = (float) (origin.y + off[1] - cam.y);
                float wz = (float) (origin.z + off[2] - cam.z);
                float[] cur = new float[]{wx, wy, wz, inten * 0.9f, c[0], c[1], c[2], radius > 0.1f ? radius : 1.8f};
                if (best == null || cur[3] > best[3]) {
                    best = cur;
                }
            }
        }
        return best;
    }

    public float sampleGradeEnv(float elapsed) {
        return cinematicEnv(elapsed);
    }

    private static float hlItemY(float rootY) {
        return HL_BLADE_BASE_Y + (rootY - HL_ROOT_BASE_Y) * HL_LEN_SCALE;
    }

    private static float hlCenterX(float itemY) {
        int n = HL_CURVE_Y.length;
        if (itemY <= HL_CURVE_Y[0]) {
            return HL_CURVE_X[0];
        }
        if (itemY >= HL_CURVE_Y[n - 1]) {
            return HL_CURVE_X[n - 1];
        }
        for (int i = 1; i < n; i++) {
            if (itemY <= HL_CURVE_Y[i]) {
                float t = (itemY - HL_CURVE_Y[i - 1]) / (HL_CURVE_Y[i] - HL_CURVE_Y[i - 1]);
                return HL_CURVE_X[i - 1] + (HL_CURVE_X[i] - HL_CURVE_X[i - 1]) * t;
            }
        }
        return HL_CURVE_X[n - 1];
    }

    private static float colLen(Matrix4f m, int col) {
        float x, y, z;
        if (col == 0) {
            x = m.m00(); y = m.m10(); z = m.m20();
        } else if (col == 1) {
            x = m.m01(); y = m.m11(); z = m.m21();
        } else {
            x = m.m02(); y = m.m12(); z = m.m22();
        }
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    private void updateForwardFly(long now) {
        if (!forwardFly && !forwardRigid) {
            return;
        }
        float elapsed = Math.max(0f, (now - startNanos) / 1.0e9f);
        float t = Math.min(FORWARD_FLY_TIME, elapsed);
        float speed = FORWARD_SPEED;
        if (forwardRigid) {

            t = Math.min(lifeTime, elapsed);
            speed = RIGID_FLY_SPEED;
        }
        float dist = speed * t;
        double cp = Math.cos(pitchRad);
        double fx = -Math.sin(yawRad) * cp;
        double fy = forwardRigid ? 0.0 : -Math.sin(pitchRad);
        double fz = Math.cos(yawRad) * cp;
        Vec3 next = new Vec3(origin0.x + fx * dist, origin0.y + fy * dist, origin0.z + fz * dist);
        if (forwardRigid) {
            shiftParticles(next.subtract(origin));

            float spin = t * RIGID_SPIN_SPEED;
            float dSpin = spin - rigidSpinApplied;
            if (dSpin > 1.0E-4f) {
                spinParticlesAround(next, dSpin);
                float half = dSpin * 0.5f;
                float[] qSpin = {0f, (float) Math.sin(half), 0f, (float) Math.cos(half)};
                yawQuat = mul(qSpin, yawQuat);
                rigidSpinApplied = spin;
            }
        }
        origin = next;
    }

    private void spinParticlesAround(Vec3 center, float angle) {
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        for (EmitterRt er : emitters) {
            if (er == null || er.particles.isEmpty()) {
                continue;
            }
            for (Particle p : er.particles) {
                p.pos = spinPointAround(p.pos, center, c, s);
                if (p.vel != null) {
                    double vx = p.vel.x;
                    double vz = p.vel.z;
                    p.vel = new Vec3(vx * c + vz * s, p.vel.y, -vx * s + vz * c);
                }
                if (p.trail != null) {
                    for (TrailPoint tp : p.trail) {
                        tp.pos = spinPointAround(tp.pos, center, c, s);
                    }
                }
            }
        }
        for (DeadTrail dt : deadTrails) {
            if (dt.points != null) {
                for (TrailPoint tp : dt.points) {
                    tp.pos = spinPointAround(tp.pos, center, c, s);
                }
            }
        }
    }

    private static Vec3 spinPointAround(Vec3 p, Vec3 center, float cosA, float sinA) {
        double dx = p.x - center.x;
        double dz = p.z - center.z;
        return new Vec3(center.x + dx * cosA + dz * sinA, p.y, center.z - dx * sinA + dz * cosA);
    }

    private void updateFollowEntity(float partialTick) {
        if (followEntityId <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        net.minecraft.world.entity.Entity ent = mc.level.getEntity(followEntityId);
        if (ent == null) {
            return;
        }
        if (followOffset == null) {
            followOffset = origin.subtract(ent.position());
        }
        Vec3 next = ent.getPosition(partialTick).add(followOffset);
        Vec3 delta = next.subtract(origin);
        if (delta.x * delta.x + delta.y * delta.y + delta.z * delta.z > 1.0E-10) {
            shiftParticles(delta);
        }
        origin = next;
    }

    private void shiftParticles(Vec3 delta) {
        for (EmitterRt er : emitters) {
            if (er == null || er.particles.isEmpty()) {
                continue;
            }
            for (Particle p : er.particles) {
                p.pos = p.pos.add(delta);
                if (p.trail != null) {
                    for (TrailPoint tp : p.trail) {
                        tp.pos = tp.pos.add(delta);
                    }
                }
            }
        }
        for (DeadTrail dt : deadTrails) {
            if (dt.points != null) {
                for (TrailPoint tp : dt.points) {
                    tp.pos = tp.pos.add(delta);
                }
            }
        }
    }

    private void updateAttachment(Matrix4f viewMat, Vec3 cam, float partialTick) {
        if (!attachWeapon) {
            return;
        }
        Matrix4f captured = ObjKatanaRenderer.honglianModelToView(180_000_000L);
        if (captured != null) {
            Matrix4f inv = new Matrix4f(viewMat).invert();

            weaponWorldMat.identity()
                    .translation((float) cam.x, (float) cam.y, (float) cam.z)
                    .mul(inv)
                    .mul(captured);
            float c0 = colLen(weaponWorldMat, 0);
            float c1 = colLen(weaponWorldMat, 1);
            float c2 = colLen(weaponWorldMat, 2);
            if (c0 > 1.0E-5f && c1 > 1.0E-5f && c2 > 1.0E-5f) {
                float[] bx = {weaponWorldMat.m00() / c0, weaponWorldMat.m10() / c0, weaponWorldMat.m20() / c0};
                float[] by = {weaponWorldMat.m01() / c1, weaponWorldMat.m11() / c1, weaponWorldMat.m21() / c1};
                float[] bz = {weaponWorldMat.m02() / c2, weaponWorldMat.m12() / c2, weaponWorldMat.m22() / c2};
                float[] qWeapon = quatFromBasis(bx, by, bz);

                float[] qMap = {0f, 0.70710678f, 0f, 0.70710678f};
                yawQuat = mul(qWeapon, qMap);
                attachNodeScale = ((c0 + c1 + c2) / 3f) * HL_LEN_SCALE;
                float y0 = HL_BLADE_BASE_Y - HL_ROOT_BASE_Y * HL_LEN_SCALE;
                tmpVec.set(hlCenterX(y0), y0, 0f);
                weaponWorldMat.transformPosition(tmpVec);
                origin = new Vec3(tmpVec.x, tmpVec.y, tmpVec.z);
                hasWeaponMat = true;
                return;
            }
        }
        hasWeaponMat = false;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        net.minecraft.world.entity.Entity ent = mc.level.getEntity(attachEntityId);
        if (!(ent instanceof net.minecraft.world.entity.LivingEntity le)) {
            return;
        }
        Vec3 pos = le.getPosition(partialTick);
        Vec3 look = le.getViewVector(partialTick);
        double lx = look.x, lz = look.z;
        double hl = Math.sqrt(lx * lx + lz * lz);
        if (hl < 1.0E-4) {
            lx = 0.0;
            lz = 1.0;
            hl = 1.0;
        }
        lx /= hl;
        lz /= hl;
        double ly = Math.max(-0.5, Math.min(0.5, look.y));
        double rx = -lz, rz = lx;
        double handY = pos.y + 1.16 + ly * 0.25;
        Vec3 hand = new Vec3(pos.x + lx * 0.38 + rx * 0.26, handY,
                pos.z + lz * 0.38 + rz * 0.26);
        Vec3 dir = new Vec3(lx * 0.42 - rx * 0.10, 0.88, lz * 0.42 - rz * 0.10).normalize();
        float[] ey = {(float) -dir.x, (float) -dir.y, (float) -dir.z};
        float[] ez = {(float) rx, 0f, (float) rz};
        float[] ex = crossV(ey, ez);
        ex = normV(ex);
        ez = normV(crossV(ex, ey));
        this.origin = hand.add(dir.scale(1.01));
        this.yawQuat = quatFromBasis(ex, ey, ez);
        attachNodeScale = 1f;
    }

    private static float[] crossV(float[] a, float[] b) {
        return new float[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static float[] normV(float[] v) {
        float l = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (l < 1.0E-6f) {
            return new float[]{1, 0, 0};
        }
        return new float[]{v[0] / l, v[1] / l, v[2] / l};
    }

    private static float[] quatFromBasis(float[] x, float[] y, float[] z) {
        float m00 = x[0], m10 = x[1], m20 = x[2];
        float m01 = y[0], m11 = y[1], m21 = y[2];
        float m02 = z[0], m12 = z[1], m22 = z[2];
        float tr = m00 + m11 + m22;
        float qx, qy, qz, qw;
        if (tr > 0f) {
            float s = (float) Math.sqrt(tr + 1f) * 2f;
            qw = 0.25f * s;
            qx = (m21 - m12) / s;
            qy = (m02 - m20) / s;
            qz = (m10 - m01) / s;
        } else if (m00 > m11 && m00 > m22) {
            float s = (float) Math.sqrt(1f + m00 - m11 - m22) * 2f;
            qw = (m21 - m12) / s;
            qx = 0.25f * s;
            qy = (m01 + m10) / s;
            qz = (m02 + m20) / s;
        } else if (m11 > m22) {
            float s = (float) Math.sqrt(1f + m11 - m00 - m22) * 2f;
            qw = (m02 - m20) / s;
            qx = (m01 + m10) / s;
            qy = 0.25f * s;
            qz = (m12 + m21) / s;
        } else {
            float s = (float) Math.sqrt(1f + m22 - m00 - m11) * 2f;
            qw = (m10 - m01) / s;
            qx = (m02 + m20) / s;
            qy = (m12 + m21) / s;
            qz = 0.25f * s;
        }
        return new float[]{qx, qy, qz, qw};
    }

    public boolean isExpired(long now) {
        return (now - startNanos) / 1.0e9 > duration + 0.5;
    }

    public String effectId() {
        return pkg.effectId;
    }

    public float elapsedSeconds(long now) {
        return (now - startNanos) / 1.0e9f;
    }

    public float[] sampleScreenSlash(float elapsed) {
        if (!screenOnly) {
            return null;
        }
        float life = Math.max(0.05f, lifeTime);
        if (elapsed < 0f || elapsed > life) {
            return null;
        }
        float t = elapsed / life;
        float alpha = Math.min(1f, t / 0.08f) * (float) Math.pow(1f - t, 1.2);
        float progress = Math.min(1f, t / 0.55f);
        return new float[]{Math.min(1f, alpha * 1.5f), progress, 0.52f};
    }

    public float[] sampleRadialBlur(float elapsed) {
        float best = 0f;
        float radius = 0.2f;
        float noise = 0f;
        if (pkg.radialBlurs != null) {
            for (PgrFxPackage.RadialBlur rb : pkg.radialBlurs) {
                if (elapsed < rb.delay || elapsed > rb.delay + rb.duration || rb.duration <= 1e-5f) {
                    continue;
                }
                float t = (elapsed - rb.delay) / rb.duration;
                float v = PgrFxPackage.Curve.evalKeys(rb.intensity, t);
                if (Math.abs(v) > Math.abs(best)) {
                    best = v;
                    float rv = PgrFxPackage.Curve.evalKeys(rb.radius, t);
                    radius = rv > 0.01f ? rv : 0.2f;
                    noise = Math.abs(PgrFxPackage.Curve.evalKeys(rb.noiseScale, t));
                }
            }
        }
        return new float[]{best, radius, noise};
    }

    public float[] sampleSceneColor(float elapsed) {
        float[] out = {0, 0, 0, 0};
        if (pkg.sceneColors == null) {
            return out;
        }
        for (PgrFxPackage.SceneColor sc : pkg.sceneColors) {
            if (elapsed < sc.delay || elapsed > sc.delay + sc.duration || sc.duration <= 1e-5f) {
                continue;
            }
            float t = (elapsed - sc.delay) / sc.duration;
            float[] c = sc.gradient != null ? sc.gradient.eval(t, 0f) : new float[]{0, 0, 0, 0};
            float fade = 1f;
            if (sc.fadeInDuration > 1e-4f) {
                fade *= Math.min(1f, (elapsed - sc.delay) / sc.fadeInDuration);
            }
            if (sc.fadeOutDuration > 1e-4f) {
                fade *= Math.min(1f, (sc.delay + sc.duration - elapsed) / sc.fadeOutDuration);
            }
            float a = Math.max(0f, Math.min(1f, c[3] * fade));
            if (a >= out[3]) {
                out = new float[]{c[0], c[1], c[2], a};
            }
        }
        float env = cinematicEnv(elapsed);
        if (env > 0.001f) {
            float extra = 0.25f * env;
            if (extra > out[3]) {
                out = new float[]{0f, 0f, 0f, extra};
            }
        }
        return out;
    }

    private static final java.util.Set<String> CINEMATIC_IDS = java.util.Set.of(
            "r1_attack51", "r3_attack51", "r3_attack5101", "r3_attack5102", "r3_attack5105",
            "r3_attack6701", "r3_attack6702");

    private float cinematicEnv(float elapsed) {
        String id = pkg.effectId;
        if (!CINEMATIC_IDS.contains(id)) {
            return 0f;
        }
        float life = Math.max(0.1f, pkg.lifeTime());
        float in;
        float out;
        if ("r3_attack51".equals(id)) {

            in = Math.min(1f, Math.max(0f, elapsed / 0.18f));
            out = Math.min(1f, Math.max(0f, (life - elapsed) / 0.9f));
        } else {
            in = Math.min(1f, Math.max(0f, elapsed / 0.12f));
            out = Math.min(1f, Math.max(0f, (life - elapsed) / 0.5f));
        }
        return Math.min(in, out);
    }

    public float sampleVignette(float elapsed) {
        return 0.55f * cinematicEnv(elapsed);
    }

    public float[] sampleGray(float elapsed) {
        float g = 0;
        if (pkg.sceneColors == null) {
            return new float[]{0};
        }
        for (PgrFxPackage.SceneColor sc : pkg.sceneColors) {
            if (elapsed < sc.delay || elapsed > sc.delay + sc.duration || sc.duration <= 1e-5f) {
                continue;
            }
            float t = (elapsed - sc.delay) / sc.duration;
            g = Math.max(g, Math.abs(PgrFxPackage.Curve.evalKeys(sc.gray, t)));
        }
        return new float[]{g};
    }

    public void render(PoseStack pose, Vec3 cam, long now, float partialTick) {
        if (screenOnly) {
            return;
        }
        Matrix4f mat = pose.last().pose();
        updateFollowEntity(partialTick);
        updateAttachment(mat, cam, partialTick);
        updateForwardFly(now);
        if (followId != 0 && origin.distanceToSqr(cam) > MAX_DIST_SQ) {
            return;
        }
        float elapsed = (now - startNanos) / 1.0e9f;
        if (elapsed < 0f) {
            return;
        }
        stepTo(elapsed);
        Minecraft mc = Minecraft.getInstance();
        renderMeshRenderers(mat, cam, elapsed, mc);
        for (EmitterRt er : emitters) {
            if (elapsed < er.startDelay - 0.02f) {
                continue;
            }
            renderEmitter(er, mat, cam, elapsed, mc);
        }
        for (GpuRt gr : gpuRts) {
            renderGpu(gr, mat, cam, elapsed, mc);
        }
        renderDeadTrails(mat, cam, elapsed, mc);
    }

    private ResourceLocation texLoc(String name) {
        if (name == null || "_white".equals(name)) {
            return ResourceLocation.fromNamespaceAndPath("icypunishing", "textures/pgrfx/_white.png");
        }

        String hash = PgrFxTextures.sharedHash(pkg.effectId, name);
        String path = hash != null
                ? "textures/pgrfx/_shared/" + hash + ".png"
                : "textures/pgrfx/" + pkg.effectId + "/" + name + ".png";
        return ResourceLocation.fromNamespaceAndPath("icypunishing", path);
    }

    private void bindTex(Minecraft mc, int unit, String name) {
        ResourceLocation loc = texLoc(name);
        var tex = mc.getTextureManager().getTexture(loc);
        if (tex != null) {
            tex.setFilter(true, false);
        }
        RenderSystem.setShaderTexture(unit, loc);
    }

    private void bindTextures(Minecraft mc, MaterialRt m) {
        bindTex(mc, 0, m.useMainTex ? m.texName : "_white");
        bindTex(mc, 1, m.useMask ? m.maskTexName : null);
        bindTex(mc, 2, m.useDissolve ? m.dissTexName : null);
        bindTex(mc, 3, m.useFlow ? m.flowTexName : null);
        bindTex(mc, 5, m.useSecond ? m.secondTexName : null);
    }

    private static float colorNorm(PgrFxPackage.Mesh mesh) {
        if (mesh == null || mesh.c == null || mesh.c.length == 0) {
            return 1f;
        }
        float max = 0f;
        int limit = Math.min(mesh.c.length, 64);
        for (int i = 0; i < limit; i++) {
            max = Math.max(max, mesh.c[i]);
        }
        return max > 1.5f ? 1f / 255f : 1f;
    }

    private void setupBlend(MaterialRt m, Minecraft mc, float elapsed) {
        setupBlend(m, mc, elapsed, null, null, null, 0f, 0f, false);
    }

    private void setupBlend(MaterialRt m, Minecraft mc, float elapsed, float[] tintOverride,
                            float[] mainStOverride, float[] maskStOverride, float scrollU, float scrollV) {
        setupBlend(m, mc, elapsed, tintOverride, mainStOverride, maskStOverride, scrollU, scrollV, false);
    }

    private void setupBlend(MaterialRt m, Minecraft mc, float elapsed, float[] tintOverride,
                            float[] mainStOverride, float[] maskStOverride, float scrollU, float scrollV,
                            boolean useNormal) {
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        if (m.cull) {
            RenderSystem.enableCull();
        } else {
            RenderSystem.disableCull();
        }
        RenderSystem.depthMask(m.zwrite);
        GlStateManager._depthFunc(m.ztest);
        int srcAlpha;
        int dstAlpha;
        if (m.dstFactor == GlStateManager.DestFactor.ONE.value) {
            srcAlpha = GlStateManager.SourceFactor.ZERO.value;
            dstAlpha = GlStateManager.DestFactor.ONE.value;
        } else if (m.dstFactor == GlStateManager.DestFactor.ZERO.value) {
            srcAlpha = GlStateManager.SourceFactor.ONE.value;
            dstAlpha = GlStateManager.DestFactor.ZERO.value;
        } else {
            srcAlpha = GlStateManager.SourceFactor.ONE.value;
            dstAlpha = GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA.value;
        }
        RenderSystem.blendFuncSeparate(toSource(m.srcFactor), toDest(m.dstFactor), toSource(srcAlpha), toDest(dstAlpha));
        ShaderInstance shader = useNormal && IcyPunishingClient.PGR_FX_N != null ? IcyPunishingClient.PGR_FX_N : IcyPunishingClient.PGR_FX;
        if (shader != null) {
            float[] tint = tintOverride != null ? tintOverride : m.tint;
            float[] mainST = (mainStOverride != null ? mainStOverride : m.mainST).clone();
            mainST[2] += scrollU * elapsed;
            mainST[3] += scrollV * elapsed;
            float[] maskST = maskStOverride != null ? maskStOverride : m.maskST;
            setVec4(shader, "TintColor", tint);
            setUniform(shader, "Brite", m.brightness * m.boost);
            setVec3(shader, "BrightRGB", m.brightR, m.brightG, m.brightB);
            setVec4(shader, "AddExposure", m.postEnabled ? m.addExposure : ZERO_EXPOSURE);
            setVec4(shader, "AddGrade", m.postEnabled ? m.addGrade : NEUTRAL_GRADE);
            setVec3(shader, "ThemeTint", m.themeTint[0], m.themeTint[1], m.themeTint[2]);
            setUniform(shader, "HdrCeil", m.hdrCeil);
            setUniform(shader, "CustomAlpha", m.customAlpha);
            setVec4(shader, "MainST", mainST);
            setVec4(shader, "MainRot", m.mainRot);
            setVec4(shader, "MaskST", maskST);
            setVec4(shader, "MaskRot", m.maskRot);
            setVec4(shader, "DissST", m.dissST);
            setVec4(shader, "DissRot", m.dissRot);
            setVec4(shader, "FlowST", m.flowST);
            setVec4(shader, "FlowSpeed", new float[]{
                    m.flowSpeed[0] * elapsed, m.flowSpeed[1] * elapsed,
                    m.flowSpeed[2] * elapsed, m.flowSpeed[3] * elapsed});
            setUniform(shader, "FlowIntensity", m.flowIntensity);
            setUniform(shader, "FlowMul", m.flowMul);
            setVec4(shader, "AlphaSel", m.alphaSel);
            setVec4(shader, "Remap", m.remap);
            setUniform(shader, "DissolveSoftness", m.dissolveSoftness);
            setVec4(shader, "DissColor", m.dissColor);
            setUniform(shader, "DepthFadeDistance", m.depthFade && PgrFxPost.softParticlesEnabled() ? m.depthFadeDistance : 0f);
            setUniform(shader, "UseDissolve", m.useDissolve ? 1f : 0f);
            setUniform(shader, "UseMask", m.useMask ? 1f : 0f);
            setUniform(shader, "UseFlow", m.useFlow ? 1f : 0f);
            setUniform(shader, "DissThr", m.dissThr);
            setUniform(shader, "UseSecond", m.useSecond ? 1f : 0f);
            setUniform(shader, "UseMainTex", m.useMainTex ? 1f : 0f);
            setUniform(shader, "UseVertexAlpha", m.useVertexAlpha ? 1f : 0f);
            setUniform(shader, "UseVertexRGB", m.useVertexRgb ? 1f : 0f);
            setVec4(shader, "RimColor", m.rimColor);
            setUniform(shader, "RimRange", m.rimRange);
            setUniform(shader, "RimSharpness", m.rimSharpness);
            setUniform(shader, "RimInverse", m.rimInverse);
            setUniform(shader, "RimUseAdvance", m.rimUseAdvance);
            setUniform(shader, "UseRim", m.useRim ? 1f : 0f);
            setUniform(shader, "DotMode", wantDotMode ? 1f : 0f);
            setUniform(shader, "HardDot", wantHardDot ? 1f : 0f);
            bindTextures(mc, m);
            RenderSystem.setShader(() -> shader);
        } else {
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        }
    }

    private static void setVec3(ShaderInstance shader, String name, float x, float y, float z) {
        var u = shader.getUniform(name);
        if (u != null) {
            u.set(x, y, z);
        }
    }

    private static void setVec4(ShaderInstance shader, String name, float[] v) {
        var u = shader.getUniform(name);
        if (u != null) {
            u.set(v[0], v[1], v[2], v[3]);
        }
    }

    private static final GlStateManager.SourceFactor[] SRC = GlStateManager.SourceFactor.values();
    private static final GlStateManager.DestFactor[] DST = GlStateManager.DestFactor.values();

    private static GlStateManager.SourceFactor toSource(int value) {
        for (GlStateManager.SourceFactor f : SRC) {
            if (f.value == value) {
                return f;
            }
        }
        return GlStateManager.SourceFactor.SRC_ALPHA;
    }

    private static GlStateManager.DestFactor toDest(int value) {
        for (GlStateManager.DestFactor f : DST) {
            if (f.value == value) {
                return f;
            }
        }
        return GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA;
    }

    private void finishDraw() {
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        GlStateManager._depthFunc(GL11.GL_LEQUAL);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void setUniform(ShaderInstance shader, String name, float value) {
        if (shader.getUniform(name) != null) {
            shader.getUniform(name).set(value);
        }
    }

    private float[] particleColor(EmitterRt er, Particle p, float n) {
        float[] out = {p.startColor[0], p.startColor[1], p.startColor[2], p.startColor[3]};
        PgrFxPackage.ColorOver col = er.def.colorOverLifetime;
        if (col != null && col.enabled && col.gradient != null) {
            float[] g = col.gradient.eval(n, p.colorRnd);
            out[0] *= g[0];
            out[1] *= g[1];
            out[2] *= g[2];
            out[3] *= g[3];
        }
        return out;
    }

    private void particleSize(EmitterRt er, Particle p, float n, float[] out) {
        out[0] = p.sizeX;
        out[1] = p.sizeY;
        out[2] = p.sizeZ;
        PgrFxPackage.SizeOver so = er.def.sizeOverLifetime;
        if (so != null && so.enabled) {
            if (so.separateAxes) {
                if (so.x != null) {
                    out[0] *= Math.max(0f, so.x.at(n, p.sizeRnd));
                }
                if (so.y != null) {
                    out[1] *= Math.max(0f, so.y.at(n, p.sizeRnd));
                }
                if (so.z != null) {
                    out[2] *= Math.max(0f, so.z.at(n, p.sizeRnd));
                }
            } else if (so.curve != null) {
                float s = Math.max(0f, so.curve.at(n, p.sizeRnd));
                out[0] *= s;
                out[1] *= s;
                out[2] *= s;
            }
        }
    }

    private void particleUv(PgrFxPackage.Uv uv, Particle p, float n, float u, float v, float[] out) {
        out[0] = u;
        out[1] = v;
        if (uv == null || !uv.enabled) {
            return;
        }
        int tx = Math.max(1, uv.tilesX);
        int ty = Math.max(1, uv.tilesY);
        int tiles = tx * ty;
        float prog = uv.frameOverTime != null ? uv.frameOverTime.at(n, p.uvRnd) : n;
        float start = uv.startFrame != null ? uv.startFrame.at(0f, p.uvRnd) : 0f;
        int frame = (int) Math.floor(start + prog * tiles);
        if (uv.cycles != null && uv.cycles > 0.01f) {
            float total = tiles * uv.cycles;
            frame = (int) Math.floor(start + (prog * total));
            if (total > 0.01f) {
                frame %= tiles;
            }
        }
        frame = ((frame % tiles) + tiles) % tiles;
        int cx = frame % tx;
        int cy = frame / tx;
        float uu = (u + cx) / tx;
        float vv = (v + cy) / ty;
        if (uv.flipU > 0.5f) {
            uu = (cx + 1) / (float) tx - u / tx;
        }
        if (uv.flipV > 0.5f) {
            vv = (cy + 1) / (float) ty - v / ty;
        }
        out[0] = uu;
        out[1] = vv;
    }

    private void renderEmitter(EmitterRt er, Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc) {
        PgrFxPackage.Emitter e = er.def;
        MaterialRt m = er.mat;
        if (m.distortion) {
            return;
        }
        boolean hasParticle = !er.particles.isEmpty();
        boolean hasTrail = e.trail != null && e.trail.enabled && (hasParticle || !deadTrails.isEmpty());
        if (!hasParticle && !hasTrail) {
            return;
        }
        int mode = e.render != null ? e.render.mode : 0;
        PgrFxPackage.Mesh rmesh = e.render != null ? e.render.mesh : null;
        boolean useNormal = mode == 4 && rmesh != null && rmesh.v != null && rmesh.i != null
                && rmesh.n != null && rmesh.n.length >= rmesh.v.length && m.useRim;

        if (mode != 4 && !m.useMainTex) {
            wantDotMode = true;
        }
        setupBlend(m, mc, elapsed, null, null, null, er.scrollU, er.scrollV, useNormal);
        wantDotMode = false;
        if (hasParticle) {
            if (mode == 4 && e.render.mesh != null && e.render.mesh.v != null && e.render.mesh.i != null) {
                renderMeshParticles(er, mat, cam, elapsed, mc, useNormal);
            } else {
                renderBillboardParticles(er, mat, cam, elapsed, mode, mc);
            }
        }
        if (hasTrail) {
            if (useNormal) {
                setupBlend(m, mc, elapsed, null, null, null, er.scrollU, er.scrollV, false);
            }
            renderTrails(er, mat, cam, elapsed, mc);
        }
        finishDraw();
    }

    private void renderMeshParticles(EmitterRt er, Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc, boolean useNormal) {
        PgrFxPackage.Emitter e = er.def;
        PgrFxPackage.Mesh mesh = e.render.mesh;
        float[] v = mesh.v;
        float[] uv = mesh.uv;
        float[] nrms = mesh.n;
        int[] idx = mesh.i;
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,
                useNormal ? IcyPunishingClient.PGR_FX_N_FORMAT : DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean any = false;
        float[] size = new float[3];
        float[] uvt = new float[2];
        for (Particle p : er.particles) {
            float age = elapsed - p.birth;
            if (age < 0 || age >= p.life) {
                continue;
            }
            any = true;
            float n = age / p.life;
            float[] col = particleColor(er, p, n);
            particleSize(er, p, n, size);
            float[] q;
            if (p.alignToDir && p.spawnDir != null) {

                q = mul(quatFromZTo(new float[]{-p.spawnDir[0], -p.spawnDir[1], -p.spawnDir[2]}), qEuler(0f, 0f, p.rotZ));
            } else {
                q = mul(yawQuat, mul(er.nodeRotR, qEuler(p.rotX, p.rotY, p.rotZ)));
            }
            float[] qm = q4Matrix(q);
            float bx = (float) (p.pos.x - cam.x);
            float by = (float) (p.pos.y - cam.y);
            float bz = (float) (p.pos.z - cam.z);
            for (int k = 0; k + 2 < idx.length; k += 3) {
                for (int j = 0; j < 3; j++) {
                    int vi = idx[k + j];
                    if (vi < 0 || vi * 3 + 2 >= v.length) {
                        continue;
                    }
                    float x = v[vi * 3] * size[0];
                    float y = v[vi * 3 + 1] * size[1];
                    float z = v[vi * 3 + 2] * size[2];
                    float wx = qm[0] * x + qm[1] * y + qm[2] * z + bx;
                    float wy = qm[3] * x + qm[4] * y + qm[5] * z + by;
                    float wz = qm[6] * x + qm[7] * y + qm[8] * z + bz;
                    float u = 0.5f, vv = 0.5f;
                    if (uv != null && uv.length >= (vi + 1) * 2) {
                        u = uv[vi * 2];
                        vv = uv[vi * 2 + 1];
                    }
                    particleUv(e.uv, p, n, u, vv, uvt);
                    u = uvt[0];
                    vv = uvt[1];
                    VertexConsumer vc = buf.addVertex(mat, wx, wy, wz)
                            .setColor(clamp(col[0]), clamp(col[1]), clamp(col[2]), clamp(col[3]))
                            .setUv(u, vv);
                    if (useNormal) {
                        float nx = 0f, ny = 0f, nz = 1f;
                        if (nrms != null && nrms.length >= (vi + 1) * 3) {
                            float[] wn = rotate(q, new float[]{nrms[vi * 3], nrms[vi * 3 + 1], nrms[vi * 3 + 2]});
                            nx = wn[0];
                            ny = wn[1];
                            nz = wn[2];
                        }
                        vc.setNormal(nx, ny, nz);
                    }
                }
            }
        }
        if (any) {
            MeshData data = buf.build();
            if (data != null) {
                BufferUploader.drawWithShader(data);
            }
        }
    }

    private void renderBillboardParticles(EmitterRt er, Matrix4f mat, Vec3 cam, float elapsed, int mode, Minecraft mc) {
        PgrFxPackage.Emitter e = er.def;
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        var left = camera.getLeftVector();
        var up0 = camera.getUpVector();
        Vec3 rightV = new Vec3(-left.x, -left.y, -left.z);
        Vec3 upV = new Vec3(up0.x, up0.y, up0.z);
        Vec3 viewDir = rightV.cross(upV).normalize();
        if (viewDir.dot(new Vec3(camera.getLookVector().x(), camera.getLookVector().y(), camera.getLookVector().z())) < 0) {
            viewDir = viewDir.reverse();
        }
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean any = false;
        float[] size = new float[3];
        float[] uvt = new float[2];
        float lengthScale = e.render != null && e.render.lengthScale != null ? e.render.lengthScale : 2f;
        float velocityScale = e.render != null && e.render.velocityScale != null ? e.render.velocityScale : 0f;
        for (Particle p : er.particles) {
            float age = elapsed - p.birth;
            if (age < 0 || age >= p.life) {
                continue;
            }
            any = true;
            float n = age / p.life;
            float[] col = particleColor(er, p, n);
            particleSize(er, p, n, size);
            float r = clamp(col[0]), g = clamp(col[1]), b = clamp(col[2]), a = clamp(col[3]);
            float sx = size[0];
            Vec3 center = new Vec3(p.pos.x - cam.x, p.pos.y - cam.y, p.pos.z - cam.z);
            particleUv(e.uv, p, n, 0, 0, uvt);
            float u00 = uvt[0], v00 = uvt[1];
            particleUv(e.uv, p, n, 1, 0, uvt);
            float u10 = uvt[0], v10 = uvt[1];
            particleUv(e.uv, p, n, 1, 1, uvt);
            float u11 = uvt[0], v11 = uvt[1];
            particleUv(e.uv, p, n, 0, 1, uvt);
            float u01 = uvt[0], v01 = uvt[1];
            if (mode == 1) {

                Vec3 vel = p.vel;
                double speed = vel.length();
                Vec3 along;
                if (speed > 1e-4) {
                    along = new Vec3(vel.x / speed, vel.y / speed, vel.z / speed);
                } else {
                    along = upV;
                }
                Vec3 alongScreen = along.subtract(viewDir.scale(along.dot(viewDir)));
                if (alongScreen.lengthSqr() < 1e-6) {
                    alongScreen = upV;
                } else {
                    alongScreen = alongScreen.normalize();
                }
                Vec3 side = alongScreen.cross(viewDir).normalize();
                float width = sx;
                float length = Math.max(0.0001f, sx * Math.max(0.01f, lengthScale) + (float) speed * velocityScale * sx);
                Vec3 hw = side.scale(width * 0.5);
                Vec3 hl = alongScreen.scale(length * 0.5);
                quad(buf, mat, center, hl, hw, r, g, b, a,
                        u00, v00, u10, v10, u11, v11, u01, v01);
            } else if (mode == 2) {

                float c = (float) Math.cos(yawRad), s = (float) Math.sin(yawRad);
                Vec3 ax = new Vec3(c, 0, s).scale(sx * 0.5f);
                Vec3 az = new Vec3(-s, 0, c).scale(size[2] * 0.5f);

                quadFlat(buf, mat, center.add(0.0, 0.05, 0.0), ax, az, r, g, b, a,
                        u00, v00, u10, v10, u11, v11, u01, v01);
            } else {

                Vec3 rVec, uVec;
                if (mode == 3) {
                    Vec3 wup = new Vec3(0, 1, 0);
                    Vec3 wr = wup.cross(viewDir);
                    if (wr.lengthSqr() < 1e-6) {
                        wr = rightV;
                    }
                    rVec = wr.normalize().scale(sx * 0.5f);
                    uVec = wup.scale(size[1] * 0.5f);
                } else {
                    float cs = (float) Math.cos(p.rotZ), sn = (float) Math.sin(p.rotZ);
                    Vec3 r2 = rightV.scale(cs).add(upV.scale(sn));
                    Vec3 u2 = upV.scale(cs).subtract(rightV.scale(sn));
                    rVec = r2.scale(sx * 0.5f);
                    uVec = u2.scale(size[1] * 0.5f);
                }
                quadAxis(buf, mat, center, rVec, uVec, r, g, b, a,
                        u00, v00, u10, v10, u11, v11, u01, v01);
            }
        }
        if (any) {
            MeshData data = buf.build();
            if (data != null) {
                BufferUploader.drawWithShader(data);
            }
        }
    }

    private void quad(BufferBuilder buf, Matrix4f mat, Vec3 center, Vec3 hl, Vec3 hw,
                      float r, float g, float b, float a,
                      float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3) {
        Vec3 p1 = center.subtract(hl).subtract(hw);
        Vec3 p2 = center.subtract(hl).add(hw);
        Vec3 p3 = center.add(hl).add(hw);
        Vec3 p4 = center.add(hl).subtract(hw);
        buf.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a).setUv(u0, v0);
        buf.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a).setUv(u1, v1);
        buf.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a).setUv(u2, v2);
        buf.addVertex(mat, (float) p4.x, (float) p4.y, (float) p4.z).setColor(r, g, b, a).setUv(u3, v3);
    }

    private void quadFlat(BufferBuilder buf, Matrix4f mat, Vec3 center, Vec3 ax, Vec3 az,
                          float r, float g, float b, float a, float u0, float v0, float u1, float v1,
                          float u2, float v2, float u3, float v3) {
        Vec3 p1 = center.subtract(ax).subtract(az);
        Vec3 p2 = center.add(ax).subtract(az);
        Vec3 p3 = center.add(ax).add(az);
        Vec3 p4 = center.subtract(ax).add(az);
        buf.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a).setUv(u0, v0);
        buf.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a).setUv(u1, v1);
        buf.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a).setUv(u2, v2);
        buf.addVertex(mat, (float) p4.x, (float) p4.y, (float) p4.z).setColor(r, g, b, a).setUv(u3, v3);
    }

    private void quadAxis(BufferBuilder buf, Matrix4f mat, Vec3 center, Vec3 rVec, Vec3 uVec,
                          float r, float g, float b, float a, float u0, float v0, float u1, float v1,
                          float u2, float v2, float u3, float v3) {
        Vec3 p1 = center.subtract(rVec).add(uVec);
        Vec3 p2 = center.add(rVec).add(uVec);
        Vec3 p3 = center.add(rVec).subtract(uVec);
        Vec3 p4 = center.subtract(rVec).subtract(uVec);
        buf.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a).setUv(u0, v0);
        buf.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a).setUv(u1, v1);
        buf.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a).setUv(u2, v2);
        buf.addVertex(mat, (float) p4.x, (float) p4.y, (float) p4.z).setColor(r, g, b, a).setUv(u3, v3);
    }

    private void renderTrails(EmitterRt er, Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc) {
        PgrFxPackage.Emitter e = er.def;
        PgrFxPackage.Trail tr = e.trail;
        if (tr == null || !tr.enabled || e.render == null || e.render.materials == null || e.render.materials.isEmpty()) {
            return;
        }
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        var lv = camera.getLeftVector();
        var uv0 = camera.getUpVector();
        Vec3 rightV = new Vec3(-lv.x, -lv.y, -lv.z);
        Vec3 upV = new Vec3(uv0.x, uv0.y, uv0.z);
        Vec3 view = rightV.cross(upV).normalize();
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,
                DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean any = false;
        for (Particle p : er.particles) {
            if (!p.trailOn || p.trail == null || p.trail.size() < 2) {
                continue;
            }
            float age = elapsed - p.birth;
            if (age < 0) {
                continue;
            }
            float n = Math.min(1f, age / p.life);
            float[] col = particleColor(er, p, n);
            float[] size = new float[3];
            particleSize(er, p, n, size);
            any |= drawTrailRibbon(buf, mat, cam, view, p.trail, size[0], col, tr, p, er);
        }

        for (DeadTrail dtl : deadTrails) {
            if (dtl.mat != er.mat || dtl.points.size() < 2) {
                continue;
            }
            float[] col = {dtl.color[0] * dtl.mat.tint[0], dtl.color[1] * dtl.mat.tint[1],
                    dtl.color[2] * dtl.mat.tint[2], dtl.color[3] * dtl.mat.tint[3]};
            any |= drawTrailRibbon(buf, mat, cam, view, dtl.points, dtl.baseWidth, col, tr, null, er);
        }
        if (any) {
            MeshData data = buf.build();
            if (data != null) {
                BufferUploader.drawWithShader(data);
            }
        }
    }

    private boolean drawTrailRibbon(BufferBuilder buf, Matrix4f mat, Vec3 cam, Vec3 view,
                                    List<TrailPoint> pts, float baseWidth, float[] col,
                                    PgrFxPackage.Trail tr, Particle p, EmitterRt er) {
        if (pts.size() < 2) {
            return false;
        }
        int n = pts.size();
        float[] widthCurve = new float[n];
        float wmulMax = 0;
        for (int i = 0; i < n; i++) {
            float tt = n <= 1 ? 0f : i / (float) (n - 1);
            float w = tr.widthOverTrail != null ? Math.max(0f, tr.widthOverTrail.at(tt)) : 1f;
            widthCurve[i] = w;
            wmulMax = Math.max(wmulMax, w);
        }
        for (int i = 0; i + 1 < n; i++) {
            Vec3 a = pts.get(i).pos;
            Vec3 b = pts.get(i + 1).pos;
            Vec3 dir = b.subtract(a);
            if (dir.lengthSqr() < 1e-8) {
                continue;
            }
            Vec3 side = dir.normalize().cross(view);
            if (side.lengthSqr() < 1e-6) {
                continue;
            }
            side = side.normalize();
            float wa = baseWidth * widthCurve[i];
            float wb = baseWidth * widthCurve[i + 1];
            Vec3 a1 = a.subtract(side.scale(wa * 0.5)).subtract(cam);
            Vec3 a2 = a.add(side.scale(wa * 0.5)).subtract(cam);
            Vec3 b1 = b.subtract(side.scale(wb * 0.5)).subtract(cam);
            Vec3 b2 = b.add(side.scale(wb * 0.5)).subtract(cam);
            float u0 = i / (float) (n - 1);
            float u1 = (i + 1) / (float) (n - 1);
            float c0 = clamp(col[0]), c1 = clamp(col[1]), c2 = clamp(col[2]), c3 = clamp(col[3]);

            float fa = 1f - u0 * 0.85f;
            float fb = 1f - u1 * 0.85f;
            buf.addVertex(mat, (float) a1.x, (float) a1.y, (float) a1.z).setColor(c0, c1, c2, c3 * fa).setUv(u0, 1);
            buf.addVertex(mat, (float) a2.x, (float) a2.y, (float) a2.z).setColor(c0, c1, c2, c3 * fa).setUv(u0, 0);
            buf.addVertex(mat, (float) b2.x, (float) b2.y, (float) b2.z).setColor(c0, c1, c2, c3 * fb).setUv(u1, 0);

            buf.addVertex(mat, (float) a1.x, (float) a1.y, (float) a1.z).setColor(c0, c1, c2, c3 * fa).setUv(u0, 1);
            buf.addVertex(mat, (float) b2.x, (float) b2.y, (float) b2.z).setColor(c0, c1, c2, c3 * fb).setUv(u1, 0);
            buf.addVertex(mat, (float) b1.x, (float) b1.y, (float) b1.z).setColor(c0, c1, c2, c3 * fb).setUv(u1, 1);
        }
        return true;
    }

    private void renderMeshRenderers(Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc) {
        if (meshRts.isEmpty()) {
            return;
        }
        for (MeshRt rt : meshRts) {
            PgrFxPackage.ClipNode cn = rt.clip;
            if (cn != null && cn.active != null) {
                if (PgrFxPackage.evalPoly(cn.active, elapsed) < 0.5f) {
                    continue;
                }
            } else if (elapsed > rt.endTime) {
                continue;
            }
            MaterialRt m = rt.mat;
            PgrFxPackage.Mesh mesh = rt.mesh;
            boolean useNormal = m.useRim && mesh.n != null && mesh.n.length >= mesh.v.length;
            BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,
                    useNormal ? IcyPunishingClient.PGR_FX_N_FORMAT : DefaultVertexFormat.POSITION_TEX_COLOR);
            float[] v = mesh.v;
            float[] uv = mesh.uv;
            float[] cols = mesh.c;
            float[] nrms = mesh.n;
            int[] idx = mesh.i;
            float[] q = mul(yawQuat, rt.nodeRotR);
            float[] qm = q4Matrix(q);
            float sx = rt.nodeScaleR[0] * visualScale, sy = rt.nodeScaleR[1] * visualScale, sz = rt.nodeScaleR[2] * visualScale;
            boolean weaponSpace = attachWeapon && hasWeaponMat;
            float[] qmRoot = weaponSpace ? q4Matrix(rt.nodeRotR) : null;
            float bx = 0f, by = 0f, bz = 0f;
            if (!weaponSpace) {
                float[] off = rotate(yawQuat, rt.nodePosR);
                bx = (float) (origin.x + off[0] - cam.x);
                by = (float) (origin.y + off[1] - cam.y);
                bz = (float) (origin.z + off[2] - cam.z);
            }
            float[] tintOv = m.tint.clone();
            float[] mainStOv = m.mainST.clone();
            float[] maskStOv = m.maskST.clone();
            float dissThrOv = m.dissThrStatic;
            if (cn != null) {
                if (cn.scaleZ != null) {
                    PgrFxPackage.Vec3 baseScale = pkg.nodes.get(rt.def.node).scale;
                    float baseZ = baseScale != null ? baseScale.z : 1f;
                    float localZ = PgrFxPackage.evalPoly(cn.scaleZ, elapsed);
                    sz = Math.abs(baseZ) > 1e-6f ? rt.nodeScaleR[2] * (localZ / baseZ) : 0f;
                }
                if (cn.props != null) {
                    for (PgrFxPackage.ClipProp p : cn.props) {
                        float pv = PgrFxPackage.evalPoly(p.keys, elapsed);
                        if ("_TintColor".equals(p.name) && p.channel >= 0 && p.channel < 4) {
                            tintOv[p.channel] = pv;
                        } else if ("_MainTex_ST".equals(p.name) && p.channel >= 0 && p.channel < 4) {
                            mainStOv[p.channel] = pv;
                        } else if ("_MaskTex_ST".equals(p.name) && p.channel >= 0 && p.channel < 4) {
                            maskStOv[p.channel] = pv;
                        } else if ("_DissolutionThreshold".equals(p.name)) {
                            dissThrOv = pv;
                        } else if ("_EffectBrightness".equals(p.name)) {
                            m.brightness = Math.max(0f, pv);
                        } else if ("_RimRange".equals(p.name)) {
                            m.rimRange = pv;
                        } else if ("_DissolutionSoftness".equals(p.name)) {
                            m.dissolveSoftness = pv;
                        }
                    }
                }
            }
            m.dissThr = dissThrOv;
            setupBlend(m, mc, elapsed, tintOv, mainStOv, maskStOv, rt.scrollU, rt.scrollV, useNormal);
            float cscale = colorNorm(mesh);
            for (int k = 0; k + 2 < idx.length; k += 3) {
                for (int j = 0; j < 3; j++) {
                    int vi = idx[k + j];
                    if (vi < 0 || vi * 3 + 2 >= v.length) {
                        continue;
                    }
                    float x = v[vi * 3] * sx;
                    float y = v[vi * 3 + 1] * sy;
                    float z = v[vi * 3 + 2] * sz;
                    float wx, wy, wz;
                    if (weaponSpace) {

                        float rx = rt.nodePosR[0] + qmRoot[0] * x + qmRoot[1] * y + qmRoot[2] * z;
                        float ry = rt.nodePosR[1] + qmRoot[3] * x + qmRoot[4] * y + qmRoot[5] * z;
                        float rz = rt.nodePosR[2] + qmRoot[6] * x + qmRoot[7] * y + qmRoot[8] * z;
                        float iy = hlItemY(ry);
                        float ix = hlCenterX(iy) + HL_LEN_SCALE * rz;
                        float iz = -HL_LEN_SCALE * rx;
                        tmpVec.set(ix, iy, iz);
                        weaponWorldMat.transformPosition(tmpVec);
                        wx = tmpVec.x - (float) cam.x;
                        wy = tmpVec.y - (float) cam.y;
                        wz = tmpVec.z - (float) cam.z;
                    } else {
                        wx = qm[0] * x + qm[1] * y + qm[2] * z + bx;
                        wy = qm[3] * x + qm[4] * y + qm[5] * z + by;
                        wz = qm[6] * x + qm[7] * y + qm[8] * z + bz;
                    }
                    float u = 0.5f, vv = 0.5f;
                    if (uv != null && uv.length >= (vi + 1) * 2) {
                        u = uv[vi * 2];
                        vv = uv[vi * 2 + 1];
                    }
                    float cr = 1, cg = 1, cb = 1, ca = 1;
                    if (cols != null && cols.length >= (vi + 1) * 4) {
                        cr = cols[vi * 4] * cscale;
                        cg = cols[vi * 4 + 1] * cscale;
                        cb = cols[vi * 4 + 2] * cscale;
                        ca = cols[vi * 4 + 3] * cscale;
                    }
                    VertexConsumer vc = buf.addVertex(mat, wx, wy, wz)
                            .setColor(clamp(cr), clamp(cg), clamp(cb), clamp(ca))
                            .setUv(u, vv);
                    if (useNormal) {
                        float nx = 0f, ny = 0f, nz = 1f;
                        if (nrms != null && nrms.length >= (vi + 1) * 3) {
                            float[] wn = rotate(q, new float[]{nrms[vi * 3], nrms[vi * 3 + 1], nrms[vi * 3 + 2]});
                            nx = wn[0];
                            ny = wn[1];
                            nz = wn[2];
                        }
                        vc.setNormal(nx, ny, nz);
                    }
                }
            }
            MeshData data = buf.build();
            if (data != null) {
                BufferUploader.drawWithShader(data);
            }
            finishDraw();
        }
    }

    private void renderGpu(GpuRt rt, Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc) {
        PgrFxPackage.GpuPlayer gp = rt.def;
        float t = elapsed - gp.delay;
        if (t < 0f || t > rt.endTime - gp.delay) {
            return;
        }
        float fps = gp.fps > 1f ? gp.fps : 60f;
        List<PgrFxPackage.GpuFrame> frames = gp.frames;
        int lastF = frames.get(frames.size() - 1).f;
        float totalSpan = lastF / fps;
        float local = t;
        if (gp.loop && totalSpan > 0.01f) {
            float period = totalSpan + Math.max(0f, gp.loopInterval);
            local = local % period;
            if (local > totalSpan) {
                return;
            }
        }
        if (local > totalSpan + 0.0001f) {
            local = totalSpan;
        }
        float cursor = gp.reverse ? (totalSpan - local) : local;
        int frameIdx = 0;
        for (int i = 0; i < frames.size(); i++) {
            if (frames.get(i).f <= cursor * fps + 1e-4f) {
                frameIdx = i;
            } else {
                break;
            }
        }
        PgrFxPackage.Mesh mesh = frames.get(frameIdx).mesh;
        if (mesh == null || mesh.v == null || mesh.i == null || mesh.i.length < 3) {
            return;
        }
        MaterialRt m = rt.mat;
        if (rt.pointCloud) {
            renderGpuPointSprites(rt, mat, cam, elapsed, mc, mesh);
            return;
        }
        setupBlend(m, mc, elapsed);
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,
                DefaultVertexFormat.POSITION_TEX_COLOR);
        float[] v = mesh.v;
        float[] uv = mesh.uv;
        float[] cols = mesh.c;
        int[] idx = mesh.i;
        float[] qm = q4Matrix(mul(yawQuat, rt.nodeRotR));
        float[] off = rotate(yawQuat, rt.nodePosR);
        float sx = rt.nodeScaleR[0] * visualScale, sy = rt.nodeScaleR[1] * visualScale, sz = rt.nodeScaleR[2] * visualScale;
        float bx = (float) (origin.x + off[0] - cam.x);
        float by = (float) (origin.y + off[1] - cam.y);
        float bz = (float) (origin.z + off[2] - cam.z);
        float cscale = colorNorm(mesh);
        for (int k = 0; k + 2 < idx.length; k += 3) {
            for (int j = 0; j < 3; j++) {
                int vi = idx[k + j];
                if (vi < 0 || vi * 3 + 2 >= v.length) {
                    continue;
                }
                float x = v[vi * 3] * sx;
                float y = v[vi * 3 + 1] * sy;
                float z = v[vi * 3 + 2] * sz;
                float wx = qm[0] * x + qm[1] * y + qm[2] * z + bx;
                float wy = qm[3] * x + qm[4] * y + qm[5] * z + by;
                float wz = qm[6] * x + qm[7] * y + qm[8] * z + bz;
                float u = 0.5f, vv = 0.5f;
                if (uv != null && uv.length >= (vi + 1) * 2) {
                    u = uv[vi * 2];
                    vv = uv[vi * 2 + 1];
                }
                float cr = 1, cg = 1, cb = 1, ca = 1;
                if (cols != null && cols.length >= (vi + 1) * 4) {
                    cr = cols[vi * 4] * cscale;
                    cg = cols[vi * 4 + 1] * cscale;
                    cb = cols[vi * 4 + 2] * cscale;
                    ca = cols[vi * 4 + 3] * cscale;
                }
                buf.addVertex(mat, wx, wy, wz)
                        .setColor(clamp(cr), clamp(cg), clamp(cb), clamp(ca))
                        .setUv(u, vv);
            }
        }
        MeshData data = buf.build();
        if (data != null) {
            BufferUploader.drawWithShader(data);
        }
        finishDraw();
    }

    private void renderGpuPointSprites(GpuRt rt, Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc,
                                       PgrFxPackage.Mesh mesh) {
        PgrFxPackage.GpuPlayer gp = rt.def;
        float[] v = mesh.v;
        float[] cols = mesh.c;
        int n = v.length / 12;
        if (n <= 0) {
            return;
        }
        var camera = mc.gameRenderer.getMainCamera();
        var left = camera.getLeftVector();
        var up0 = camera.getUpVector();
        Vec3 rightV = new Vec3(-left.x, -left.y, -left.z);
        Vec3 upV = new Vec3(up0.x, up0.y, up0.z);
        float[] qm = q4Matrix(mul(yawQuat, rt.nodeRotR));
        float[] off = rotate(yawQuat, rt.nodePosR);
        float sx = rt.nodeScaleR[0] * visualScale, sy = rt.nodeScaleR[1] * visualScale, sz = rt.nodeScaleR[2] * visualScale;
        float bx = (float) (origin.x + off[0] - cam.x);
        float by = (float) (origin.y + off[1] - cam.y);
        float bz = (float) (origin.z + off[2] - cam.z);
        float cscale = colorNorm(mesh);
        float aspect = gp.aspect != null && gp.aspect > 0.01f ? gp.aspect : 1f;
        float halfH = GPU_SPRITE_SIZE * 0.5f * visualScale;
        float halfW = halfH * aspect;
        Vec3 rVec = rightV.scale(halfW);
        Vec3 uVec = upV.scale(halfH);
        MaterialRt m = rt.mat;
        wantHardDot = !m.useMainTex;
        setupBlend(m, mc, elapsed);
        wantHardDot = false;
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int q = 0; q < n; q++) {
            int o = q * 12;
            float x = v[o] * sx;
            float y = v[o + 1] * sy;
            float z = v[o + 2] * sz;
            float wx = qm[0] * x + qm[1] * y + qm[2] * z + bx;
            float wy = qm[3] * x + qm[4] * y + qm[5] * z + by;
            float wz = qm[6] * x + qm[7] * y + qm[8] * z + bz;
            float cr = 1f, cg = 1f, cb = 1f, ca = 1f;
            if (cols != null && cols.length >= o + 4) {
                cr = cols[o] * cscale;
                cg = cols[o + 1] * cscale;
                cb = cols[o + 2] * cscale;
                ca = cols[o + 3] * cscale;
            }
            quadAxis(buf, mat, new Vec3(wx, wy, wz), rVec, uVec,
                    clamp(cr), clamp(cg), clamp(cb), clamp(ca),
                    0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f);
        }
        MeshData data = buf.build();
        if (data != null) {
            BufferUploader.drawWithShader(data);
        }
        finishDraw();
    }

    private void renderDeadTrails(Matrix4f mat, Vec3 cam, float elapsed, Minecraft mc) {

    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float clamp(float v) {
        return v < 0 ? 0 : Math.min(v, 1f);
    }

    private static float[] rotate(float[] q, float[] v) {
        float vx = v[0], vy = v[1], vz = v[2];
        float x = q[0], y = q[1], z = q[2], w = q[3];
        float tx = 2 * (y * vz - z * vy);
        float ty = 2 * (z * vx - x * vz);
        float tz = 2 * (x * vy - y * vx);
        return new float[]{vx + w * tx + (y * tz - z * ty),
                vy + w * ty + (z * tx - x * tz),
                vz + w * tz + (x * ty - y * tx)};
    }

    private static float[] mul(float[] a, float[] b) {
        return new float[]{
                a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
                a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
                a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
                a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2]};
    }

    private float[] rotateY(float[] v) {
        return rotate(yawQuat, v);
    }

    private static float[] q4Matrix(float[] q) {
        float x = q[0], y = q[1], z = q[2], w = q[3];
        return new float[]{
                1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w),
                2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w),
                2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)};
    }

    private static float[] qEuler(float rx, float ry, float rz) {
        double cx = Math.cos(rx * 0.5), sx = Math.sin(rx * 0.5);
        double cy = Math.cos(ry * 0.5), sy = Math.sin(ry * 0.5);
        double cz = Math.cos(rz * 0.5), sz = Math.sin(rz * 0.5);
        return new float[]{
                (float) (sx * cy * cz + cx * sy * sz),
                (float) (cx * sy * cz - sx * cy * sz),
                (float) (cx * cy * sz + sx * sy * cz),
                (float) (cx * cy * cz - sx * sy * sz)};
    }

    private static float[] quatFromEuler(float rx, float ry, float rz) {
        return qEuler(rx, ry, rz);
    }

    private static float[] quatFromZTo(float[] d) {
        float len = (float) Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
        if (len < 1e-6f) {
            return new float[]{0, 0, 0, 1};
        }
        float dx = d[0] / len, dy = d[1] / len, dz = d[2] / len;
        if (dz < -0.9999f) {
            return new float[]{1, 0, 0, 0};
        }
        float ax = -dy, ay = dx, az = 0f;
        float w = 1f + dz;
        float n = (float) Math.sqrt(ax * ax + ay * ay + az * az + w * w);
        return new float[]{ax / n, ay / n, az / n, w / n};
    }
}
