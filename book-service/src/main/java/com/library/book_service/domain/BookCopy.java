package com.library.book_service.domain;

import com.library.book_service.domain.enums.BookCopyStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "book_copies")
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookCopyStatus status = BookCopyStatus.AVAILABLE;

    protected BookCopy() {
    }

    public BookCopy(Book book) {
        this.book = book;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public BookCopyStatus getStatus() { return status; }

    public void setStatus(BookCopyStatus status) {
        this.status = status;
    }
}
