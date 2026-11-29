package com.skillconnect.enrollment.config;

import com.skillconnect.enrollment.entity.Role;
import com.skillconnect.enrollment.entity.User;
import com.skillconnect.enrollment.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDataSeederTest {

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final AdminDataSeeder seeder = new AdminDataSeeder();

    @Test
    void seedDefaultAdminFailsClearlyWhenPasswordMissing() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> seeder.seedDefaultAdmin(userRepository, passwordEncoder, "SkillConnect Admin", "admin@skillconnect.com", " ")
        );
        assertTrue(ex.getMessage().contains("ADMIN_PASSWORD"));
    }

    @Test
    void seedDefaultAdminSavesEncodedAdminWhenAbsent() throws Exception {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(false);

        CommandLineRunner runner = seeder.seedDefaultAdmin(
                userRepository,
                passwordEncoder,
                "SkillConnect Admin",
                "admin@skillconnect.com",
                "test-admin-pass"
        );
        runner.run();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("admin@skillconnect.com", captor.getValue().getEmail());
        assertEquals(Role.ADMIN, captor.getValue().getRole());
        assertTrue(passwordEncoder.matches("test-admin-pass", captor.getValue().getPassword()));
    }

    @Test
    void seedDefaultAdminSkipsSaveWhenAdminExists() throws Exception {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(true);

        CommandLineRunner runner = seeder.seedDefaultAdmin(
                userRepository,
                passwordEncoder,
                "SkillConnect Admin",
                "admin@skillconnect.com",
                "test-admin-pass"
        );
        runner.run();

        verify(userRepository, never()).save(any());
    }
}
