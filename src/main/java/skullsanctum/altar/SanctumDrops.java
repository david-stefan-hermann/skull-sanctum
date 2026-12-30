package skullsanctum.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import skullsanctum.SkullSanctum;

import java.util.HashSet;
import java.util.Set;

/**
 * What falls out of a sanctum that is taken apart is no offering. Drops of blocks broken beside an altar carry a mark
 * (an entity tag, so it is saved), and altar and tank leave marked items alone. Once picked up they are ordinary items
 * again and burn when they are thrown in.
 */
public final class SanctumDrops {
    private static final String MARK = "skullsanctum.part";
    /** Everything a broken block drops this close to an altar belongs to its sanctum. */
    private static final int REACH = SanctumPattern.BOX - 1;
    /** The shrine's own blocks count from further away: an explosion gathers equal drops in one place and scatters them. */
    private static final int BLAST_REACH = 16;
    private static Set<Item> parts;

    private SanctumDrops() {
    }

    public static boolean isMarked(ItemEntity item) {
        return item.entityTags().contains(MARK);
    }

    /** Marks {@code item}, which a block broken at {@code pos} just dropped, when it comes from a sanctum. */
    public static void markIfPart(ServerLevel level, BlockPos pos, ItemEntity item) {
        ItemStack stack = item.getItem();
        if (stack.is(SkullSanctum.SOUL)) return; // souls find their way back into a tank
        if (altarWithin(level, pos, parts().contains(stack.getItem()) ? BLAST_REACH : REACH)) item.addTag(MARK);
    }

    /** What the blocks of the suggested shrine and the three that make a sanctum drop. */
    private static Set<Item> parts() {
        if (parts == null) {
            Set<Item> items = new HashSet<>();
            for (Block block : SacrificialAltarBlockEntity.bill().keySet()) items.add(block.asItem());
            items.add(SkullSanctum.SACRIFICIAL_ALTAR_ITEM);
            items.add(Items.GOLD_NUGGET); // gilded blackstone, now and then
            parts = items;
        }
        return parts;
    }

    /** Whether an altar, awake or not, stands within {@code reach} blocks along every axis; loads no chunks. */
    private static boolean altarWithin(ServerLevel level, BlockPos pos, int reach) {
        for (int x = SectionPos.blockToSectionCoord(pos.getX() - reach); x <= SectionPos.blockToSectionCoord(pos.getX() + reach); x++) {
            for (int z = SectionPos.blockToSectionCoord(pos.getZ() - reach); z <= SectionPos.blockToSectionCoord(pos.getZ() + reach); z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var entry : chunk.getBlockEntities().entrySet()) {
                    BlockPos at = entry.getKey();
                    if (Math.abs(at.getX() - pos.getX()) <= reach && Math.abs(at.getY() - pos.getY()) <= reach
                            && Math.abs(at.getZ() - pos.getZ()) <= reach && entry.getValue() instanceof SacrificialAltarBlockEntity) return true;
                }
            }
        }
        return false;
    }
}
