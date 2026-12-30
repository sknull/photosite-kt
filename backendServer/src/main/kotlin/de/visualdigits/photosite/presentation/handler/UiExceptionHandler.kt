package de.visualdigits.photosite.presentation.handler

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.ui.Model
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@ControllerAdvice
class UiExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(Exception::class)
    fun handleUiException(
        ex: Exception,
        request: HttpServletRequest,
        response: HttpServletResponse,
        model: Model
    ): String {
        val status: HttpStatusCode = when (ex) {
            is ErrorResponse -> ex.statusCode // u. a. NoResourceFoundException, ResponseStatusException
            is MethodArgumentTypeMismatchException -> HttpStatus.BAD_REQUEST
            else -> HttpStatus.INTERNAL_SERVER_ERROR
        }
        response.status = status.value()

        if (status.is5xxServerError) {
            log.error("Unexpected error while calling UI: ${ex.message}", ex)
        } else {
            log.warn("$status for ${request.requestURI}") // ohne Stacktrace, wegen der Bots
        }

        model.addAttribute("language", "de")
        model.addAttribute("errortitle", "An error occurred")
        model.addAttribute(
            "errormessage",
            if (status.value() == 404) "Page not found." else "The request could not be processed."
        )
        model.addAttribute("path", request.requestURI)

        return "error"    }
}
