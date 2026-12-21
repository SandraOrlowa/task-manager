package com.example.demo.service;

import com.example.demo.dto.CreateTaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private User admin;
    private User user1;

    @BeforeEach
    void setUp() {
        admin = new User();
        admin.setId(2L);
        admin.setUsername("admin");
        admin.setPassword("admin");
        admin.setRole("ADMIN");

        user1 = new User();
        user1.setId(3L);
        user1.setUsername("user1");
        user1.setPassword("user1");
        user1.setRole("USER");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(User user) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user.getUsername(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void createSetsOwnerFromToken() {
        authenticateAs(admin);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        CreateTaskRequest req = new CreateTaskRequest();
        req.setTitle("Test");
        req.setDescription("D");
        req.setStatus("TODO");

        TaskResponse response = taskService.create(req);

        assertNotNull(response);
        assertEquals("admin", response.getOwnerUsername());
        assertEquals(2L, response.getOwnerId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void findByIdThrowsNotFound() {
        authenticateAs(admin);
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.findById(999L));
    }

    @Test
    void userCannotAccessOtherUsersTask() {
        authenticateAs(user1);
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user1));

        Task adminTask = new Task();
        adminTask.setId(1L);
        adminTask.setTitle("Admin task");
        adminTask.setStatus("TODO");
        adminTask.setOwner(admin);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(adminTask));

        assertThrows(AccessDeniedException.class, () -> taskService.findById(1L));
    }
}