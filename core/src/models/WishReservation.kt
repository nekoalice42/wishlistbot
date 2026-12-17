package me.nekoalice.wishlist.core.models

import me.nekoalice.wishlist.core.models.id.WishReservationId
import kotlin.time.Instant

public class WishReservation(
    /** User who reserved the wish. */
    public val user: User,

    /** Timestamp of the reservation. */
    public val timestamp: Instant,

    initialQuantity: UInt = 1u,

    initialState: WishReservationState = Reserved,

    /** Unique reservation identifier. */
    public val id: WishReservationId = WishReservationId.new(),
) {
    /** Quantity of the wish reserved. Defaults to 1. */
    public var quantity: UInt = initialQuantity
        internal set(value) {
            require(value > 0u) { "Quantity must be greater than 0" }
            field = value
        }

    /** State of the reservation. */
    public var state: WishReservationState = initialState
        internal set

    init {
        require(initialQuantity > 0u) { "Quantity must be greater than 0" }
    }
}
