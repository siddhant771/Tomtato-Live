
package com.tomato.live.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SupportRequest(

        @NotNull
        Long orderId,

        @NotBlank
        @Size(max = 1000)
        String question

) {
}
