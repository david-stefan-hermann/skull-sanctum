package skullsanctum.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import skullsanctum.altar.SanctumDrops;

import java.util.function.Supplier;

/** Every way of breaking a block (by hand, explosion, piston, command) drops its items here: the sanctum's get their mark. */
@Mixin(Block.class)
public abstract class BlockMixin {
    @ModifyArg(method = "popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V"),
            index = 1)
    private static Supplier<ItemEntity> skullsanctum$markPart(Level level, Supplier<ItemEntity> drop, ItemStack stack,
                                                              @Local(argsOnly = true) BlockPos pos) {
        return () -> {
            ItemEntity item = drop.get();
            if (level instanceof ServerLevel serverLevel) SanctumDrops.markIfPart(serverLevel, pos, item);
            return item;
        };
    }
}
