package com.naotendo.polkedex.util

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

/** "mr-mime" -> "Mr Mime" */
fun String.toDisplayName(): String =
    split('-', ' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }

/** Extrai o ID do final de uma URL da PokéAPI (".../pokemon/25/" -> 25). */
fun String.extractResourceId(): Int = trimEnd('/').substringAfterLast('/').toInt()

/** try/catch que NÃO engole CancellationException (importante para coroutines). */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "We couldn’t reach the Pokédex servers. Check your connection and try again."
    is HttpException -> "The Pokédex server answered with an error (${code()}). Try again in a moment."
    else -> "Something unexpected happened while loading data."
}
