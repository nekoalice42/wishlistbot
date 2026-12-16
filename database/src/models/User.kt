package me.nekoalice.wishlist.database.models

public data class User(
    val platform: Platform,
    val externalId: String,
    val id: UserId,
) {
    public enum class Platform {
        Telegram,
        ;
    }
}
