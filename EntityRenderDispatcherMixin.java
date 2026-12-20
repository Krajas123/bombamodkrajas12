package pl.twojnick.bombamod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.twojnick.bombamod.FakeBomb;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void bomba$hide(Entity entity, Frustum frustum, double x, double y, double z,
                            CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PlayerEntity p
            && p != MinecraftClient.getInstance().player
            && FakeBomb.shouldHide(p)) {
            cir.setReturnValue(false);
        }
    }
}
