package com.example.demo.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.model.Book;
import com.example.demo.model.BorrowRecord;
import com.example.demo.model.Member;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowRepository;
import com.example.demo.repository.MemberRepository;

@Service
public class BorrowService {

    @Autowired
    private BorrowRepository borrowRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    public BorrowRecord borrowBook(String memberId, String bookIsbn) {
        Optional<Member> memberOpt = memberRepository.findByMemberId(memberId);
        Optional<Book> bookOpt = bookRepository.findByIsbn(bookIsbn);

        if (memberOpt.isEmpty()) {
            throw new RuntimeException("Member not found: " + memberId);
        }
        if (bookOpt.isEmpty()) {
            throw new RuntimeException("Book not found: " + bookIsbn);
        }

        Book book = bookOpt.get();
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("No copies available");
        }

        Member member = memberOpt.get();
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        if (book.getAvailableCopies() == 0) {
            book.setStatus("unavailable");
        }
        bookRepository.save(book);

        BorrowRecord record = new BorrowRecord();
        record.setMemberId(memberId);
        record.setMemberName(member.getName());
        record.setBookIsbn(bookIsbn);
        record.setBookTitle(book.getTitle());
        record.setBorrowDate(LocalDate.now().toString());
        record.setDueDate(LocalDate.now().plusDays(14).toString());
        record.setStatus("borrowed");
        record.setFine(0);
        return borrowRepository.save(record);
    }

    public BorrowRecord returnBook(String recordId) {
        Optional<BorrowRecord> recordOpt = borrowRepository.findById(recordId);
        if (recordOpt.isEmpty()) {
            throw new RuntimeException("Record not found");
        }

        BorrowRecord record = recordOpt.get();
        record.setReturnDate(LocalDate.now().toString());
        record.setStatus("returned");

        LocalDate due = LocalDate.parse(record.getDueDate());
        LocalDate today = LocalDate.now();
        if (today.isAfter(due)) {
            long daysLate = ChronoUnit.DAYS.between(due, today);
            record.setFine(daysLate * 5.0);
        }

        Optional<Book> bookOpt = bookRepository.findByIsbn(record.getBookIsbn());
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            book.setStatus("available");
            bookRepository.save(book);
        }

        return borrowRepository.save(record);
    }

    public List<BorrowRecord> getAllBorrowed() {
        return borrowRepository.findByStatus("borrowed");
    }

    public List<BorrowRecord> getOverdue() {
        String today = LocalDate.now().toString();
        return borrowRepository.findByStatus("borrowed")
                .stream()
                .filter(r -> r.getDueDate().compareTo(today) < 0)
                .toList();
    }

    public long countBorrowed() {
        return getAllBorrowed().size();
    }

    public long countOverdue() {
        return getOverdue().size();
    }
}