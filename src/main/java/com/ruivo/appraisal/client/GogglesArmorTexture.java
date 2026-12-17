package com.ruivo.appraisal.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.ruivo.appraisal.item.AppraiserGoggles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.Tickable;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class GogglesArmorTexture extends AbstractTexture implements Tickable {
    private static final ResourceLocation TEXTURE = AppraiserGoggles.LAYER.texture(false);
    private static final ResourceLocation SHEET = TEXTURE.withPath(path -> path.replace(".png", "_scan.png"));
    private static final int WIDTH = 64;
    private static final int HEIGHT = 32;

    private NativeImage image;
    private List<Frame> frames = List.of();
    private int frame;
    private int elapsed;

    static void register() {
        Minecraft.getInstance().getTextureManager().register(TEXTURE, new GogglesArmorTexture());
    }

    @Override
    public void load(ResourceManager resources) throws IOException {
        var animated = resources.getResource(SHEET);
        var resource = animated.isPresent() ? animated.get() : resources.getResourceOrThrow(TEXTURE);
        List<Frame> next = new ArrayList<>();
        if (animated.isPresent()) {
            resource.metadata().getSection(AnimationMetadataSection.SERIALIZER)
                    .ifPresent(metadata -> metadata.forEachFrame((index, time) -> next.add(new Frame(index, time))));
        } else {
            next.add(new Frame(0, 1));
        }
        NativeImage pixels;
        try (var stream = resource.open()) {
            pixels = NativeImage.read(stream);
        }
        if (pixels.getWidth() != WIDTH || pixels.getHeight() % HEIGHT != 0 || next.isEmpty()
                || next.stream().anyMatch(f -> f.index() < 0 || f.index() >= pixels.getHeight() / HEIGHT || f.time() <= 0)) {
            pixels.close();
            throw new IOException("Invalid goggles armor animation");
        }
        if (RenderSystem.isOnRenderThreadOrInit()) {
            apply(pixels, next);
        } else {
            RenderSystem.recordRenderCall(() -> apply(pixels, next));
        }
    }

    private void apply(NativeImage pixels, List<Frame> next) {
        close();
        image = pixels;
        frames = next;
        frame = 0;
        elapsed = 0;
        TextureUtil.prepareImage(getId(), WIDTH, HEIGHT);
        upload();
    }

    @Override
    public void tick() {
        if (frames.size() < 2 || ++elapsed < frames.get(frame).time()) {
            return;
        }
        int previous = frames.get(frame).index();
        frame = (frame + 1) % frames.size();
        elapsed = 0;
        if (frames.get(frame).index() != previous) {
            upload();
        }
    }

    private void upload() {
        bind();
        image.upload(0, 0, 0, 0, frames.get(frame).index() * HEIGHT, WIDTH, HEIGHT, false, false, false, false);
    }

    @Override
    public void close() {
        if (image != null) {
            image.close();
            image = null;
        }
        frames = List.of();
    }

    private record Frame(int index, int time) {
    }
}
