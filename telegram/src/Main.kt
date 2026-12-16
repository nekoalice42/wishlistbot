package me.nekoalice.wishlistbot.telegram

import dev.inmo.tgbotapi.bot.ktor.telegramBot
import dev.inmo.tgbotapi.extensions.api.send.reply
import dev.inmo.tgbotapi.extensions.behaviour_builder.buildBehaviourWithLongPolling
import dev.inmo.tgbotapi.extensions.behaviour_builder.triggers_handling.onCommand
import dev.inmo.tgbotapi.extensions.behaviour_builder.triggers_handling.onText

suspend fun main() {
    val bot = telegramBot(env("BOT_TOKEN"))

    bot.buildBehaviourWithLongPolling {
        onCommand("start") {
            reply(it, "Welcome to my wishlist!")
        }

        onText {
            println("Chat: ${it.chat.id}")
            println("Text: ${it.content.text}")
        }
    }.join()
}
