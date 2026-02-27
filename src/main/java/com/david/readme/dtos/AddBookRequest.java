package com.david.readme.dtos;

import com.david.readme.models.Book;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AddBookRequest(
        String title,
        String author,
        String slug,
        String description,
        BigDecimal price,
        Integer stock,
        LocalDateTime publishedAt,
        String category
) {

}
