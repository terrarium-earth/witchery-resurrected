package net.msrandom.witchery.dreams.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.msrandom.witchery.config.WitcheryConfigOptions;
import net.msrandom.witchery.dreams.WitcheryDreams;
import net.msrandom.witchery.dreams.block.BlockDreamWeaver;
import net.msrandom.witchery.tags.CreatureTrait;
import net.msrandom.witchery.tags.CreatureTraits;

import java.util.List;

public class TileEntityDreamWeaver extends BlockEntity {
    public static final ResourceKey<CreatureTrait> NIGHT_CREATURE = CreatureTrait.key(WitcheryDreams.identifier("night_creature"));
    private boolean buffIfDay;
    private boolean buffIfNight;

    public TileEntityDreamWeaver(BlockPos pos, BlockState state) {
        super(DreamBlockEntities.getDreamWeaver(), pos, state);
    }

    public static void update(Level level, BlockPos pos, BlockState state, TileEntityDreamWeaver weaver) {
        if (weaver.buffIfDay || weaver.buffIfNight) {
            boolean day = level.isDay();
            if ((weaver.buffIfDay && day) || (weaver.buffIfNight && !day)) {
                boolean isDream = true;
                boolean isEnhanced = false;
                BlockPos searchStart = pos.offset(-5, -5, -5);
                BlockPos searchEnd = pos.offset(5, 5, 5);
                for (BlockPos potentialOtherWeaver : BlockPos.betweenClosed(searchStart, searchEnd)) {
                    if (potentialOtherWeaver.equals(pos)) {
                        continue;
                    }

                    final Block block = level.getBlockState(potentialOtherWeaver).getBlock();

                    if (((BlockDreamWeaver) block).getModifier().orElse(null) == BlockDreamWeaver.Modifier.CAUSES_NIGHTMARES) {
                        isDream = false;

                        if (isEnhanced) {
                            break;
                        }
                    } else if (((BlockDreamWeaver) block).getModifier().orElse(null) == BlockDreamWeaver.Modifier.ENHANCED_DREAMS) {
                        isEnhanced = true;

                        if (!isDream) {
                            break;
                        }
                    }
                }

                AABB bounds = AABB.encapsulatingFullBlocks(searchStart, searchEnd);
                List<Player> list = level.getEntitiesOfClass(Player.class, bounds);
                for (Player player : list) {
                    boolean nightCreature = CreatureTraits.hasCreatureTrait(player, NIGHT_CREATURE);

                    if (day == nightCreature) {
                        ((BlockDreamWeaver) state.getBlock()).applyEffect(player, isDream, isEnhanced);
                    }
                }
            }

            weaver.buffIfNight = false;
            weaver.buffIfDay = false;
        }

        if (areAllPlayersAsleep(level)) {
            weaver.buffIfDay = !level.isDay();
            weaver.buffIfNight = !weaver.buffIfDay;
        }
    }

    private static boolean areAllPlayersAsleep(Level world) {
        // TODO Use gamerule or integrate with existing sleeping percentage gamerule?
        int remainingPlayersNeeded = Mth.floor(WitcheryConfigOptions.getSleepingBuffRequirement() * 0.01f * world.players().size());

        for (Player player : world.players()) {
            if (player.isSleeping() && --remainingPlayersNeeded <= 0) {
                return true;
            }
        }

        return false;
    }
}
