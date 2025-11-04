package mcp.mobius.waila.mixin;

import mcp.mobius.waila.mixed.IShearable;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.MangroveLeavesBlock;
import net.minecraft.block.SeagrassBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.CobwebBlock;
import org.spongepowered.asm.mixin.Mixin;


@Mixin({
    PlantBlock.class,
    LeavesBlock.class,
    MangroveLeavesBlock.class,
    SeagrassBlock.class,
    ShortPlantBlock.class,
    VineBlock.class,
    CobwebBlock.class})
public class ShearableBlocksMixin implements IShearable {

}
