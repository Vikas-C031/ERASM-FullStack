package com.erasm.controller;

import com.erasm.dto.request.HoursRequest;
import com.erasm.security.CustomUserDetails;
import com.erasm.service.TimeEntryService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TimeEntryController {
    private final TimeEntryService times;

    @GetMapping("/me/timesheets")
    public List<TimeEntryService.Entry> mine(@AuthenticationPrincipal CustomUserDetails actor) {
        return times.list(actor.getEmployeeId());
    }

    @PostMapping("/me/timesheets")
    @ResponseStatus(HttpStatus.CREATED)
    public TimeEntryService.Entry create(@AuthenticationPrincipal CustomUserDetails actor,
                                          @Valid @RequestBody HoursRequest dto) {
        return times.createEntry(actor.getEmployeeId(), dto);
    }

    @PutMapping("/me/timesheets/{id}")
    public TimeEntryService.Entry update(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails actor,
                                         @Valid @RequestBody HoursRequest dto) {
        return times.updateEntry(id, actor.getEmployeeId(), dto);
    }

    @DeleteMapping("/me/timesheets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails actor) {
        times.deleteEntry(id, actor.getEmployeeId());
    }

    @GetMapping("/dashboard/hours")
    public List<TimeEntryService.Summary> report(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return times.report(start,end);
    }
}
