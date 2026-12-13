# Books Service (port 8082, Eureka name `book-service`)

Identity comes from headers `X-User-Id` / `X-User-Role` (MEMBER | LIBRARIAN | ADMIN), set by the API Gateway.
Model: class diagram **CD-02-Book-Service** (Book 1 --- 0..* BookCopy; `category` is a text attribute of Book).

## Endpoints (through the gateway: `/api/books/**`)
| Method & path | Role | CD-02 method | What it does |
|---|---|---|---|
| GET `/api/books` | any | `getAllBooks` | All books with copy counts (available or not) |
| GET `/api/books?keyword=` | any | `searchBooks` | One keyword matched against title, author, ISBN and category |
| GET `/api/books/{id}` | any | `getBookById` | One book with `totalCopies`, `availableCopies`, `available` |
| GET `/api/books/{id}/availability` | any | `checkAvailability` | `true` if the book has an AVAILABLE copy |
| POST `/api/books` `{"title","author","isbn","category","description"?}` | LIBRARIAN | `addBook` | Add book (409 duplicate ISBN) |
| PUT `/api/books/{id}` | LIBRARIAN | `updateBook` | Update book |
| DELETE `/api/books/{id}` | LIBRARIAN | `deleteBook` | Delete book and its copies (409 if a copy is BORROWED) |
| GET `/api/books/{bookId}/copies` | any | | Copies of a book |
| POST `/api/books/{bookId}/copies` `{"barcode","shelfLocation"?}` | LIBRARIAN | `addBookCopy` | Add one AVAILABLE copy (barcode required, 409 duplicate) |
| GET `/api/books/copies/{id}` | any | | Copy `{id, bookId, status, barcode, shelfLocation}` (used by Loan Service) |
| PUT `/api/books/copies/{id}` `{"barcode","shelfLocation"?}` | LIBRARIAN | `updateBookCopy` | Update barcode / shelf location (never the status) |
| DELETE `/api/books/copies/{id}` | LIBRARIAN | `deleteBookCopy` | Remove copy (409 if borrowed) |
| POST `/api/books/copies/{id}/borrow` | LIBRARIAN | `borrowCopy` | AVAILABLE -> BORROWED, atomic, 409 if not available (called by Loan Service) |
| POST `/api/books/copies/{id}/return` | LIBRARIAN | `returnCopy` | BORROWED -> AVAILABLE, idempotent (called by Loan Service) |

`borrowCopy` and `returnCopy` (in `BookCopyService`) and the two read endpoints that are not in the diagram's method list are
needed by Loan Service (SD-03 "Atomically check and allocate copy", AD Book Return "Set book copy AVAILABLE").


## OCL constraints and where each is enforced
```
context BookCopy inv ValidBarcode:
  self.barcode.size() > 0
  -- @NotBlank on CopyRequest + barcode NOT NULL in DB

context BookCopy::markAsBorrowed()
  pre  CopyMustBeAvailable: self.copyStatus = CopyStatus::AVAILABLE
  post CopyBecomesBorrowed: self.copyStatus = CopyStatus::BORROWED
  -- BookCopy.markAsBorrowed() (in memory) and, under concurrency,
  -- BookCopyRepository.changeStatus(id, AVAILABLE, BORROWED): 0 rows -> 409

context Book inv UniqueIsbn:
  Book.allInstances()->isUnique(isbn)
  -- BookService.addBook/updateBook (findByIsbn) + UNIQUE(isbn) in DB

context BookCopy inv UniqueBarcode:
  BookCopy.allInstances()->isUnique(barcode)
  -- BookCopyService.addBookCopy/updateBookCopy (findByBarcode) + UNIQUE(barcode) in DB

context BookCopyService::returnCopy(c : BookCopy)
  post: c.copyStatus = CopyStatus::AVAILABLE
  -- BookCopyRepository.changeStatus(id, BORROWED, AVAILABLE)

context BookService::deleteBook(b : Book)
  pre : b.copies->forAll(c | c.copyStatus <> CopyStatus::BORROWED)
  -- BookService.deleteBook (existsByBookIdAndCopyStatus)

context BookCopyService::deleteBookCopy(c : BookCopy)
  pre : c.copyStatus <> CopyStatus::BORROWED
  -- BookCopyService.deleteBookCopy
```

## AOP
- `ExecutionTimeAspect` (@Around): `execution(* com.library.book_service.service..*(..))` -> logs ms per service method.
- `ServiceAuditAspect` (@AfterReturning): add*/update*/delete*/borrow*/return* -> `AUDIT ...` log.
- `ServiceAuditAspect` (@AfterThrowing): any service method that throws -> WARN log.

## API Gateway
Route `book-service-route` (`lb://book-service`, `Path=/api/books/**`) already exists.