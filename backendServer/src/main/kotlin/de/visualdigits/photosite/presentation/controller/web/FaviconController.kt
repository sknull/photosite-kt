package de.visualdigits.photosite.presentation.controller.web

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import java.net.URI

@Controller
class FaviconController(
) {

    @GetMapping("/favicon.ico")
    fun favicon(): ResponseEntity<Void> {
        return ResponseEntity
            .status(HttpStatus.FOUND)
            .location(URI.create("/resources/favicon.ico")) // Pfad anpassen
            .build()
    }
}
