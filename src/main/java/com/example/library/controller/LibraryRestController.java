package com.example.library.controller;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LibraryRestController {

    @Autowired private LibraryService libraryService;

    @GetMapping("/authors")
    public List<Author> getAuthors() { return libraryService.getAllAuthors(); }

    @GetMapping("/authors/{id}")
    public ResponseEntity<Author> getAuthor(@PathVariable Integer id) {
        Author a = libraryService.findAuthor(id);
        return a != null ? ResponseEntity.ok(a) : ResponseEntity.notFound().build();
    }

    @PostMapping("/authors")
    public Author createAuthor(@RequestBody Author author) {
        libraryService.saveAuthor(author);
        return author;
    }

    @PutMapping("/authors/{id}")
    public ResponseEntity<Author> updateAuthor(@PathVariable Integer id, @RequestBody Author author) {
        Author existing = libraryService.findAuthor(id);
        if (existing == null) return ResponseEntity.notFound().build();
        existing.setFirstName(author.getFirstName());
        existing.setLastName(author.getLastName());
        existing.setCountry(author.getCountry());
        libraryService.saveAuthor(existing);
        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/authors/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Integer id) {
        libraryService.deleteAuthor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/books")
    public List<Book> getBooks() { return libraryService.getAllBooks(); }

    @GetMapping("/books/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Integer id) {
        Book b = libraryService.findBook(id);
        return b != null ? ResponseEntity.ok(b) : ResponseEntity.notFound().build();
    }

    @PostMapping("/books")
    public Book createBook(@RequestBody Book book) {
        libraryService.saveBook(book);
        return book;
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Integer id, @RequestBody Book book) {
        Book existing = libraryService.findBook(id);
        if (existing == null) return ResponseEntity.notFound().build();
        existing.setTitle(book.getTitle());
        existing.setPublishYear(book.getPublishYear());
        existing.setIsbn(book.getIsbn());
        if (book.getAuthor() != null && book.getAuthor().getId() != null) {
            existing.setAuthor(libraryService.findAuthor(book.getAuthor().getId()));
        }
        libraryService.saveBook(existing);
        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Integer id) {
        libraryService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}