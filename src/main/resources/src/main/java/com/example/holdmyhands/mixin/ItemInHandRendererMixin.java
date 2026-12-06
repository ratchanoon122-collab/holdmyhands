package com.example.holdmyhands.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Shadow
    protected abstract void renderPlayerArm(PoseStack poseStack, SubmitNodeCollector collector,
                                            int light, float equippedProgress, float swingProgress,
                                            HumanoidArm arm);

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void holdmyhands$drawArm(AbstractClientPlayer player, float partialTicks, float pitch,
                                     InteractionHand hand, float swingProgress, ItemStack stack,
                                     float equippedProgress, PoseStack poseStack,
                                     SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (stack.isEmpty() || stack.is(Items.FILLED_MAP) || player.isInvisible()) return;

        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm()
                : player.getMainArm().getOpposite();

        poseStack.pushPose();
        this.renderPlayerArm(poseStack, collector, light, equippedProgress, swingProgress, arm);
        poseStack.popPose();
    }
}
