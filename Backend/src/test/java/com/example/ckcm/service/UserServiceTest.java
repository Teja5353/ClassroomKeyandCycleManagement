package com.example.ckcm.service;
import com.example.ckcm.entities.User;
import com.example.ckcm.repositories.UserRepository;
import com.example.ckcm.services.JwtService;
import com.example.ckcm.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getUserdetails_Success() {
        // Arrange
        String token = "validToken";
        String email = "user@example.com";
        User user = new User();
        user.setEmail(email);

        when(jwtService.extractUsername(token)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserdetails(token);

        
        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        verify(jwtService, times(1)).extractUsername(token);
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void findAll_Success() {
        // Arrange
        List<User> users = List.of(new User(), new User());

        when(userRepository.findAll()).thenReturn(users);

        
        List<User> result = userService.findAll();

        
        assertEquals(users, result);
        verify(userRepository, times(1)).findAll();
    }
}