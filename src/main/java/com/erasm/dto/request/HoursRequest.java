package com.erasm.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record HoursRequest(
        @NotNull @PastOrPresent LocalDate workDate,
        @NotNull @Positive @Max(24) @Digits(integer=2,fraction=2) BigDecimal totalHours,
        @NotNull @PositiveOrZero @Digits(integer=2,fraction=2) BigDecimal billableHours,
        @NotNull @PositiveOrZero @Digits(integer=2,fraction=2) BigDecimal benchHours) {}
