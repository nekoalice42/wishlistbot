package me.nekoalice.wishlist.core.models.id

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

@JvmInline
public value class WishReservationId(public val value: Uuid) {
    override fun toString(): String = value.toString()

    companion {
        public fun new(): WishReservationId = WishReservationId(Uuid.generateV7())
    }
}
