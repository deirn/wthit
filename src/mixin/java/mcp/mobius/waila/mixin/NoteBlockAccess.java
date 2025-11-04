package mcp.mobius.waila.mixin;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.block.NoteBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NoteBlock.class)
public interface NoteBlockAccess {

    @Invoker("getCustomSound")
    Identifier wthit_getCustomSoundId(World world, BlockPos pos);

}
