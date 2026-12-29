
package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TodoRequest(

        @NotBlank(message = "Todo title cannot be empty")
        @Size(min = 3, max = 100,
                message = "Title must contain 3 to 100 characters")
        String title,

        boolean completed

) {
}
