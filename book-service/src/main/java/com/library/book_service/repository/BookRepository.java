
package com.library.book_service.repository;

import com.library.book_service.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);
    boolean existsByCategoryId(Long categoryId);

    @Query("""
            select b from Book b
            where lower(b.title) like lower(concat('%', :title, '%'))
              and lower(b.author) like lower(concat('%', :author, '%'))
              and (:categoryId is null or b.category.id = :categoryId)
            order by b.title
            """)
    List<Book> search(@Param("title") String title,
                      @Param("author") String author,
                      @Param("categoryId") Long categoryId);
}