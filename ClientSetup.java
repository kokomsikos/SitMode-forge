package com.example.mymod;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MyMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MyMod.SEAT.get(), InvisibleSeatRenderer::new);
    }

    public static class InvisibleSeatRenderer extends EntityRenderer<SeatEntity> {

        public InvisibleSeatRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(SeatEntity entity, float yaw, float partialTicks,
                           PoseStack poseStack, MultiBufferSource buffer, int light) {
            // Ничего не рисуем: сиденье невидимо
        }

        @Override
        public ResourceLocation getTextureLocation(SeatEntity entity) {
            return new ResourceLocation("minecraft", "textures/block/stone.png");
        }
    }
}
