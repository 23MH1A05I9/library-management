package com.example.demo.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.demo.model.BorrowRecord;

public interface BorrowRepository extends MongoRepository<BorrowRecord, String> {
    List<BorrowRecord> findByStatus(String status);
}