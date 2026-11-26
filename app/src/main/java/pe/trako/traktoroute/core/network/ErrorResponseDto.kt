package pe.trako.traktoroute.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val code: String? = null,
    val message: String? = null,
    val details: String? = null,
    val error: String? = null,
){
    val readableMessage: String
        get() = details ?: message ?: error ?: "Error desconocido"
}