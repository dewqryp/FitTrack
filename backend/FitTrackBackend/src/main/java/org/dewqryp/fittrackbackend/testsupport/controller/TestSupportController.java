package org.dewqryp.fittrackbackend.testsupport.controller;

import jakarta.validation.Valid;
import org.dewqryp.fittrackbackend.testsupport.dto.TestUserCreateRequest;
import org.dewqryp.fittrackbackend.testsupport.service.TestSupportService;
import org.dewqryp.fittrackbackend.user.dto.UserResponse;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test-support")
@Profile("test")
public class TestSupportController {
    private final TestSupportService testSupportService;

    public TestSupportController(TestSupportService testSupportService) {
        this.testSupportService = testSupportService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createTestUser(@RequestBody @Valid TestUserCreateRequest testUserCreateRequest){
        User user = testSupportService.createTestUser(testUserCreateRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail()));
    }
}
