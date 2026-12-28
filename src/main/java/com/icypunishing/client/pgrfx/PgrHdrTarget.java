package com.icypunishing.client.pgrfx;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30C;

final class PgrHdrTarget {

    private static int fbo = -1;
    private static int tex = -1;
    private static int width;
    private static int height;

    private PgrHdrTarget() {
    }

    static boolean ensure(int w, int h, int depthTex) {
        if (fbo > 0 && width == w && height == h) {
            if (depthTex > 0) {
                attachDepth(depthTex);
            }
            return true;
        }
        destroy();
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
        if (depthTex > 0) {
            attachDepth(depthTex);
        }
        return true;
    }

    private static void attachDepth(int depthTex) {
        GlStateManager._glBindFramebuffer(GL30C.GL_FRAMEBUFFER, fbo);
        GlStateManager._glFramebufferTexture2D(GL30C.GL_FRAMEBUFFER, GL30C.GL_DEPTH_ATTACHMENT,
                GL11.GL_TEXTURE_2D, depthTex, 0);
    }

    static void bind() {
        GlStateManager._glBindFramebuffer(GL30C.GL_FRAMEBUFFER, fbo);
    }

    static int colorTexture() {
        return tex;
    }

    static boolean ready() {
        return fbo > 0 && tex > 0;
    }

    static void destroy() {
        if (fbo > 0) {
            GlStateManager._glDeleteFramebuffers(fbo);
            fbo = -1;
        }
        if (tex > 0) {
            GlStateManager._deleteTexture(tex);
            tex = -1;
        }
        width = 0;
        height = 0;
    }
}
