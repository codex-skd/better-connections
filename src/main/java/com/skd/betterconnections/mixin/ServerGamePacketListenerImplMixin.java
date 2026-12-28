package com.skd.betterconnections.mixin;

import com.skd.betterconnections.MixedSlabBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Forge does not pass the player to the pick block hook, so the targeted half of a mixed slab is resolved here.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow(remap = false)
    public ServerPlayer player;

    @ModifyVariable(method = "handlePickItemFromBlock", at = @At("STORE"), ordinal = 0, remap = false)
    private ItemStack betterConnections$pickTargetedHalf(ItemStack picked, ServerboundPickItemFromBlockPacket packet) {
        Level level = this.player.level();
        BlockPos pos = packet.pos();
        if (!(level.getBlockState(pos).getBlock() instanceof MixedSlabBlock)) {
            return picked;
        }
        return MixedSlabBlock.getTargetedHalf(level, pos, this.player).getCloneItemStack(level, pos, false);
    }
}
