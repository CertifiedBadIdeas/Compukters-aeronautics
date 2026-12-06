// Copyright 2026 Vsevolod Petrov (lazyhat). Licensed under Apache-2.0.
package aeronautics.offroad

import ru.lazyhat.compukters.api.contracts.GuestCall
import ru.lazyhat.compukters.api.contracts.GuestDevice
import ru.lazyhat.compukters.api.contracts.IntRange

@GuestDevice("aeronautics:wheel_steering", bindings = "WheelSteeringBindings")
interface WheelSteering {
    /** Sets the signed native steering input of the wheel mount. Zero centers the wheel. */
    @GuestCall(binding = "wheelSteer")
    fun steer(
        @IntRange(min = -15, max = 15) signal: Int,
    ): Unit

    /** The current deflection from the mount's neutral heading in degrees. */
    @GuestCall(binding = "wheelSteeringAngle")
    fun angle(): Double

    /** Returns the mount to redstone control. Program termination also releases it. */
    @GuestCall(binding = "wheelSteeringClose")
    fun close(): Unit
}
