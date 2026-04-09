package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.model.BorrowRecord;
import com.example.demo.service.BorrowService;

@RestController
@RequestMapping("/api/borrow")
@CrossOrigin(origins = "*")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping
    public ResponseEntity<?> borrow(@RequestBody Map<String, String> req) {
        try {
            BorrowRecord record = borrowService.borrowBook(
                req.get("memberId"),
                req.get("bookIsbn")
            );
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/return/{id}")
    public BorrowRecord returnBook(@PathVariable String id) {
        return borrowService.returnBook(id);
    }

    @GetMapping("/active")
    public List<BorrowRecord> active() {
        return borrowService.getAllBorrowed();
    }

    @GetMapping("/overdue")
    public List<BorrowRecord> overdue() {
        return borrowService.getOverdue();
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return Map.of(
            "borrowed", borrowService.countBorrowed(),
            "overdue", borrowService.countOverdue()
        );
    }
}