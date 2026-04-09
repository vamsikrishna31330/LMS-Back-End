package com.edulearn.lms.config;

import com.edulearn.lms.model.User;
import com.edulearn.lms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
    }

    private void seedUsers() {
        seedUser("Admin (Demo)", "admin@edulearn.com", "admin123", "admin");
        seedUser("Instructor (Demo)", "instructor@edulearn.com", "instructor123", "instructor");
        seedUser("Student (Demo)", "student@edulearn.com", "student123", "student");
        seedUser("Creator (Demo)", "creator@edulearn.com", "creator123", "content-creator");
    }

    private void seedUser(String name, String email, String password, String role) {
        if (!userRepository.existsByEmail(email)) {
            // FIX: removed invalid ((Object) User.builder()) cast
        	User user = User.builder()
        		    .name(name)
        		    .email(email)
        		    .password(passwordEncoder.encode(password))
        		    .role(role)
        		    .build();
            userRepository.save(user);
            System.out.println("✅ Seeded demo account: " + email);
        } else {
            System.out.println("ℹ️ Demo account already exists: " + email);
        }
    }
}
