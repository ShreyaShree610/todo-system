
package org.example.dto;

public record TodoResponse(
        Long id,
        String title,
        boolean completed
) {
}
