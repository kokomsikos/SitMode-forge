package com.example.mymod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MyMod.MODID)
public class SeatEvents {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (event.getFace() != Direction.UP) return;

        Level level = event.getLevel();
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (!SeatEntity.isSeatBlock(state)) return;
        // Если игрок держит блок, он хочет его поставить, а не сесть
        if (event.getItemStack().getItem() instanceof BlockItem) return;
        if (player.isPassenger()) return;

        // Над полублоком должно быть свободно
        BlockPos above = pos.above();
        if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) return;

        // Отменяем обычное действие (например, установку блока) и на клиенте, и на сервере
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (level.isClientSide) return;

        Vec3 hit = event.getHitVec().getLocation();

        SeatEntity seat = new SeatEntity(MyMod.SEAT.get(), level);
        seat.setPos(pos.getX() + 0.5D, hit.y + SeatEntity.SEAT_HEIGHT, pos.getZ() + 0.5D);
        seat.setSeatPos(pos);
        level.addFreshEntity(seat);
        player.startRiding(seat, true);
    }
}
