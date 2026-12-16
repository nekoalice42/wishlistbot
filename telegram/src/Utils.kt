package me.nekoalice.wishlistbot.telegram

fun env(key: String) = System.getenv(key) ?: error("Environment variable $key is not set")
