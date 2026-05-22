package com.library.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books",
        indexes = {
                @Index(name = "idx_books_isbn", columnList = "isbn"),
                @Index(name = "idx_books_title", columnList = "title"),
                @Index(name = "idx_books_author", columnList = "author")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column
    private String category;

    @Column(name = "total_copies", nullable = false)
    private Integer totalCopies;

    @Column(name = "available_copies", nullable = false)
    private Integer availableCopies;

    @Column(name = "shelf_location", length = 50)
    private String shelfLocation;

//    @Column(nullable = false)
//    private Boolean deleted = false;
        @Builder.Default
        @Column(nullable = false)
        private Boolean deleted = false;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Transaction> transactions = new ArrayList<>();

    public boolean hasAvailableCopies() {
        return availableCopies != null && availableCopies > 0;
    }

    public void decrementAvailableCopies() {
        if (!hasAvailableCopies()) {
            throw new IllegalStateException("No available copies to decrement");
        }
        this.availableCopies--;
    }

    public void incrementAvailableCopies() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("Available copies cannot exceed total copies");
        }
        this.availableCopies++;
    }
}
