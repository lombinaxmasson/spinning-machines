package com.rotarycraft.addon.rotary.material;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CompostItem extends Item {

    public CompostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BonemealableBlock growable)
                || !growable.isValidBonemealTarget(level, pos, state)) {
            return super.useOn(context);
        }
        if (level.isClientSide) {
            BoneMealItem.addGrowthParticles(level, pos, 15);
            return InteractionResult.SUCCESS;
        }
        if (!growable.isBonemealSuccess(level, level.getRandom(), pos, state)) {
            return InteractionResult.PASS;
        }
        growable.performBonemeal((ServerLevel) level, level.getRandom(), pos, state);
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
