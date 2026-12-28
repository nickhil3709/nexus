package com.nexus.transaction;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotBlank @Size(max = 100) String referenceId,
        @NotBlank @Size(max = 34) String sourceAccount,
        @NotBlank @Size(max = 34) String destinationAccount,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotBlank @Size(max = 20) String transactionType
) {
}