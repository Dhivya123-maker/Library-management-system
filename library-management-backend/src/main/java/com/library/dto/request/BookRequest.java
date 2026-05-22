package com.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BookRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 255, message = "Author must not exceed 255 characters")
    private String author;

    @NotBlank(message = "ISBN is required")
    @Size(max = 20, message = "ISBN must not exceed 20 characters")
    private String isbn;

    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;

    @NotNull(message = "Total copies is required")
    @Min(value = 0, message = "Total copies must be >= 0")
    private Integer totalCopies;

    @Min(value = 0, message = "Available copies must be >= 0")
    private Integer availableCopies;

    @Size(max = 50, message = "Shelf location must not exceed 50 characters")
    private String shelfLocation;
}
