package vn.geekup.concert_ticket_booking.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.user.dto.request.UserCreateRequest;
import vn.geekup.concert_ticket_booking.user.dto.response.UserResponse;
import vn.geekup.concert_ticket_booking.user.entity.User;
import vn.geekup.concert_ticket_booking.user.enums.Role;
import vn.geekup.concert_ticket_booking.user.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks UserService userService;

    User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .email("truong@domain.com")
                .password("hashed_password")
                .fullName("Truong Quang")
                .role(Role.CUSTOMER)
                .build();
    }

    // ==================== createUser ====================

    @Test
    void createUser_Success() {
        UserCreateRequest request = UserCreateRequest.builder()
                .email("newuser@domain.com")
                .password("12345678")
                .fullName("New User")
                .build();

        when(userRepository.existsByEmail("newuser@domain.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("hashed_12345678");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals("newuser@domain.com", response.getEmail());
        assertEquals(Role.CUSTOMER, response.getRole());
        verify(passwordEncoder, times(1)).encode("12345678");
    }

    @Test
    void createUser_EmailAlreadyExists_ThrowsException() {
        UserCreateRequest request = UserCreateRequest.builder()
                .email("truong@domain.com")
                .password("12345678")
                .fullName("Truong Quang")
                .build();

        when(userRepository.existsByEmail("truong@domain.com")).thenReturn(true);

        AppException exception = assertThrows(AppException.class,
                () -> userService.createUser(request));
        assertEquals(ErrorCode.USER_EXISTED, exception.getErrorCode());
        verify(userRepository, never()).save(any());
    }

    // ==================== getUser ====================

    @Test
    void getUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        UserResponse response = userService.getUser(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("truong@domain.com", response.getEmail());
    }

    @Test
    void getUser_NotFound_ThrowsException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> userService.getUser(999L));
        assertEquals(ErrorCode.USER_NOT_EXISTED, exception.getErrorCode());
    }

    // ==================== getUsers ====================

    @Test
    void getUsers_ReturnsList() {
        User user2 = User.builder()
                .id(2L)
                .email("admin@domain.com")
                .fullName("Admin")
                .role(Role.OPS)
                .build();

        when(userRepository.findAll()).thenReturn(List.of(mockUser, user2));

        List<UserResponse> responses = userService.getUsers();

        assertEquals(2, responses.size());
        assertEquals("truong@domain.com", responses.get(0).getEmail());
        assertEquals("admin@domain.com", responses.get(1).getEmail());
    }

    @Test
    void getUsers_EmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponse> responses = userService.getUsers();

        assertTrue(responses.isEmpty());
    }
}
