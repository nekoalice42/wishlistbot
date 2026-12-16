package me.nekoalice.wishlist.database.tables

import me.nekoalice.wishlist.database.models.User
import org.jetbrains.exposed.v1.core.dao.id.UuidTable

internal object Users : UuidTable("users", uuidVersion = V7) {
    val platform = enumerationByName<User.Platform>("platform")
    val externalId = text("external_id")

    init {
        uniqueIndex(platform, externalId)
    }
}
