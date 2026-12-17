package me.nekoalice.wishlist.database.utils

internal fun envOrNull(key: String): String? = System.getenv(key)
