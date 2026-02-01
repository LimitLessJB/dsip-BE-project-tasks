package com.dsip.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DsipExecutionRequestDto {

    @JsonProperty("execution_date")
    @NotNull(message = "Execution date is required")
    @PastOrPresent(message = "Execution date cannot be in the future")
    @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING, pattern = "yyyy-M-d")
    private LocalDate executionDate;

    @JsonProperty("lock_in_percentage")
    @NotNull(message = "Lock-in percentage is required")
    private Integer lockInPercentage;

    @JsonProperty("conviction_override")
    @NotNull(message = "Conviction override is required")
    private Integer convictionOverride;

    @JsonProperty("executed_amount")
    @NotNull(message = "Executed amount is required")
    private Integer executedAmount;

    @JsonProperty("execution_price")
    @NotNull(message = "Execution price is required")
    private BigDecimal executionPrice;
}
