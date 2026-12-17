package me.nekoalice.wishlist.database.utils

@RequiresOptIn(
    message = "This symbol is intended to use in tests only.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
internal annotation class OnlyForTests
