package me.nekoalice.wishlist.database.models

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid
import me.nekoalice.wishlist.core.models.User as CoreUser

@JvmInline
public value class UserId(public val value: Uuid) : CoreUser {
    public constructor(value: String) : this(Uuid.parse(value))

    override fun toString(): String = value.toString()

    companion {
        public fun new(): UserId = UserId(Uuid.generateV7())
    }
}
