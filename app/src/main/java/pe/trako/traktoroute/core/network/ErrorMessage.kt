package pe.trako.traktoroute.core.network

import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toUserMessage(json: Json): String = when (this) {
    is HttpException -> response()?.errorBody()?.string()
        ?.let { body -> runCatching { json.decodeFromString<ErrorResponseDto>(body) }.getOrNull() }
        ?.readableMessage
        ?: "Error ${code()}"
    is IOException -> "No se pudo conectar con el servidor"
    else -> message ?: "Error desconocido"
}