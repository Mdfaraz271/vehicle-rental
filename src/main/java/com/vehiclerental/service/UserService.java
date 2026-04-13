package com.vehiclerental.service;

import com.vehiclerental.model.User;
import com.vehiclerental.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerCustomer(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered: " + user.getEmail());
        }
        if (user.getDateOfBirth() != null) {
            int age = Period.between(user.getDateOfBirth(), LocalDate.now()).getYears();
            if (age < 18) {
                throw new RuntimeException("You must be at least 18 years old to register.");
            }
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.CUSTOMER);
        user.setStatus(User.AccountStatus.PENDING);
        user.setVerified(false);
        if (user.getMembershipType() == null) {
            user.setMembershipType(User.MembershipType.BASIC);
        }
        return userRepository.save(user);
    }

    public User createAdmin(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.ADMIN);
        user.setStatus(User.AccountStatus.ACTIVE);
        user.setVerified(true);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<User> findAllCustomers() {
        return userRepository.findByRole(User.Role.CUSTOMER);
    }

    @Transactional(readOnly = true)
    public List<User> findPendingVerifications() {
        return userRepository.findByVerified(false);
    }

    public User verifyCustomer(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        user.setVerified(true);
        user.setStatus(User.AccountStatus.ACTIVE);
        return userRepository.save(user);
    }

    public User updateStatus(Long userId, User.AccountStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        user.setStatus(status);
        return userRepository.save(user);
    }

    public User updateProfile(User user) {
        return userRepository.save(user);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public User upgradeMembership(Long userId, User.MembershipType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        user.setMembershipType(type);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public long countCustomers() {
        // Pass enum value as argument
        return userRepository.countCustomers(User.Role.CUSTOMER);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
