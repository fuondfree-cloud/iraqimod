package com.iraqimod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

public class IraqiModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(IraqiMod.SEAT, SeatRenderer::new);
        for (Item item : new Item[]{IraqiMod.CHIPS, IraqiMod.CAN, IraqiMod.CARTON, IraqiMod.CAKE}) {
            // تقدم حركة الفتح من 0 إلى 1
            ModelPredicateProviderRegistry.register(item, IraqiMod.id("opening"), (stack, world, entity, seed) -> {
                if (entity == null || !entity.isUsingItem() || entity.getActiveItem() != stack) return 0f;
                int max = stack.getMaxUseTime(entity);
                return (max - entity.getItemUseTimeLeft()) / (float) max;
            });
        }
    }

    private static class SeatRenderer extends EntityRenderer<SeatEntity> {
        SeatRenderer(EntityRendererFactory.Context context) { super(context); }

        @Override
        public Identifier getTexture(SeatEntity entity) { return Identifier.ofVanilla("textures/misc/white.png"); }
    }
}
