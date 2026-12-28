package com.icypunishing.client.pgrfx;

import com.icypunishing.client.IcyPunishingClient;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30C;
import org.slf4j.Logger;

public final class PgrFxPost {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int BLOOM_LEVELS = 5;

    private static final float BLOOM_THRESHOLD = 1.0f;
    private static final float BLOOM_KNEE = 0.5f;
    private static final float BLOOM_STRENGTH = 0.34f;

    private static final float BLOOM_UPSAMPLE_WEIGHT = 0.82f;

    private static final float TONEMAP_EXPOSURE = 1.55f;

    private static TextureTarget depthCopy;
    private static TextureTarget sceneCopy;
    private static TextureTarget distortTarget;
    private static int hdrW, hdrH;
    private static boolean softEnabled;
    private static boolean hdrActive;
    private static boolean loggedSoft;
    private static boolean loggedHdr;
    private static boolean loggedMissing;

    private static final Rt[] CHAIN = new Rt[BLOOM_LEVELS];

    private PgrFxPost() {
    }

    public static boolean softParticlesEnabled() {
        return softEnabled;
    }

    public static void prepareDepth(RenderTarget main) {
        softEnabled = false;
        if (main == null || main.width <= 0 || main.height <= 0) {
            return;
        }
        if (depthCopy == null) {
            depthCopy = new TextureTarget(main.width, main.height, true, false);
        } else if (depthCopy.width != main.width || depthCopy.height != main.height) {
            depthCopy.resize(main.width, main.height, false);
        }
        depthCopy.copyDepthFrom(main);
        main.bindWrite(false);
        int depthTex = depthCopy.getDepthTextureId();
        if (depthTex <= 0) {
            return;
        }
        RenderSystem.setShaderTexture(4, depthTex);
        softEnabled = true;
        if (!loggedSoft) {
            loggedSoft = true;
            LOGGER.info("PGR soft particles enabled, depth texture {}", depthTex);
        }
    }

    public static boolean beginHdr(RenderTarget main) {
        hdrActive = false;
        if (main == null || main.width <= 0 || main.height <= 0) {
            return false;
        }
        int depthTex = depthCopy != null ? depthCopy.getDepthTextureId() : 0;
        int attachDepth = main.getDepthTextureId();
        if (!PgrHdrTarget.ensure(main.width, main.height, attachDepth)) {
            return false;
        }
        PgrHdrTarget.bind();
        GlStateManager._viewport(0, 0, main.width, main.height);
        RenderSystem.clearColor(0f, 0f, 0f, 0f);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, false);
        hdrW = main.width;
        hdrH = main.height;
        hdrActive = true;
        if (!loggedHdr) {
            loggedHdr = true;
            LOGGER.info("PGR HDR target ready {}x{} depth={}", main.width, main.height, depthTex);
        }
        return true;
    }

    public static void endHdr(RenderTarget main) {
        if (main == null) {
            return;
        }
        main.bindWrite(false);
        GlStateManager._viewport(0, 0, main.width, main.height);
    }

    public static void bindHdr() {
        if (!hdrActive || !PgrHdrTarget.ready()) {
            return;
        }
        PgrHdrTarget.bind();
        GlStateManager._viewport(0, 0, hdrW, hdrH);
    }

    public static void beginDistort(RenderTarget main) {
        if (main == null || main.width <= 0 || main.height <= 0) {
            return;
        }
        if (distortTarget == null) {
            distortTarget = new TextureTarget(main.width, main.height, false, false);
            distortTarget.setFilterMode(GL11.GL_LINEAR);
        } else if (distortTarget.width != main.width || distortTarget.height != main.height) {
            distortTarget.destroyBuffers();
            distortTarget = new TextureTarget(main.width, main.height, false, false);
            distortTarget.setFilterMode(GL11.GL_LINEAR);
        }
        distortTarget.bindWrite(true);
        GlStateManager._viewport(0, 0, main.width, main.height);
        RenderSystem.clearColor(0f, 0f, 0f, 0f);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, false);
    }

    private static float pendingSlashAlpha;
    private static float pendingSlashProgress;
    private static float pendingSlashAngle;

    public static void setScreenSlash(float alpha, float progress, float angleRad) {
        pendingSlashAlpha = alpha;
        pendingSlashProgress = progress;
        pendingSlashAngle = angleRad;
    }

    public static void resolve(RenderTarget main, float[] rb, float[] sc, float gray, float[] light, float vignette, float env, float[] cam) {
        float slashAlpha = pendingSlashAlpha;
        float slashProgress = pendingSlashProgress;
        float slashAngle = pendingSlashAngle;
        pendingSlashAlpha = 0f;
        if (!hdrActive || main == null || main.width <= 0 || main.height <= 0) {
            hdrActive = false;
            return;
        }
        hdrActive = false;
        ShaderInstance down = IcyPunishingClient.PGR_BLOOM_DOWN;
        ShaderInstance up = IcyPunishingClient.PGR_BLOOM_UP;
        ShaderInstance tonemap = IcyPunishingClient.PGR_TONEMAP;
        if (down == null || up == null || tonemap == null || !PgrHdrTarget.ready()) {
            if (!loggedMissing) {
                loggedMissing = true;
                LOGGER.warn("PGR post shaders unavailable: down={}, up={}, tonemap={}",
                        down != null, up != null, tonemap != null);
            }
            return;
        }

        int w = main.width;
        int h = main.height;

        if (sceneCopy == null) {
            sceneCopy = new TextureTarget(w, h, false, false);
            sceneCopy.setFilterMode(GL11.GL_LINEAR);
        } else if (sceneCopy.width != w || sceneCopy.height != h) {
            sceneCopy.destroyBuffers();
            sceneCopy = new TextureTarget(w, h, false, false);
            sceneCopy.setFilterMode(GL11.GL_LINEAR);
        }
        GlStateManager._glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, sceneCopy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h,
                GL30C.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);

        RenderSystem.disableScissor();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();

        int srcTex = PgrHdrTarget.colorTexture();
        for (int i = 0; i < BLOOM_LEVELS; i++) {
            if (CHAIN[i] == null) {
                CHAIN[i] = new Rt();
            }
            int cw = Math.max(1, w >> (i + 1));
            int ch = Math.max(1, h >> (i + 1));
            CHAIN[i].ensure(cw, ch);
            CHAIN[i].bind();
            bind(down, cw, ch);
            setFloat(down, "FirstPass", i == 0 ? 1f : 0f);
            setFloat(down, "Threshold", BLOOM_THRESHOLD);
            setFloat(down, "Knee", BLOOM_KNEE);
            RenderSystem.setShaderTexture(0, srcTex);
            drawQuad(cw, ch);
            srcTex = CHAIN[i].tex;
        }

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_ONE, GL11.GL_ONE);
        for (int i = BLOOM_LEVELS - 2; i >= 0; i--) {
            Rt lower = CHAIN[i + 1];
            Rt target = CHAIN[i];
            target.bind();
            bind(up, target.width, target.height);
            setFloat(up, "Weight", BLOOM_UPSAMPLE_WEIGHT);
            RenderSystem.setShaderTexture(0, lower.tex);
            drawQuad(target.width, target.height);
        }
        RenderSystem.disableBlend();

        main.bindWrite(true);
        GlStateManager._viewport(0, 0, w, h);
        RenderSystem.disableBlend();
        bind(tonemap, w, h);
        float rbStrength = rb != null && rb.length >= 3 ? rb[0] : 0f;
        float rbRadius = rb != null && rb.length >= 3 ? rb[1] : 0.2f;
        float rbNoise = rb != null && rb.length >= 3 ? rb[2] : 0f;
        setFloat(tonemap, "BloomStrength", BLOOM_STRENGTH);
        setFloat(tonemap, "Exposure", TONEMAP_EXPOSURE);
        setFloat(tonemap, "RadialBlur", Math.min(2.0f, Math.abs(rbStrength)));
        setFloat(tonemap, "RadialBlurRadius", rbRadius);
        setFloat(tonemap, "RadialBlurNoise", rbNoise);
        setFloat(tonemap, "Gray", Math.max(0f, Math.min(1f, gray)));
        setFloat(tonemap, "Vignette", Math.max(0f, Math.min(1f, vignette)));
        if (tonemap.getUniform("DarkenColor") != null) {
            float r = sc != null && sc.length >= 4 ? sc[0] : 0f;
            float g = sc != null && sc.length >= 4 ? sc[1] : 0f;
            float b = sc != null && sc.length >= 4 ? sc[2] : 0f;
            float a = sc != null && sc.length >= 4 ? sc[3] : 0f;
            tonemap.getUniform("DarkenColor").set(r, g, b, a);
        }
        float envC = Math.max(0f, Math.min(1f, env));
        setFloat(tonemap, "Contrast", 1f + 0.14f * envC);
        setFloat(tonemap, "Saturation", 1f + 0.12f * envC);
        setFloat(tonemap, "SlashAlpha", slashAlpha);
        setFloat(tonemap, "SlashProgress", slashProgress);
        setFloat(tonemap, "SlashAngle", slashAngle);
        if (tonemap.getUniform("LightPosWS") != null) {
            if (light != null && light.length >= 8) {
                tonemap.getUniform("LightPosWS").set(light[0], light[1], light[2], light[3]);
                tonemap.getUniform("LightColor").set(light[4], light[5], light[6], 1f);
                setFloat(tonemap, "LightRadius", Math.max(0.1f, light[7]));
            } else {
                tonemap.getUniform("LightPosWS").set(0f, 0f, 0f, 0f);
                tonemap.getUniform("LightColor").set(0f, 0f, 0f, 1f);
            }
        }
        if (cam != null && cam.length >= 13) {
            tonemap.getUniform("CamBasisR").set(cam[0], cam[1], cam[2], cam[3]);
            tonemap.getUniform("CamBasisU").set(cam[4], cam[5], cam[6], cam[7]);
            tonemap.getUniform("CamBasisF").set(cam[8], cam[9], cam[10], 0f);
            tonemap.getUniform("DepthParams").set(cam[11], cam[12], 0f, 0f);
        }
        RenderSystem.setShaderTexture(0, sceneCopy.getColorTextureId());
        RenderSystem.setShaderTexture(1, PgrHdrTarget.colorTexture());
        RenderSystem.setShaderTexture(2, CHAIN[0].tex);
        RenderSystem.setShaderTexture(3, distortTarget != null ? distortTarget.getColorTextureId() : 0);
        RenderSystem.setShaderTexture(4, depthCopy != null ? depthCopy.getDepthTextureId() : 0);
        drawQuad(w, h);

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
    }

    private static void bind(ShaderInstance shader, int w, int h) {
        RenderSystem.setShader(() -> shader);
        var size = shader.getUniform("OutSize");
        if (size != null) {
            size.set((float) w, (float) h);
        }
    }

    private static void setFloat(ShaderInstance shader, String name, float value) {
        var uniform = shader.getUniform(name);
        if (uniform != null) {
            uniform.set(value);
        }
    }

    private static void drawQuad(int w, int h) {
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX);
        buf.addVertex(0f, 0f, 0f).setUv(0f, 0f);
        buf.addVertex(w, 0f, 0f).setUv(1f, 0f);
        buf.addVertex(w, h, 0f).setUv(1f, 1f);
        buf.addVertex(0f, h, 0f).setUv(0f, 1f);
        MeshData data = buf.build();
        if (data != null) {
            BufferUploader.drawWithShader(data);
        }
    }

    private static final class Rt {
        int fbo = -1;
        int tex = -1;
        int width;
        int height;

        void ensure(int w, int h) {
            if (fbo > 0 && width == w && height == h) {
                return;
            }
            if (fbo > 0) {
                GlStateManager._glDeleteFramebuffers(fbo);
                fbo = -1;
            }
            if (tex > 0) {
                GlStateManager._deleteTexture(tex);
                tex = -1;
            }
            tex = GlStateManager._genTexture();
            GlStateManager._bindTexture(tex);
            GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, GL30C.GL_RGBA16F, w, h, 0,
                    GL11.GL_RGBA, GL11.GL_FLOAT, null);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            fbo = GlStateManager.glGenFramebuffers();
            GlStateManager._glBindFramebuffer(GL30C.GL_FRAMEBUFFER, fbo);
            GlStateManager._glFramebufferTexture2D(GL30C.GL_FRAMEBUFFER, GL30C.GL_COLOR_ATTACHMENT0,
                    GL11.GL_TEXTURE_2D, tex, 0);
            width = w;
            height = h;
        }

        void bind() {
            GlStateManager._glBindFramebuffer(GL30C.GL_FRAMEBUFFER, fbo);
            GlStateManager._viewport(0, 0, width, height);
        }
    }
}
