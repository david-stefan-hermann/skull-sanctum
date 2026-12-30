package skullsanctum.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import skullsanctum.altar.SanctumDrops;

/** A sanctum's part on the ground and the same item thrown in as an offering stay two stacks: only one of them burns. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "tryToMerge", at = @At("HEAD"), cancellable = true)
    private void skullsanctum$keepApart(ItemEntity other, CallbackInfo info) {
        if (SanctumDrops.isMarked((ItemEntity) (Object) this) != SanctumDrops.isMarked(other)) info.cancel();
    }
}
