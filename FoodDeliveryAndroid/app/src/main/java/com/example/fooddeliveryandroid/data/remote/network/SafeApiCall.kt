package com.example.fooddeliveryandroid.data.remote.network


import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionMonitor
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class SafeApiCall @Inject constructor(
    private val connectionMonitor: ConnectionMonitor
) {
    private val gson = Gson()

    suspend operator fun <T> invoke(apiCall: suspend () -> T) : NetworkResult<T> {
        return try {
            val result = apiCall()
            connectionMonitor.onConnectionRestored()
            NetworkResult.Success(result)
        } catch (e: CancellationException){
            throw e
        } catch (e: HttpException){
            connectionMonitor.onConnectionRestored()
            NetworkResult.Error(
                exception = e,
                code = e.code(),
                apiCode = readApiCode(e)
            )
        }
        catch (e: IOException) {
            connectionMonitor.onConnectionLost()
            NetworkResult.Error(e)
        }
        catch (e: Exception) {
            NetworkResult.Error(e)
        }
    }

    private fun readApiCode(exception: HttpException): String? {
        val body = exception.response()?.errorBody() ?: return null
        val error = try {
            body.use { gson.fromJson(it.charStream(), ApiError::class.java) }
        } catch (_: JsonParseException) {
            return null
        } catch (_: IOException) {
            return null
        } ?: return null

        // Older servers only include the error description.
        return error.code ?: when (error.error) {
            "Delivery is unavailable for this address" -> "DELIVERY_UNAVAILABLE"
            else -> null
        }
    }

    private class ApiError(val code: String?, val error: String?)
}
