package com.progwml6.natura.world.worldgen.trees.overworld;

import java.util.Set;

import com.google.common.collect.ImmutableSet;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockRedSandstone;
import net.minecraft.block.BlockSandStone;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStone;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Keeps generated redwoods from growing into buildings and other trees. */
final class RedwoodClearance
{
    private static final int MARGIN = 2;
    private static final int HEIGHT = 32;

    private static final Set<Material> BUILDING_MATERIALS = ImmutableSet.of(Material.WOOD, Material.GLASS, Material.CLOTH, Material.IRON, Material.CARPET);

    private static final Set<Class<? extends Block>> BUILDING_SHAPES = ImmutableSet.of(BlockStairs.class, BlockSlab.class, BlockWall.class, BlockFence.class, BlockPane.class, BlockTorch.class, BlockLadder.class);

    private static final Set<Block> BUILDING_BLOCKS = ImmutableSet.of(
        Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.STONEBRICK, Blocks.BRICK_BLOCK, Blocks.NETHER_BRICK, Blocks.RED_NETHER_BRICK,
        Blocks.QUARTZ_BLOCK, Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR, Blocks.END_BRICKS, Blocks.CONCRETE);

    private static final Set<BlockStone.EnumType> POLISHED_STONE = ImmutableSet.of(BlockStone.EnumType.GRANITE_SMOOTH, BlockStone.EnumType.DIORITE_SMOOTH, BlockStone.EnumType.ANDESITE_SMOOTH);

    // Modded bricks and decorative stone cannot be listed one by one, but their names follow these patterns
    private static final String[] MODDED_BUILDING_NAMES = { "brick", "chiseled", "polished", "pillar", "tile" };

    private RedwoodClearance()
    {
    }

    static boolean isClear(World world, BlockPos ground, int treeHeight)
    {
        int radius = trunkRadius(treeHeight) + MARGIN;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++)
        {
            for (int dz = -radius; dz <= radius; dz++)
            {
                if (dx * dx + dz * dz > radius * radius + radius) continue;
                for (int dy = 1; dy <= HEIGHT; dy++)
                {
                    pos.setPos(ground.getX() + dx, ground.getY() + dy, ground.getZ() + dz);
                    if (isObstacle(world, pos)) return false;
                }
            }
        }
        return true;
    }

    private static int trunkRadius(int treeHeight)
    {
        return treeHeight > 120 ? 6 : treeHeight > 100 ? 5 : 4;
    }

    // Terrain may rise into the trunk on slopes, so only blocks that belong to buildings or other trees count
    private static boolean isObstacle(World world, BlockPos pos)
    {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block.isAir(state, world, pos)) return false;
        return BUILDING_MATERIALS.contains(state.getMaterial())
            || BUILDING_BLOCKS.contains(block)
            || block.isLeaves(state, world, pos)
            || block.isWood(world, pos)
            || block.hasTileEntity(state)
            || hasBuildingShape(block)
            || isCraftedVariant(state)
            || hasModdedBuildingName(block);
    }

    private static boolean hasBuildingShape(Block block)
    {
        for (Class<? extends Block> shape : BUILDING_SHAPES)
        {
            if (shape.isInstance(block)) return true;
        }
        return false;
    }

    // The plain variants of these blocks generate naturally
    private static boolean isCraftedVariant(IBlockState state)
    {
        Block block = state.getBlock();
        if (block == Blocks.STONE) return POLISHED_STONE.contains(state.getValue(BlockStone.VARIANT));
        if (block == Blocks.SANDSTONE) return state.getValue(BlockSandStone.TYPE) != BlockSandStone.EnumType.DEFAULT;
        if (block == Blocks.RED_SANDSTONE) return state.getValue(BlockRedSandstone.TYPE) != BlockRedSandstone.EnumType.DEFAULT;
        return false;
    }

    private static boolean hasModdedBuildingName(Block block)
    {
        ResourceLocation name = block.getRegistryName();
        if (name == null || "minecraft".equals(name.getNamespace())) return false;
        for (String part : MODDED_BUILDING_NAMES)
        {
            if (name.getPath().contains(part)) return true;
        }
        return false;
    }
}
