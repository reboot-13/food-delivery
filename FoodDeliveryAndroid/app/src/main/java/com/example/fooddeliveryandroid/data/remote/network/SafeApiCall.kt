package com.example.fooddeliveryandroid.data.remote.network


import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionMonitor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Runnable
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class SafeApiCall @Inject constructor(
    private val connectionMonitor: ConnectionMonitor
) {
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
                code = e.code()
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
}
