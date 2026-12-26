package com.example.mymod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;

public class SeatEntity extends Entity {

    // Высота, на которой игрок сидит над точкой сиденья.
    // Если сидеть слишком низко или высоко, поменяйте это число.
    public static final double SEAT_HEIGHT = 0.35D;

    private BlockPos seatPos;

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvisible(true);
    }

    public static boolean isSeatBlock(BlockState state) {
        return state.getBlock() instanceof SlabBlock || state.getBlock() instanceof StairBlock;
    }

    public void setSeatPos(BlockPos pos) {
        this.seatPos = pos;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            return;
        }
        // Если игрок встал, сиденье больше не нужно
        if (!this.isVehicle()) {
            this.discard();
            return;
        }
        // Если полублок или ступеньку сломали, высаживаем игрока
        if (this.seatPos == null || !isSeatBlock(this.level.getBlockState(this.seatPos))) {
            this.ejectPassengers();
            this.discard();
        }
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("SeatPos")) {
            this.seatPos = BlockPos.of(tag.getLong("SeatPos"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.seatPos != null) {
            tag.putLong("SeatPos", this.seatPos.asLong());
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.0D;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
}
