/* Copyright 2026 Vsevolod Petrov (lazyhat). Licensed under Apache-2.0. */
package ru.lazyhat.compukters.integration.aeronautics.mixin;

import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.lazyhat.compukters.integration.aeronautics.WheelSteeringAccess;

@Pseudo
@Mixin(targets = "dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity", remap = false)
public abstract class WheelMountSteeringMixin implements WheelSteeringAccess {
    @Shadow protected abstract double getChasingYaw();
    @Unique private Integer compukters$programSteering;

    @Override public void setProgramSteering(Integer signal) { compukters$programSteering = signal; }
    @Override public double steeringAngle() { return getChasingYaw(); }

    // Substitute the two sources only inside steering. Offroad retains smoothing, suspension and client sync.
    @Redirect(method = "getSteeringSignal", at = @At(value = "INVOKE", target =
        "Lnet/minecraft/world/level/Level;getSignal(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)I"), require = 2)
    private int compukters$steeringInput(Level level, BlockPos source, Direction side) {
        Integer steering = compukters$programSteering;
        if (steering == null) return level.getSignal(source, side);
        BlockState mount = level.getBlockState(source.relative(side.getOpposite()));
        Direction facing = mount.getValue(WheelMountBlock.HORIZONTAL_FACING);
        return side == facing.getClockWise() ? Math.max(0, steering) : Math.max(0, -steering);
    }
}
