package com.rentnow.api.controller;

import com.rentnow.api.dto.*;
import com.rentnow.api.model.BookingStatus;
import com.rentnow.api.security.AuthUser;
import com.rentnow.api.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/media")
class MediaController {
    private final MediaService media;

    MediaController(MediaService media) { this.media = media; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    OtherDtos.Media upload(@RequestParam("file") MultipartFile file, @AuthenticationPrincipal AuthUser user) {
        return new OtherDtos.Media(media.store(file, user));
    }

    @GetMapping("/{name}")
    ResponseEntity<org.springframework.core.io.Resource> get(@PathVariable String name) {
        MediaService.Stored stored = media.load(name);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(stored.contentType()))
                .header("X-Content-Type-Options", "nosniff").body(stored.resource());
    }

    @DeleteMapping("/{name}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String name, @AuthenticationPrincipal AuthUser user) { media.delete(name, user); }
}
