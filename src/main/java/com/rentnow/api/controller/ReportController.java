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
@RequestMapping("/api")
class ReportController {
    private final ReportService reports;

    ReportController(ReportService reports) { this.reports = reports; }

    @GetMapping("/complexes/{id}/reports/dashboard")
    OtherDtos.Dashboard dashboard(@PathVariable UUID id, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                  @AuthenticationPrincipal AuthUser user) {
        return reports.dashboard(id, date, user);
    }

    @GetMapping("/complexes/{id}/reports/occupancy")
    OtherDtos.Occupancy occupancy(@PathVariable UUID id, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                  @AuthenticationPrincipal AuthUser user) {
        return reports.occupancy(id, from, to, user);
    }

    @GetMapping("/admin/reports/ranking")
    List<OtherDtos.RankingEntry> ranking(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reports.ranking(date);
    }
}
