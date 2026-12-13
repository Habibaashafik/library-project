
package com.library.book_service.repository;

import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.enums.BookCopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    List<BookCopy> findByBookIdOrderById(Long bookId);
    boolean existsByBookIdAndStatus(Long bookId, BookCopyStatus status);
    long countByBookId(Long bookId);
    long countByBookIdAndStatus(Long bookId, BookCopyStatus status);
    void deleteByBookId(Long bookId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update BookCopy c set c.status = :to where c.id = :id and c.status = :from")
    int changeStatus(@Param("id") Long id,
                     @Param("from") BookCopyStatus from,
                     @Param("to") BookCopyStatus to);
}