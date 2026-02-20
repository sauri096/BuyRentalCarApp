package com.mlv.cars.service;

import com.mlv.cars.dto.RegisterDto;
import com.mlv.cars.model.BankAccount;
import com.mlv.cars.model.User;
import com.mlv.cars.model.UserRole;
import com.mlv.cars.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Singleton-scoped service (default Spring scope).
 * Stateless, shared across all requests — safe for concurrent use.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Authenticate a user by username and password (plain text for demo).
     * In production, use BCrypt hashing.
     */
    public Optional<User> authenticate(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password));
    }

    @Transactional
    public User register(RegisterDto dto) {
        BankAccount account = BankAccount.builder()
                .ownerFirstName(dto.getFirstName())
                .ownerLastName(dto.getLastName())
                .amount(dto.getInitialBalance())
                .currency("EUR")
                .build();

        User user = User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .email(dto.getEmail())
                .role(UserRole.USER)
                .bankAccount(account)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }
}
