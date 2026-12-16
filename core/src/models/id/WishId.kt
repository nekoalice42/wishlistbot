package me.nekoalice.wishlist.core.models.id

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

@JvmInline
public value class WishId(public val value: Uuid) {
    override fun toString(): String = value.toString()

    companion {
        public fun new(): WishId = WishId(Uuid.generateV7())
    }
}
