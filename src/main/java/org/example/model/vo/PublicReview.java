package org.example.model.vo;

import java.time.LocalDateTime;

/** A review without personal information of the author, safe to show to others. */
public record PublicReview(String authorAlias, int rating, String comment, LocalDateTime createdAt) {
}
