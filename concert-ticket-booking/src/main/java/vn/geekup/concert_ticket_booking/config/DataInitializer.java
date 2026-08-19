package vn.geekup.concert_ticket_booking.config;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.geekup.concert_ticket_booking.user.entity.User;
import vn.geekup.concert_ticket_booking.user.enums.Role;
import vn.geekup.concert_ticket_booking.user.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DataInitializer {

    UserRepository userRepository;
    PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner applicationRunner() {
        return args -> {
            // Seed Admin User (OPS role)
            if (!userRepository.existsByEmail("admin@domain.com")) {
                User admin = User.builder()
                        .email("admin@domain.com")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("System Admin")
                        .role(Role.OPS)
                        .build();
                userRepository.save(admin);
                log.info("Initialized default OPS admin user: admin@domain.com / admin123");
            }

            // Seed Normal User (CUSTOMER role)
            if (!userRepository.existsByEmail("user@domain.com")) {
                User user = User.builder()
                        .email("user@domain.com")
                        .password(passwordEncoder.encode("user123"))
                        .fullName("Nguyen Van User")
                        .role(Role.CUSTOMER)
                        .build();
                userRepository.save(user);
                log.info("Initialized default CUSTOMER user: user@domain.com / user123");
            }
        };
    }
}
