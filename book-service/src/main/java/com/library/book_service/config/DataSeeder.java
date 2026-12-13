
package com.library.book_service.config;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.Category;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import com.library.book_service.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categories;
    private final BookRepository books;
    private final BookCopyRepository copies;
    private final boolean enabled;

    public DataSeeder(CategoryRepository categories, BookRepository books,
                      BookCopyRepository copies,
                      @Value("${library.seed.enabled:true}") boolean enabled) {
        this.categories = categories;
        this.books = books;
        this.copies = copies;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || categories.count() > 0 || books.count() > 0) {
            return;
        }

        Category programming = categories.save(new Category("Programming"));
        Category fiction = categories.save(new Category("Fiction"));
        Category science = categories.save(new Category("Science"));

        add("Java Basics", "John Smith", "1001", programming, 2);
        add("Python Guide", "David Lee", "1002", programming, 3);
        add("Clean Code", "Robert Martin", "1003", programming, 2);

        add("Harry Potter", "J.K. Rowling", "2001", fiction, 3);
        add("The Hobbit", "J.R.R. Tolkien", "2002", fiction, 2);

        add("Space and Stars", "Mark Brown", "3001", science, 2);
        add("The Human Body", "Anna White", "3002", science, 1);

        log.info("Seeded {} categories, {} books and {} copies",
                categories.count(), books.count(), copies.count());
    }

    private void add(String title, String author, String isbn,
                     Category category, int numberOfCopies) {
        Book book = books.save(new Book(title, author, isbn, category));

        for (int i = 0; i < numberOfCopies; i++) {
            copies.save(new BookCopy(book));
        }
    }
}
