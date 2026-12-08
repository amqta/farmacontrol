package com.farmalink.farmacontrol;

import com.farmalink.farmacontrol.dto.LoginDTO;
import com.farmalink.farmacontrol.dto.UserDTO;
import com.farmalink.farmacontrol.entities.User;
import com.farmalink.farmacontrol.entities.enums.Profile;
import com.farmalink.farmacontrol.repositories.UserRepository;
import com.farmalink.farmacontrol.services.AuthService;
import com.farmalink.farmacontrol.services.exceptions.InvalidCredentialsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private AuthService authService;
    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder);
    }

    @Test
    void loginAsAttendantOpensAttendantProfile() {

        User user = new User("Atendente Teste", "atendente", Profile.ATTENDANT,
                passwordEncoder.encode("segredo123"));
        when(userRepository.findByLogin("atendente")).thenReturn(Optional.of(user));

        UserDTO result = authService.login(new LoginDTO("atendente", "segredo123"));

        assertEquals("atendente", result.login());
        assertEquals(Profile.ATTENDANT, result.profile());

    }

    @Test
    void loginAsPharmacistOpensPharmacistProfile() {

        User user = new User("Farmaceutico Teste", "farmaceutico", Profile.PHARMACIST,
                passwordEncoder.encode("nao_da_erro_pfv"));
        when(userRepository.findByLogin("farmaceutico")).thenReturn(Optional.of(user));

        UserDTO result = authService.login(new LoginDTO("farmaceutico", "nao_da_erro_pfv"));

        assertEquals("farmaceutico", result.login());
        assertEquals(Profile.PHARMACIST, result.profile());

    }

    @Test
    void loginAsManagerOpensManagerProfile() {

        User user = new User("Gestor Teste", "gestor", Profile.MANAGER,
                passwordEncoder.encode("123456"));
        when(userRepository.findByLogin("gestor")).thenReturn(Optional.of(user));

        UserDTO result = authService.login(new LoginDTO("gestor", "123456"));

        assertEquals("gestor", result.login());
        assertEquals(Profile.MANAGER, result.profile());
    }

    @Test
    void loginWithUnregisteredUserDeniesAccess() {
        when(userRepository.findByLogin("estrangeiro")).thenReturn(Optional.empty());

        InvalidCredentialsException ex = assertThrows(InvalidCredentialsException.class, () -> authService.login(new LoginDTO("estrangeiro", "123456")));

        assertEquals("Invalid login or password.", ex.getMessage());
    }

    @Test
    void loginWithEmptyLoginRequestsLogin() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.login(new LoginDTO("", "123456")));

        assertEquals("Insert login", ex.getMessage());
        verify(userRepository, never()).findByLogin(any());
    }

    @Test
    void loginWithEmptyPasswordRequestsPassword() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.login(new LoginDTO("gestor", "")));

        assertEquals("Insert password", ex.getMessage());
        verify(userRepository, never()).findByLogin(any());
    }

    @Test
    void loginWithWrongPasswordDeniesAccess() {
        User user = new User("Gestor Teste", "gestor", Profile.MANAGER,
                passwordEncoder.encode("123456"));
        when(userRepository.findByLogin("gestor")).thenReturn(Optional.of(user));

        InvalidCredentialsException ex = assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginDTO("gestor", "senha_errada")));

        assertEquals("Invalid login or password.", ex.getMessage());
    }

}
