package com.example.zombieapoc;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ZombieMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        ZombieMod.TYPES.forEach((kind, type) -> e.registerEntityRenderer(type.get(), ctx -> new Renderer(ctx, kind)));
    }

    private static class Renderer extends ZombieRenderer {
        private final Kind kind;
        private final ResourceLocation texture;

        Renderer(EntityRendererProvider.Context ctx, Kind kind) {
            super(ctx);
            this.kind = kind;
            this.texture = new ResourceLocation(ZombieMod.ID, "textures/entity/" + kind.id + ".png");
            this.shadowRadius = 0.5f * kind.scale;
        }

        @Override
        public ResourceLocation getTextureLocation(Zombie z) { return texture; }

        @Override
        protected void scale(Zombie z, PoseStack ps, float partial) {
            ps.scale(kind.scale, kind.scale, kind.scale);
        }
    }
}
