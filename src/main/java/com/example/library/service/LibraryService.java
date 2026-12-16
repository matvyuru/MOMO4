package com.example.library.service;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.jms.AuditEvent;
import com.example.library.jms.AuditMessageSender;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibraryService {

    @Autowired private AuthorRepository authorRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private AuditMessageSender auditMessageSender;

    public List<Author> getAllAuthors() { return authorRepository.findAll(); }
    public Author findAuthor(Integer id) { return authorRepository.findById(id).orElse(null); }

    public void saveAuthor(Author author) {
        boolean isNew = author.getId() == null;
        Author saved = authorRepository.save(author);
        auditMessageSender.send(new AuditEvent(
                "Author", saved.getId(),
                isNew ? "INSERT" : "UPDATE",
                saved.getFirstName() + " " + saved.getLastName() + " (" + saved.getCountry() + ")"
        ));
    }

    public void deleteAuthor(Integer id) {
        Author a = authorRepository.findById(id).orElse(null);
        authorRepository.deleteById(id);
        if (a != null) {
            auditMessageSender.send(new AuditEvent(
                    "Author", id, "DELETE",
                    a.getFirstName() + " " + a.getLastName()
            ));
        }
    }

    public List<Book> getAllBooks() { return bookRepository.findAll(); }
    public Book findBook(Integer id) { return bookRepository.findById(id).orElse(null); }

    public void saveBook(Book book) {
        boolean isNew = book.getId() == null;
        Book saved = bookRepository.save(book);
        auditMessageSender.send(new AuditEvent(
                "Book", saved.getId(),
                isNew ? "INSERT" : "UPDATE",
                saved.getTitle() + " (" + saved.getPublishYear() + ")"
        ));
    }

    public void deleteBook(Integer id) {
        Book b = bookRepository.findById(id).orElse(null);
        bookRepository.deleteById(id);
        if (b != null) {
            auditMessageSender.send(new AuditEvent(
                    "Book", id, "DELETE",
                    b.getTitle()
            ));
        }
    }

    public List<Book> getBooksByAuthor(Integer authorId) {
        return bookRepository.findByAuthorId(authorId);
    }
}