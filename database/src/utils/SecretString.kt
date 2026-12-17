package me.nekoalice.wishlist.database.utils

@JvmInline
public value class SecretString(public val value: String) {
    override fun toString(): String = "******"
}
