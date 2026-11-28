package pe.trako.traktoroute.core.network

import retrofit2.HttpException
import retrofit2.Response

// Para endpoints que responden 204 sin body: Response<Unit> no lanza error en 4xx/5xx,
// así que lo lanzamos aquí para que toUserMessage() lea el mensaje del backend
fun Response<Unit>.orThrow() {
    if (!isSuccessful) throw HttpException(this)
}