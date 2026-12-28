package com.icypunishing.client.pgrfx;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.icypunishing.IcyPunishing;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class PgrFxTextures {

    private static final ResourceLocation MANIFEST =
            ResourceLocation.fromNamespaceAndPath("icypunishing", "pgrfx_textures.json");

    private static Map<String, String> index;
    private static boolean loaded;

    private PgrFxTextures() {
    }

    public static String sharedHash(String effectId, String texName) {
        ensureLoaded();
        return index == null ? null : index.get(effectId + "/" + texName);
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        loaded = true;
        index = new HashMap<>();
        try {
            Optional<Resource> res = mc.getResourceManager().getResource(MANIFEST);
            if (res.isEmpty()) {
                return;
            }
            try (InputStream in = res.get().open()) {
                String s = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject obj = JsonParser.parseString(s).getAsJsonObject();
                for (Map.Entry<String, com.google.gson.JsonElement> e : obj.entrySet()) {
                    if (e.getValue().isJsonPrimitive()) {
                        index.put(e.getKey(), e.getValue().getAsString());
                    }
                }
            }
        } catch (Exception ex) {
            IcyPunishing.LOGGER.warn("[PgrFx] failed to load pgrfx texture index", ex);
        }
    }
}
