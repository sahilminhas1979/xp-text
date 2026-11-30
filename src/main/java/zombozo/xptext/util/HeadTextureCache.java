package zombozo.xptext.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import zombozo.xptext.XpTextMod;

/**
 * Downloads player-head images from a skin website and turns them into game
 * textures.
 *
 * <p>Mojang has no public "username to head image" endpoint, so the images come
 * from a skin site such as mc-heads.net, minotar.net or crafatar.com.</p>
 *
 * <p>Downloads happen on a small daemon thread pool. The {@link DynamicTexture} is
 * always registered on the render thread (textures touch OpenGL state), while the
 * HUD simply asks {@link #getOrRequest(String)} every frame - that call never
 * blocks, it just returns {@code null} until the image has arrived.</p>
 */
public final class HeadTextureCache {

    private static final String USER_AGENT = "XPTextCustomizer/1.0 (Minecraft Fabric client mod)";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    /** How long to wait before retrying a URL that previously failed. */
    private static final long RETRY_COOLDOWN_MILLIS = 30_000L;

    private final Map<String, HeadTexture> loaded = new ConcurrentHashMap<>();
    private final Map<String, Long> failedAt = new ConcurrentHashMap<>();
    private final Set<String> inFlight = ConcurrentHashMap.newKeySet();

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(REQUEST_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final ExecutorService workers = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "xptext-head-downloader");
        thread.setDaemon(true);
        return thread;
    });

    /** A registered head texture plus the pixel size of the source image. */
    public record HeadTexture(Identifier id, int width, int height) {
    }

    /**
     * Returns the texture for {@code url}, starting a background download when it is
     * not available yet. Never blocks and never throws.
     */
    public HeadTexture getOrRequest(String url) {
        if (url == null) {
            return null;
        }
        HeadTexture texture = this.loaded.get(url);
        if (texture != null) {
            return texture;
        }
        Long failedAt = this.failedAt.get(url);
        if (failedAt != null && System.currentTimeMillis() - failedAt < RETRY_COOLDOWN_MILLIS) {
            return null;
        }
        if (!this.inFlight.add(url)) {
            // A download for this URL is already running.
            return null;
        }
        this.workers.execute(() -> this.fetch(url));
        return null;
    }

    /** Releases every registered texture (used by {@code /xptext head reset}). */
    public void releaseAll() {
        Minecraft minecraft = Minecraft.getInstance();
        this.loaded.forEach((url, texture) -> {
            if (minecraft != null) {
                minecraft.getTextureManager().release(texture.id());
            }
        });
        this.loaded.clear();
        this.failedAt.clear();
    }

    private void fetch(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "image/png,image/*;q=0.8")
                    .GET()
                    .build();
            HttpResponse<byte[]> response = this.http.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode());
            }
            this.upload(url, NativeImage.read(response.body()));
        } catch (Exception e) {
            this.failedAt.put(url, System.currentTimeMillis());
            this.inFlight.remove(url);
            XpTextMod.LOGGER.warn("Could not download player head from {}: {}", url, e.toString());
        }
    }

    private void upload(String url, NativeImage image) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            image.close();
            this.inFlight.remove(url);
            return;
        }
        // Texture creation needs the render thread / a live GL context.
        minecraft.execute(() -> {
            try {
                Identifier id = Identifier.fromNamespaceAndPath(XpTextMod.MOD_ID,
                        "heads/" + Integer.toHexString(url.hashCode()));
                minecraft.getTextureManager().register(id, new DynamicTexture(() -> "xptext head " + url, image));
                this.loaded.put(url, new HeadTexture(id, image.getWidth(), image.getHeight()));
                XpTextMod.LOGGER.info("Player head ready: {}", url);
            } catch (Throwable t) {
                image.close();
                this.failedAt.put(url, System.currentTimeMillis());
                XpTextMod.LOGGER.warn("Could not register player head from {}: {}", url, t.toString());
            } finally {
                this.inFlight.remove(url);
            }
        });
    }
}