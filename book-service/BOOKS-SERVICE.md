# Books Service (port 8082, Eureka name `book-service`)

Identity comes from headers `X-User-Id` / `X-User-Role` (MEMBER | LIBRARIAN | ADMIN), set by the API Gateway.

## Endpoints (through the gateway: `/api/books/**`)
| Method & path | Role | What it does |
|---|---|---|
| GET `/api/books?title=&author=&categoryId=` | any | Search catalog (with total/available copies) |
| GET `/api/books/{id}` | any | One book |
| POST `/api/books` `{"title","author","isbn","categoryId"}` | LIBRARIAN, ADMIN | Add book (409 duplicate ISBN) |
| PUT `/api/books/{id}` | LIBRARIAN, ADMIN | Update book |
| DELETE `/api/books/{id}` | ADMIN | Delete (409 if a copy is BORROWED) |
| GET `/api/books/{bookId}/copies` | any | Copies of a book |
| POST `/api/books/{bookId}/copies` (no body) | LIBRARIAN, ADMIN | Add one AVAILABLE copy |
| GET `/api/books/categories` | any | List categories |
| POST `/api/books/categories` `{"name"}` | LIBRARIAN, ADMIN | Add category (409 duplicate) |
| DELETE `/api/books/categories/{id}` | ADMIN | Delete (409 if it has books) |
| GET `/api/books/copies/{id}` | any | Copy `{id, bookId, status}` (used by Loan Service) |
| POST `/api/books/copies/{id}/borrow` | LIBRARIAN, ADMIN | AVAILABLE -> BORROWED, atomic, 409 if not available |
| POST `/api/books/copies/{id}/return` | LIBRARIAN, ADMIN | BORROWED -> AVAILABLE (idempotent) |
| DELETE `/api/books/copies/{id}` | ADMIN | Remove copy (409 if borrowed) |

## OCL constraints and where each is enforced
```
context Book inv UniqueIsbn:
  Book.allInstances()->isUnique(isbn)
  -- BookService.create/update (existsByIsbn) + UNIQUE(isbn) in DB

context Category inv UniqueName:
  Category.allInstances()->isUnique(name)
  -- CategoryService.create (existsByNameIgnoreCase) + UNIQUE(name) in DB

context BookCopyService::borrow(c : BookCopy)
  pre : c.status = BookCopyStatus::AVAILABLE
  post: c.status = BookCopyStatus::BORROWED
  -- BookCopyRepository.changeStatus(id, AVAILABLE, BORROWED), 0 rows -> 409

context BookCopyService::giveBack(c : BookCopy)
  post: c.status = BookCopyStatus::AVAILABLE
  -- BookCopyRepository.changeStatus(id, BORROWED, AVAILABLE)

context BookService::delete(b : Book)
  pre : b.copies->forAll(c | c.status <> BookCopyStatus::BORROWED)
  -- BookService.delete (existsByBookIdAndStatus)

context CategoryService::delete(c : Category)
  pre : c.books->isEmpty()
  -- CategoryService.delete (existsByCategoryId)
```

## AOP
- `ExecutionTimeAspect` (@Around): `execution(* com.library.book_service.service..*(..))` -> logs ms per service method.
- `ServiceAuditAspect` (@AfterReturning): create*/update*/delete*/add*/remove*/borrow/giveBack -> `AUDIT ...` log.
- `ServiceAuditAspect` (@AfterThrowing): any service method that throws -> WARN log.

## API Gateway
Route `book-service-route` (`lb://book-service`, `Path=/api/books/**`) already exists.
