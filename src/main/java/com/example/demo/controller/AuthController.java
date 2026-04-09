package com.example.demo.controller;

import com.example.demo.model.Admin;
import com.example.demo.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AdminRepository adminRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds) {
        String email = creds.get("email");
        String password = creds.get("password");

        Optional<Admin> admin = adminRepository.findByEmailAndPassword(email, password);
        if (admin.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Login successful",
                "name", admin.get().getName()
            ));
        }
        return ResponseEntity.status(401).body(Map.of(
            "success", false,
            "message", "Invalid email or password"
        ));
    }

    @PostMapping("/admins")
    public ResponseEntity<?> addAdmin(@RequestBody Admin admin) {
        if (adminRepository.findByEmailAndPassword(admin.getEmail(), admin.getPassword()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Admin already exists"));
        }
        Admin saved = adminRepository.save(admin);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/admins")
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    @DeleteMapping("/admins/{id}")
    public ResponseEntity<?> deleteAdmin(@PathVariable String id) {
        adminRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Admin deleted"));
    }

    @PostMapping("/seed")
    public ResponseEntity<?> seedDefaultAdmin() {
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setName("Super Admin");
            admin.setEmail("admin@library.com");
            admin.setPassword("admin123");
            adminRepository.save(admin);
            return ResponseEntity.ok(Map.of("message", "Default admin created"));
        }
        return ResponseEntity.ok(Map.of("message", "Admins already exist"));
    }
}