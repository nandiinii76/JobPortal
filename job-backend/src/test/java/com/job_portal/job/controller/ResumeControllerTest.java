package com.job_portal.job.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import com.job_portal.job.model.User;
import com.job_portal.job.repository.UserRepository;
import com.job_portal.job.service.ResumeService;

class ResumeControllerTest {

    private ResumeController controller;
    private UserRepository userRepository;
    private ResumeService resumeService;

    @BeforeEach
    void setUp() {
        controller = new ResumeController();
        userRepository = mock(UserRepository.class);
        resumeService = mock(ResumeService.class);
        ReflectionTestUtils.setField(controller, "userRepository", userRepository);
        ReflectionTestUtils.setField(controller, "resumeService", resumeService);
    }

    @Test
    void rejectsResumeAccessWhenRequestedUserIsNotAuthenticatedUser() {
        Authentication authentication = authenticatedAs("candidate@example.test");
        User currentUser = new User();
        currentUser.setId(10L);
        when(userRepository.findByEmail("candidate@example.test")).thenReturn(currentUser);

        var response = controller.getResume(11L, authentication);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void allowsResumeAccessForAuthenticatedOwner() {
        Authentication authentication = authenticatedAs("candidate@example.test");
        User currentUser = new User();
        currentUser.setId(10L);
        when(userRepository.findByEmail("candidate@example.test")).thenReturn(currentUser);

        var response = controller.getResume(10L, authentication);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    private Authentication authenticatedAs(String email) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(email);
        return authentication;
    }
}
