package com.financedashboard.config;

import com.financedashboard.domain.FinancialRecord;
import com.financedashboard.domain.RecordType;
import com.financedashboard.domain.Role;
import com.financedashboard.domain.User;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, FinancialRecordRepository recordRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("System Admin", "admin@finance.local", "Admin@123", Role.ADMIN);
        User analyst = createUser("Default Analyst", "analyst@finance.local", "Analyst@123", Role.ANALYST);
        createUser("Read Only Viewer", "viewer@finance.local", "Viewer@123", Role.VIEWER);

        createRecord(admin, "5000.00", RecordType.INCOME, "Salary", LocalDate.now().minusDays(10), "Monthly salary");
        createRecord(admin, "1200.00", RecordType.EXPENSE, "Rent", LocalDate.now().minusDays(8), "Apartment rent");
        createRecord(analyst, "240.50", RecordType.EXPENSE, "Groceries", LocalDate.now().minusDays(3), "Weekly groceries");
        createRecord(admin, "800.00", RecordType.INCOME, "Freelance", LocalDate.now().minusDays(1), "Side project payment");
    }

    private User createUser(String name, String email, String password, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    private void createRecord(User createdBy, String amount, RecordType type, String category, LocalDate date, String notes) {
        FinancialRecord record = new FinancialRecord();
        record.setCreatedBy(createdBy);
        record.setAmount(new BigDecimal(amount));
        record.setType(type);
        record.setCategory(category);
        record.setDate(date);
        record.setNotes(notes);
        recordRepository.save(record);
    }
}
