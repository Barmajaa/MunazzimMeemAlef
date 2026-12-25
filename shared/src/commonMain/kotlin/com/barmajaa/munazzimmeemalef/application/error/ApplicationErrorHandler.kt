package com.barmajaa.munazzimmeemalef.application.error

import com.barmajaa.munazzimmeemalef.application.logging.AppLogLevel
import com.barmajaa.munazzimmeemalef.application.logging.AppLogger
import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import kotlinx.coroutines.CancellationException

sealed class ApplicationException(message: String, cause: Throwable) : RuntimeException(message, cause) {
    class OperationFailed(
        val operation: String,
        cause: Throwable,
    ) : ApplicationException("The operation '$operation' failed.", cause)
}

class ApplicationErrorHandler(
    private val logger: AppLogger,
) {
    suspend fun <T> execute(operation: String, action: suspend () -> T): T = try {
        action()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: DomainException) {
        logger.log(AppLogLevel.WARN, TAG, "Business rule rejected: $operation")
        throw exception
    } catch (exception: ApplicationException) {
        logger.log(AppLogLevel.ERROR, TAG, "Application operation failed: $operation", exception)
        throw exception
    } catch (exception: Exception) {
        logger.log(AppLogLevel.ERROR, TAG, "Unexpected failure in: $operation", exception)
        throw ApplicationException.OperationFailed(operation, exception)
    }

    private companion object {
        const val TAG = "ApplicationErrorHandler"
    }
}