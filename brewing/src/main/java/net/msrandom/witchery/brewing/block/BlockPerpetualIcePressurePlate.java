package net.msrandom.witchery.brewing.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.msrandom.witchery.init.items.WitcheryEquipmentItems;

public class BlockPerpetualIcePressurePlate extends PressurePlateBlock {
    public BlockPerpetualIcePressurePlate(BlockSetType type, BlockBehaviour.Properties properties) {
        super(type, properties);
    }

    @Override
    protected int getSignalStrength(Level world, BlockPos pos) {
        for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, TOUCH_AABB.move(pos))) {
            if (!EntitySelector.NO_SPECTATORS.test(entity)) {
                continue;
            }

            if (entity.isIgnoringBlockTriggers()) {
                continue;
            }

            if (entity.getItemBySlot(EquipmentSlot.FEET).getItem() == WitcheryEquipmentItems.getIcySlippers()) {
                return 15;
            }
        }

        return 0;
    }
}
