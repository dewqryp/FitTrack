package org.dewqryp.fittrackbackend.testsupport.service;

import org.dewqryp.fittrackbackend.testsupport.dto.TestUserCreateRequest;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.exceptions.DuplicateEmailException;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TestSupportService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TestSupportService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Transactional
    public User createTestUser(TestUserCreateRequest testUserCreateRequest) {
        if(userRepository.existsByEmail(testUserCreateRequest.email())){
            throw new DuplicateEmailException("Email already exists");
        }
        User user = new User(testUserCreateRequest.firstName(), testUserCreateRequest.lastName(), testUserCreateRequest.email(), passwordEncoder.encode(testUserCreateRequest.password()));
        user.setRole(testUserCreateRequest.role());
        return userRepository.save(user);
    }
}
