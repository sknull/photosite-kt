package de.visualdigits.photosite.domain.service

import de.visualdigits.photosite.domain.data.model.photosite.Photosite
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.apache.tika.metadata.Metadata
import org.apache.tika.metadata.TikaCoreProperties
import org.apache.tika.parser.AutoDetectParser
import org.springframework.stereotype.Service
import org.springframework.web.util.UriUtils
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.UnsupportedEncodingException
import java.nio.file.Files
import java.nio.file.Paths

@Service
class ResourceService() {

    private val ALLOWED_FILES = listOf("resources", ".well-known")

    private val root = Photosite.rootDirectory.canonicalFile.toPath()

    fun getResource(
        request: HttpServletRequest,
        response: HttpServletResponse
    ) {
        val requestUri = getRequestUri(request)
        val file = root.resolve(requestUri.removePrefix("/")).normalize()
        val allowed = ALLOWED_FILES.any { file.startsWith(root.resolve(it)) }

        if (!allowed || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND)
            return
        }

        response.contentType = detectMimeType(file.toFile())
        Files.copy(file, response.outputStream)
    }

    private fun getRequestUri(request: HttpServletRequest): String {
        var uri = ""
        try {
            uri = UriUtils.decode(request.requestURI.removePrefix(request.contextPath), request.characterEncoding)
        } catch (_: UnsupportedEncodingException) {
            // ignore
        }
        return uri
    }

    private fun detectMimeType(file: File): String {
        var mimeType = "text/plain"
        try {
            FileInputStream(file).use { `is` ->
                BufferedInputStream(`is`).use { bis ->
                    val parser = AutoDetectParser()
                    val detector = parser.detector
                    val md = Metadata()
                    md.add(TikaCoreProperties.RESOURCE_NAME_KEY, file.getName())
                    val mediaType = detector.detect(bis, md)
                    mimeType = mediaType.toString()
                }
            }
        } catch (_: IOException) {
            // ignore
        }
        return mimeType
    }
}
