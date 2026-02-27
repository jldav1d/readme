package com.david.readme.services;

import com.david.readme.dtos.AddBookRequest;
import com.david.readme.dtos.BookRequest;
import com.david.readme.dtos.GetBooksByCategory;
import com.david.readme.dtos.PaginatedResponse;
import com.david.readme.exceptions.ResourceNotFoundException;
import com.david.readme.models.Book;
import com.david.readme.models.Category;
import com.david.readme.repositories.BookRepository;
import com.david.readme.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;


//    @PreAuthorize("hasRole('ADMIN')")
    public void addNewBook(AddBookRequest bookRequest){

        if(this.isSlugADuplicate(bookRequest.slug())){
            throw new IllegalStateException("Duplicate slug is not allowed");
        }

        if(bookRequest.price().compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalStateException("Negative price number is not allowed");
        }

        if(bookRequest.stock() < 0){
            throw new IllegalStateException("Negative stock number is not allowed");
        }

        Book newBook = new Book();
        Category category = this.categoryRepository.findByNameIgnoreCase(bookRequest.category());
        newBook.setTitle(bookRequest.title());
        newBook.setDescription(bookRequest.description());
        newBook.setSlug(bookRequest.slug());
        newBook.setAuthor(bookRequest.author());
        newBook.setPrice(bookRequest.price());
        newBook.setStock(bookRequest.stock());
        newBook.setCategories(Set.of(category));
        newBook.setPublishedAt(bookRequest.publishedAt());
        newBook.setSlug(bookRequest.slug());
        this.bookRepository.save(newBook);
    }

    public boolean isSlugADuplicate(String slug){
        return this.bookRepository.findBySlug(slug).orElse(null) != null;
    }

    public PaginatedResponse<BookRequest> getAllBooks(int currentPage, int pageSize) {
        Page<Book> bookPaginated = this.bookRepository.findAll(PageRequest.of(currentPage, pageSize, Sort.by("createdAt").descending()));
        List<BookRequest> bookRequests = bookPaginated.getContent().stream()
                .map(this::convertToBookRequest)
                .toList();
        return new PaginatedResponse<>(
            bookRequests,
            bookPaginated.getNumber(),
            bookPaginated.getTotalPages(),
            bookPaginated.getTotalElements(),
            pageSize,
            bookPaginated.hasNext(),
            bookPaginated.hasPrevious()
        );
    }

    public BookRequest getBookById(Long id) {
        Book book = this.bookRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Unable to find book with id: " + id));
        return convertToBookRequest(book);
    }

    public Optional<Book> getBookByTitle(String bookTitle) {
        return this.bookRepository.findByTitle(bookTitle);
    }

    public Optional<Book> getBookBySlug(String bookSlug) {
        return this.bookRepository.findBySlug(bookSlug);
    }

    private BookRequest convertToBookRequest(Book book) {
        return new BookRequest(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getDescription(),
                book.getSlug(),
                book.getPrice(),
                book.getStock(),
                book.getPublishedAt(),
                book.getCategories().stream()
                        .map(Category::getName)
                        .collect(Collectors.toSet())
        );
    }

    public List<GetBooksByCategory> getBooksByCategoryName(String categoryName) {
        Set<Book> books = this.bookRepository.findBookByCategoriesName(categoryName);

        return books.stream()
                .map(b -> new GetBooksByCategory(
                        b.getTitle(),
                        b.getAuthor(),
                        b.getDescription(),
                        b.getPrice(),
                        b.getStock(),
                        b.getSlug(),
                        b.getPublishedAt()
                ))
                .collect(Collectors.toList());
    }

}
