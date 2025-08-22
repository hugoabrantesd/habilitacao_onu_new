package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.model.UserModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.Authentication;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        // Inject required properties expected by @Value
        ReflectionTestUtils.setField(tokenService, "secret", "test-secret-value-1234567890");
        // 2 hours in ms
        ReflectionTestUtils.setField(tokenService, "expiration", "7200000");
    }

    @Test
    void generateAndValidateToken_andExtractUserId_success() {
        // Arrange user principal
        UUID userId = UUID.randomUUID();
        UserModel principal = new UserModel();
        principal.setId(userId);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(principal);

        // Act
        String token = tokenService.generateToken(authentication);

        // Assert
        assertNotNull(token);
        assertTrue(tokenService.validToken(token));
        UUID extracted = tokenService.getUserId(token);
        assertEquals(userId, extracted);
    }

    @Test
    void validToken_returnsFalse_onInvalidToken() {
        assertFalse(tokenService.validToken("invalid.token.value"));
    }

    @Test
    void getUserId_returnsNull_onInvalidToken() {
        assertNull(tokenService.getUserId("invalid.token.value"));
    }
}
