package com.example.demo.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.model.Book;
import com.example.demo.repository.BookRepository;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book addBook(Book book) {
        book.setStatus("available");
        book.setAvailableCopies(book.getTotalCopies());
        return bookRepository.save(book);
    }

    public Book updateBook(String id, Book updated) {
        Optional<Book> opt = bookRepository.findById(id);
        if (opt.isPresent()) {
            Book b = opt.get();
            b.setIsbn(updated.getIsbn());
            b.setTitle(updated.getTitle());
            b.setAuthor(updated.getAuthor());
            b.setCategory(updated.getCategory());
            b.setTotalCopies(updated.getTotalCopies());
            b.setAvailableCopies(updated.getAvailableCopies());
            return bookRepository.save(b);
        }
        return null;
    }

    public void deleteBook(String id) {
        bookRepository.deleteById(id);
    }

    public long countBooks() {
        return bookRepository.count();
    }
}