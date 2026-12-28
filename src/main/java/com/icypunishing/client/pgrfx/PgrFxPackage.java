package com.icypunishing.client.pgrfx;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public final class PgrFxPackage {

    public String name;
    public String root;
    public float duration;
    public List<EffectSetting> effectSettings = new ArrayList<>();
    public List<Node> nodes = new ArrayList<>();
    public List<Emitter> emitters = new ArrayList<>();
    public List<MeshRenderer> meshRenderers = new ArrayList<>();
    public List<GpuPlayer> gpuPlayers = new ArrayList<>();
    public List<UvController> uvControllers = new ArrayList<>();
    public List<RadialBlur> radialBlurs = new ArrayList<>();
    public List<SceneColor> sceneColors = new ArrayList<>();
    public List<PointLight> pointLights = new ArrayList<>();
    public List<SphereLight> sphereLights = new ArrayList<>();
    public List<Mesh> meshes = new ArrayList<>();
    public List<TextureInfo> textures = new ArrayList<>();
    public Clip clip;
    public transient String effectId;

    public static final class Clip {
        public String name;
        public float stop;
        public List<ClipNode> nodes = new ArrayList<>();
    }

    public static final class ClipNode {
        public int node;
        public List<float[]> active;
        public List<float[]> scaleZ;
        public List<ClipProp> props = new ArrayList<>();
    }

    public static final class ClipProp {
        public String name;
        public int channel;
        public List<float[]> keys = new ArrayList<>();
    }

    public static float evalPoly(List<float[]> keys, float t) {
        if (keys == null || keys.isEmpty()) {
            return 0f;
        }
        float[] cur = keys.get(0);
        for (int i = 0; i < keys.size(); i++) {
            float[] k = keys.get(i);
            if (k[0] <= t + 1e-5f) {
                cur = k;
            } else {
                break;
            }
        }
        float u = t - cur[0];
        if (cur.length < 5) {
            return cur.length > 1 ? cur[1] : 0f;
        }

        float c0 = Float.isFinite(cur[1]) ? cur[1] : 0f;
        float c1 = Float.isFinite(cur[2]) ? cur[2] : 0f;
        float c2 = Float.isFinite(cur[3]) ? cur[3] : 0f;
        float c3 = Float.isFinite(cur[4]) ? cur[4] : 0f;
        float v = ((c0 * u + c1) * u + c2) * u + c3;
        return Float.isFinite(v) ? v : c3;
    }

    public float lifeTime() {
        if (duration > 0) {
            return duration;
        }
        float m = 0;
        for (EffectSetting s : effectSettings) {
            m = Math.max(m, s.lifeTime);
        }
        return m > 0 ? m : 3f;
    }

    public static final class EffectSetting {
        public float delay;
        public float lifeTime;
        public float endAnimTime;
        public boolean containsDistortion;
        public float[] rotation;
    }

    public static final class Node {
        public String name;
        public Integer parent;
        public Vec3 pos;
        public Quat rot;
        public Vec3 scale;
        public boolean active = true;
    }

    public static final class Vec3 {
        public float x, y, z;
    }

    public static final class Quat {
        public float x, y, z, w;
    }

    public static final class Curve {
        public int mode;
        public Float value;
        public List<float[]> keys;
        public List<float[]> minKeys;
        public Float min;
        public Float max;

        public static float evalKeys(List<float[]> ks, float t) {
            if (ks == null || ks.isEmpty()) {
                return 0f;
            }
            if (t <= ks.get(0)[0]) {
                return ks.get(0)[1];
            }
            int n = ks.size();
            for (int i = 1; i < n; i++) {
                float[] b = ks.get(i);
                if (t <= b[0] || i == n - 1) {
                    float[] a = ks.get(i - 1);
                    float dt = b[0] - a[0];
                    float v0 = a.length > 1 && Float.isFinite(a[1]) ? a[1] : 0f;
                    float v1 = b.length > 1 && Float.isFinite(b[1]) ? b[1] : v0;
                    if (dt <= 1e-6f) {
                        return v1;
                    }
                    float s = Math.max(0f, Math.min(1f, (t - a[0]) / dt));
                    float s2 = s * s;
                    float s3 = s2 * s;

                    float outA = a.length > 3 && Float.isFinite(a[3]) ? a[3] : 0f;
                    float inB = b.length > 2 && Float.isFinite(b[2]) ? b[2] : 0f;
                    float h00 = 2 * s3 - 3 * s2 + 1;
                    float h10 = s3 - 2 * s2 + s;
                    float h01 = -2 * s3 + 3 * s2;
                    float h11 = s3 - s2;
                    float v = h00 * v0 + h10 * dt * outA + h01 * v1 + h11 * dt * inB;
                    return Float.isFinite(v) ? v : v0 + (v1 - v0) * s;
                }
            }
            return ks.get(n - 1)[1];
        }

        public float at(float t) {
            return at(t, 0.5f);
        }

        public float at(float t, float rnd) {
            switch (mode) {
                case 1:
                    return keys != null && !keys.isEmpty() ? evalKeys(keys, t) : (value != null ? value : 0f);
                case 2: {
                    float hi = keys != null && !keys.isEmpty() ? evalKeys(keys, t) : (value != null ? value : 0f);
                    float lo = minKeys != null && !minKeys.isEmpty() ? evalKeys(minKeys, t) : hi;
                    return lo + (hi - lo) * rnd;
                }
                case 3: {
                    float lo = min != null ? min : 0f;
                    float hi = max != null ? max : lo;
                    return lo + (hi - lo) * rnd;
                }
                default:
                    return value != null ? value : 0f;
            }
        }

        public float random(Random r) {
            switch (mode) {
                case 1:
                    return keys != null && !keys.isEmpty() ? evalKeys(keys, 0f) : (value != null ? value : 0f);
                case 2: {
                    float hi = keys != null && !keys.isEmpty() ? evalKeys(keys, 0f) : (value != null ? value : 0f);
                    float lo = minKeys != null && !minKeys.isEmpty() ? evalKeys(minKeys, 0f) : hi;
                    return lo + (hi - lo) * r.nextFloat();
                }
                case 3: {
                    float lo = min != null ? min : 0f;
                    float hi = max != null ? max : lo;
                    return lo + (hi - lo) * r.nextFloat();
                }
                default:
                    return value != null ? value : 0f;
            }
        }
    }

    public static final class Gradient {
        public int mode;
        public float[] color;
        public List<float[]> colorKeys;
        public List<float[]> alphaKeys;
        public float[] minColor;
        public float[] maxColor;
        public Gradient min;
        public Gradient max;

        public static float[] sampleKeys(List<float[]> colorKeys, List<float[]> alphaKeys, float t) {
            float[] rgb = {1, 1, 1};
            if (colorKeys != null && !colorKeys.isEmpty()) {
                rgb = sampleColor(colorKeys, t);
            }
            float a = 1f;
            if (alphaKeys != null && !alphaKeys.isEmpty()) {
                a = sampleAlpha(alphaKeys, t);
            }
            return new float[]{rgb[0], rgb[1], rgb[2], a};
        }

        private static float[] sampleColor(List<float[]> ks, float t) {
            if (t <= ks.get(0)[0]) {
                return new float[]{ks.get(0)[1], ks.get(0)[2], ks.get(0)[3]};
            }
            int n = ks.size();
            for (int i = 1; i < n; i++) {
                float[] b = ks.get(i);
                if (t <= b[0] || i == n - 1) {
                    float[] a = ks.get(i - 1);
                    float d = b[0] - a[0];
                    float f = d <= 1e-6f ? 1f : Math.max(0f, Math.min(1f, (t - a[0]) / d));
                    return new float[]{a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f, a[3] + (b[3] - a[3]) * f};
                }
            }
            float[] last = ks.get(n - 1);
            return new float[]{last[1], last[2], last[3]};
        }

        private static float sampleAlpha(List<float[]> ks, float t) {
            if (t <= ks.get(0)[0]) {
                return ks.get(0)[1];
            }
            int n = ks.size();
            for (int i = 1; i < n; i++) {
                float[] b = ks.get(i);
                if (t <= b[0] || i == n - 1) {
                    float[] a = ks.get(i - 1);
                    float d = b[0] - a[0];
                    float f = d <= 1e-6f ? 1f : Math.max(0f, Math.min(1f, (t - a[0]) / d));
                    return a[1] + (b[1] - a[1]) * f;
                }
            }
            return ks.get(n - 1)[1];
        }

        public float[] eval(float t, float rnd) {
            switch (mode) {
                case 1:
                    return sampleKeys(colorKeys, alphaKeys, t);
                case 2: {
                    float[] a = minColor != null ? minColor : new float[]{1, 1, 1, 1};
                    float[] b = maxColor != null ? maxColor : a;
                    return new float[]{a[0] + (b[0] - a[0]) * rnd, a[1] + (b[1] - a[1]) * rnd,
                            a[2] + (b[2] - a[2]) * rnd, a[3] + (b[3] - a[3]) * rnd};
                }
                case 3:
                    if (min != null && max != null) {
                        float[] a = min.eval(t, rnd);
                        float[] b = max.eval(t, rnd);
                        return new float[]{a[0] + (b[0] - a[0]) * rnd, a[1] + (b[1] - a[1]) * rnd,
                                a[2] + (b[2] - a[2]) * rnd, a[3] + (b[3] - a[3]) * rnd};
                    }
                    break;
                default:
                    break;
            }
            if (color != null) {
                return new float[]{color[0], color[1], color[2], color.length > 3 ? color[3] : 1f};
            }
            if (minColor != null) {
                return new float[]{minColor[0], minColor[1], minColor[2], minColor.length > 3 ? minColor[3] : 1f};
            }
            return new float[]{1, 1, 1, 1};
        }

        public float[] randomColor(Random r) {
            return eval(0f, r.nextFloat());
        }
    }

    public static final class Initial {
        public Curve life;
        public Curve speed;
        public Curve size;
        public Curve sizeY;
        public Curve sizeZ;
        public boolean size3D;
        public Gradient color;
        public Curve gravity;
        public Curve rotation;
        public Curve rotationX;
        public Curve rotationY;
        public boolean rotation3D;
        public Float randomizeRotationDirection;
    }

    public static final class Multi {
        public float value;
        public int mode;
        public float spread;
    }

    public static final class Shape {
        public boolean enabled;
        public int type;
        public float angle;
        public float length;
        public Multi radius;
        public Multi arc;
        public float radiusThickness;
        public Vec3 boxThickness;
        public Vec3 pos;
        public Vec3 rot;
        public Vec3 scale;
        public Integer placementMode;
        public Float donutRadius;
        public float randomDirection;
        public float sphericalDirection;
        public float randomPosition;
        public boolean alignToDirection;
        public boolean useMeshColors;
        public Mesh mesh;
    }

    public static final class Emission {
        public boolean enabled;
        public Curve rate;
        public Curve rateOverDistance;
        public List<Burst> bursts = new ArrayList<>();
    }

    public static final class Burst {
        public float t;
        public Curve count;
        public int cycles;
        public float interval;
        public float prob;
    }

    public static final class ColorOver {
        public boolean enabled;
        public Gradient gradient;
    }

    public static final class SizeOver {
        public boolean enabled;
        public Curve curve;
        public Curve x, y, z;
        public boolean separateAxes;
    }

    public static final class RotOver {
        public boolean enabled;
        public boolean separateAxes;
        public Curve x, y, z;
    }

    public static final class VelocityOver {
        public boolean enabled;
        public Curve x, y, z;
        public Curve orbitalX, orbitalY, orbitalZ;
        public Curve orbitalOffsetX, orbitalOffsetY, orbitalOffsetZ;
        public Curve radial;
        public Curve speedModifier;
        public boolean inWorldSpace;
    }

    public static final class LimitVelocity {
        public boolean enabled;
        public Curve x, y, z, magnitude, drag;
        public boolean separateAxis;
        public boolean inWorldSpace;
        public boolean multiplyDragByParticleSize;
        public boolean multiplyDragByParticleVelocity;
        public Float dampen;
    }

    public static final class ForceOver {
        public boolean enabled;
        public Curve x, y, z;
        public boolean inWorldSpace;
        public boolean randomizePerFrame;
    }

    public static final class Noise {
        public boolean enabled;
        public Curve strength, strengthY, strengthZ, scrollSpeed;
        public boolean separateAxes;
        public Float frequency, octaveMultiplier, octaveScale;
        public boolean damping;
        public Integer octaves, quality;
    }

    public static final class Collision {
        public boolean enabled;
        public int type;
        public int collisionMode;
        public Curve dampen, bounce, energyLoss;
        public Float minKillSpeed, maxKillSpeed, radiusScale;
    }

    public static final class Trail {
        public boolean enabled;
        public int mode;
        public float ratio;
        public Curve lifetime;
        public float minVertexDistance;
        public int textureMode;
        public Vec3 textureScale;
        public int ribbonCount;
        public boolean worldSpace;
        public boolean dieWithParticles;
        public boolean sizeAffectsWidth;
        public boolean sizeAffectsLifetime;
        public boolean inheritParticleColor;
        public Gradient colorOverLifetime;
        public Gradient colorOverTrail;
        public Curve widthOverTrail;
    }

    public static final class Uv {
        public boolean enabled;
        public int mode;
        public int timeMode;
        public Float fps;
        public Curve frameOverTime;
        public Curve startFrame;
        public Vec3 speedRange;
        public int tilesX;
        public int tilesY;
        public int animationType;
        public int rowIndex;
        public Float cycles;
        public Integer rowMode;
        public float flipU;
        public float flipV;
    }

    public static final class SubEmitters {
        public boolean enabled;
        public List<SubRef> subs = new ArrayList<>();
    }

    public static final class SubRef {
        public int emitter;
        public int type;
        public float prob = 1f;
        public int props;
    }

    public static final class Render {
        public int mode;
        public Mesh mesh;
        public List<Material> materials = new ArrayList<>();
        public int sortMode;
        public Float sortingFudge;
        public Float minParticleSize, maxParticleSize;
        public Float cameraVelocityScale, velocityScale, lengthScale, normalDirection;
        public Integer renderAlignment;
        public Vec3 pivot;
        public Vec3 flip;
        public boolean allowRoll;
        public boolean rotateWithStretchDirection;
    }

    public static final class Emitter {
        public int node;
        public String name;
        public boolean enabled = true;
        public float length;
        public boolean looping;
        public boolean prewarm;
        public Curve startDelay;
        public int scalingMode;
        public int moveWithTransform;
        public int maxParticles;
        public Initial initial;
        public Shape shape;
        public Emission emission;
        public ColorOver colorOverLifetime;
        public SizeOver sizeOverLifetime;
        public RotOver rotationOverLifetime;
        public VelocityOver velocityOverLifetime;
        public LimitVelocity limitVelocityOverLifetime;
        public ForceOver forceOverLifetime;
        public Noise noise;
        public Collision collision;
        public Trail trail;
        public Uv uv;
        public SubEmitters subEmitters;
        public Render render;
    }

    public static final class Material {
        public String name;
        public String shader;
        public Map<String, TextureInfo> textures;
        public Map<String, Float> floats;
        public Map<String, ColorData> colors;
        public int renderQueue;
        public MaterialState state;

        public TextureInfo tex(String slot) {
            return textures != null ? textures.get(slot) : null;
        }

        public String texName(String slot) {
            TextureInfo t = tex(slot);
            return t != null ? t.name : null;
        }

        public float fl(String key, float def) {
            Float v = floats != null ? floats.get(key) : null;
            return v != null ? v : def;
        }

        public float[] col(String key, float[] def) {
            ColorData c = colors != null ? colors.get(key) : null;
            return c != null ? new float[]{c.r, c.g, c.b, c.a} : def;
        }
    }

    public static final class MaterialState {
        public Float src;
        public Float dst;
        public Float blendMode;
        public Float zwrite;
        public Float ztest;
        public Float cull;
        public Float colorMask;
        public Float alphaTest;
        public Float depthFade;
        public Float depthFadeDistance;
        public Float brightness;
        public Float brightnessR;
        public Float brightnessG;
        public Float brightnessB;
        public Float intensity;
        public Dissolve dissolve;
        public Flow flow;
        public Rim rim;
        public List<String> keywords;
    }

    public static final class Dissolve {
        public boolean enabled;
        public Float threshold;
        public Float softness;
        public Float rotation;
        public Float colorIntensity;
        public Float colorOffset;
    }

    public static final class Flow {
        public boolean enabled;
        public Float intensity;
        public Float mainTexFlowMap;
    }

    public static final class Rim {
        public Float sharpness;
        public Float range;
        public Float inverse;
        public Float advanced;
    }

    public static final class ColorData {
        public float r, g, b, a;
    }

    public static final class Mesh {
        public String name;
        public String file;
        public float[] v;
        public float[] uv;
        public float[] n;
        public float[] c;
        public int[] i;

        public boolean hasColors() {
            return c != null && c.length >= 4;
        }
    }

    public static final class TextureInfo {
        public String name;
        public String file;
        public int w;
        public int h;
        public float[] scale;
        public float[] offset;
    }

    public static final class MeshRenderer {
        public int node;
        public Mesh mesh;
        public List<Material> materials = new ArrayList<>();
        public boolean enabled = true;
        public Float groupDelay;

        public Material mainMaterial() {
            if (materials == null) {
                return null;
            }
            for (Material m : materials) {
                if (m != null) {
                    return m;
                }
            }
            return null;
        }
    }

    public static final class GpuPlayer {
        public int node;
        public String name;
        public float delay;
        public float fps = 60f;
        public boolean loop;
        public float loopInterval;
        public boolean stopAtFinal;
        public int skipFrames;
        public boolean reverse;
        public Float intensity;
        public Float aspect;
        public Material material;
        public List<GpuFrame> frames = new ArrayList<>();
    }

    public static final class GpuFrame {
        public int f;
        public Mesh mesh;
    }

    public static final class UvController {
        public int node;
        public List<Scroller> scrollers = new ArrayList<>();
    }

    public static final class Scroller {
        public String textureName;
        public float[] speed;
        public boolean useCustomScaleOffset;
        public float[] customScaleOffset;
    }

    public static final class RadialBlur {
        public float delay;
        public Integer order;
        public float duration;
        public List<float[]> intensity;
        public List<float[]> radius;
        public float inverseRadius;
        public List<float[]> noiseScale;
        public float directionAngle;
        public Integer directionAngleMode;
        public Integer blurMode;
        public List<float[]> directionAngleCurve;
        public List<float[]> directionIntensity;
    }

    public static final class SceneColor {
        public float delay;
        public Integer order;
        public float duration;
        public float fadeInDuration;
        public float fadeOutDuration;
        public List<float[]> fadeInCurve;
        public List<float[]> fadeOutCurve;
        public List<float[]> gray;
        public Gradient gradient;
        public boolean isLoop;
        public Float loopTime;
    }

    public static final class PointLight {
        public int node;
        public float delay;
        public float time;
        public float radius;
        public float[] color;
        public float intensity;
        public boolean isLoop;
    }

    public static final class SphereLight {
        public float Duration;
        public float Delay;
        public ColorData Color;
        public UnityCurve InnerRadius;
        public Float OutterRadiusMode;
        public Float OutterRadiusConstant;
        public UnityCurve OutterRadius;
        public Float LightIntensityMode;
        public Float IntensityConstant;
        public UnityCurve Intensity;

        public float IsLoop;
    }

    public static final class UnityCurve {
        public List<UnityKey> m_Curve;

        public float at(float t) {
            if (m_Curve == null || m_Curve.isEmpty()) {
                return 0f;
            }
            UnityKey first = m_Curve.get(0);
            if (t <= first.time) {
                return first.value;
            }
            for (int i = 1; i < m_Curve.size(); i++) {
                UnityKey b = m_Curve.get(i);
                if (t <= b.time) {
                    UnityKey a = m_Curve.get(i - 1);
                    float dt = b.time - a.time;
                    if (dt <= 1e-6f) {
                        return b.value;
                    }
                    float s = (t - a.time) / dt;
                    float s2 = s * s;
                    float s3 = s2 * s;
                    return (2 * s3 - 3 * s2 + 1) * a.value + (s3 - 2 * s2 + s) * a.inSlope * dt
                            + (-2 * s3 + 3 * s2) * b.value + (s3 - s2) * b.inSlope * dt;
                }
            }
            return m_Curve.get(m_Curve.size() - 1).value;
        }
    }

    public static final class UnityKey {
        public float time;
        public float value;
        public float inSlope;
        public float outSlope;
    }

    private static final Gson GSON = new Gson();

    public static PgrFxPackage load(String effectId) {
        ResourceLocation loc = ResourceLocation.fromNamespaceAndPath("icypunishing",
                "pgrfx/" + effectId + "/effect.json");
        Minecraft mc = Minecraft.getInstance();
        Optional<Resource> res = mc.getResourceManager().getResource(loc);
        if (res.isEmpty()) {
            return null;
        }
        try (InputStream in = res.get().open()) {
            String s = new String(in.readAllBytes(), StandardCharsets.UTF_8);

            if (s.indexOf("Infinity") >= 0) {
                s = s.replace("-Infinity", "0").replace("Infinity", "0");
            }
            JsonObject obj = JsonParser.parseString(s).getAsJsonObject();
            PgrFxPackage pkg = GSON.fromJson(obj, PgrFxPackage.class);
            if (pkg != null) {
                pkg.effectId = effectId;
            }
            return pkg;
        } catch (Exception e) {
            com.icypunishing.IcyPunishing.LOGGER.error("failed to load pgr fx {}", effectId, e);
            return null;
        }
    }
}
