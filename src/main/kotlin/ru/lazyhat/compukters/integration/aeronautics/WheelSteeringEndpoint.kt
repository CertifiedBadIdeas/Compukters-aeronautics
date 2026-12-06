// Copyright 2026 Vsevolod Petrov (lazyhat). Licensed under Apache-2.0.
package ru.lazyhat.compukters.integration.aeronautics

import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity
import ru.lazyhat.compukters.api.addon.minecraft.CompuktersLeasedPeripheralEndpoint
import ru.lazyhat.compukters.api.addon.minecraft.CompuktersPeripheralContract

interface WheelSteeringAccess {
    fun setProgramSteering(signal: Int?)

    fun steeringAngle(): Double
}

internal class WheelSteeringEndpoint(
    private val mount: WheelMountBlockEntity,
    private val reachable: () -> Boolean,
) : CompuktersLeasedPeripheralEndpoint {
    private val control = mount as WheelSteeringAccess
    override val identity: Any get() = mount
    private var driving = false

    override fun valid(): Boolean = !mount.isRemoved && reachable()

    override fun acquire() = Unit

    fun steer(signal: Int) {
        require(signal in -15..15) { "Wheel steering input must be between -15 and 15" }
        control.setProgramSteering(signal)
        driving = true
    }

    fun angle(): Double = Math.toDegrees(control.steeringAngle())

    override fun release() {
        if (driving) control.setProgramSteering(null)
        driving = false
    }

    companion object {
        val contract =
            CompuktersPeripheralContract(
                "aeronautics:wheel_steering",
                "wheel_steering",
                "aeronautics.offroad.WheelSteering",
            ) { location ->
                if (!location.level.hasChunkAt(location.position)) {
                    null
                } else {
                    (location.level.getBlockEntity(location.position) as? WheelMountBlockEntity)
                        ?.takeUnless { it.isRemoved }
                        ?.let { mount ->
                            WheelSteeringEndpoint(mount) {
                                location.level.hasChunkAt(location.position) &&
                                    location.level.getBlockEntity(location.position) === mount && location.isReachable()
                            }
                        }
                }
            }
    }
}
