package vn.geekup.concert_ticket_booking.auth.service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import vn.geekup.concert_ticket_booking.auth.dto.request.AuthenticationRequest;
import vn.geekup.concert_ticket_booking.auth.dto.request.IntrospectRequest;
import vn.geekup.concert_ticket_booking.auth.dto.response.AuthenticationResponse;
import vn.geekup.concert_ticket_booking.auth.dto.response.IntrospectResponse;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.user.entity.User;
import vn.geekup.concert_ticket_booking.user.enums.Role;
import vn.geekup.concert_ticket_booking.user.repository.UserRepository;

import java.text.ParseException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks AuthenticationService authenticationService;

    // Khóa bí mật 64 bytes dùng cho HMAC SHA-512 trong test
    static final String TEST_SIGNER_KEY =
            "aVeryLongSecretKeyForTestingPurposesOnlyThatIsAtLeast64BytesLongForHS512Algorithm00";

    User mockUser;

    @BeforeEach
    void setUp() {
        // Inject giá trị config vào field private qua ReflectionTestUtils
        ReflectionTestUtils.setField(authenticationService, "SIGNER_KEY", TEST_SIGNER_KEY);
        ReflectionTestUtils.setField(authenticationService, "VALID_DURATION", 86400L);

        mockUser = User.builder()
                .id(1L)
                .email("user@domain.com")
                .password("hashed_password")
                .fullName("Nguyen Van User")
                .role(Role.CUSTOMER)
                .build();
    }

    // ==================== authenticate ====================

    @Test
    void authenticate_Success_ReturnsToken() {
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("user@domain.com")
                .password("correct_password")
                .build();

        when(userRepository.findByEmail("user@domain.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("correct_password", "hashed_password")).thenReturn(true);

        AuthenticationResponse response = authenticationService.authenticate(request);

        assertNotNull(response);
        assertTrue(response.isAuthenticated());
        assertNotNull(response.getToken());
        assertFalse(response.getToken().isBlank());
    }

    @Test
    void authenticate_UserNotFound_ThrowsException() {
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("nonexist@domain.com")
                .password("any")
                .build();

        when(userRepository.findByEmail("nonexist@domain.com")).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> authenticationService.authenticate(request));
        assertEquals(ErrorCode.USER_NOT_EXISTED, exception.getErrorCode());
    }

    @Test
    void authenticate_WrongPassword_ThrowsException() {
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("user@domain.com")
                .password("wrong_password")
                .build();

        when(userRepository.findByEmail("user@domain.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("wrong_password", "hashed_password")).thenReturn(false);

        AppException exception = assertThrows(AppException.class,
                () -> authenticationService.authenticate(request));
        assertEquals(ErrorCode.UNAUTHENTICATED, exception.getErrorCode());
    }

    // ==================== Token claims verification ====================

    @Test
    void authenticate_TokenContainsCorrectClaims() throws ParseException, JOSEException {
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("user@domain.com")
                .password("correct_password")
                .build();

        when(userRepository.findByEmail("user@domain.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("correct_password", "hashed_password")).thenReturn(true);

        AuthenticationResponse response = authenticationService.authenticate(request);
        SignedJWT jwt = SignedJWT.parse(response.getToken());

        assertEquals("user@domain.com", jwt.getJWTClaimsSet().getSubject());
        assertEquals("concert-ticket-booking.com", jwt.getJWTClaimsSet().getIssuer());
        assertEquals(1L, ((Number) jwt.getJWTClaimsSet().getClaim("userId")).longValue());
        assertEquals("CUSTOMER", jwt.getJWTClaimsSet().getClaim("role"));
        assertEquals("ROLE_CUSTOMER", jwt.getJWTClaimsSet().getClaim("scope"));
    }

    // ==================== introspect ====================

    @Test
    void introspect_ValidToken_ReturnsTrue() throws JOSEException, ParseException {
        // Tạo một token hợp lệ trước
        when(userRepository.findByEmail("user@domain.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("pw", "hashed_password")).thenReturn(true);

        AuthenticationResponse authResponse = authenticationService.authenticate(
                AuthenticationRequest.builder().email("user@domain.com").password("pw").build()
        );

        IntrospectRequest introspectRequest = IntrospectRequest.builder()
                .token(authResponse.getToken())
                .build();

        IntrospectResponse response = authenticationService.introspect(introspectRequest);

        assertTrue(response.isValid());
    }

    @Test
    void introspect_MalformedToken_ThrowsParseException() {
        IntrospectRequest request = IntrospectRequest.builder()
                .token("this.is.not.a.valid.jwt")
                .build();

        // Token hoàn toàn sai định dạng → SignedJWT.parse() ném ParseException
        assertThrows(ParseException.class,
                () -> authenticationService.introspect(request));
    }

    @Test
    void introspect_WrongSignatureToken_ReturnsFalse() throws JOSEException, ParseException {
        // Tạo một JWT đúng định dạng nhưng ký bằng key khác → verify fail → AppException → isValid = false
        String wrongKey = "aDifferentSecretKeyThatIsAtLeast64BytesLongForHS512AlgorithmTestingPurpose99";
        com.nimbusds.jose.JWSHeader header = new com.nimbusds.jose.JWSHeader(com.nimbusds.jose.JWSAlgorithm.HS512);
        com.nimbusds.jwt.JWTClaimsSet claims = new com.nimbusds.jwt.JWTClaimsSet.Builder()
                .subject("fake@domain.com")
                .expirationTime(new java.util.Date(System.currentTimeMillis() + 86400000))
                .build();
        com.nimbusds.jose.JWSObject jwsObject = new com.nimbusds.jose.JWSObject(header, new com.nimbusds.jose.Payload(claims.toJSONObject()));
        jwsObject.sign(new com.nimbusds.jose.crypto.MACSigner(wrongKey.getBytes()));
        String fakeToken = jwsObject.serialize();

        IntrospectRequest request = IntrospectRequest.builder()
                .token(fakeToken)
                .build();

        IntrospectResponse response = authenticationService.introspect(request);

        assertFalse(response.isValid());
    }
}
