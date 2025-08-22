package br.com.hugo.habilitacao_onu_new.security;

import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.repository.UserRepository;
import br.com.hugo.habilitacao_onu_new.service.TokenService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

public class AuthByTokenFIlter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public static String userEmailRequest = "";

    public AuthByTokenFIlter(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String token = getToken(request);

        final String endpointRequested =  request.getServletPath();
        //System.out.println("SERVLET: " + endpointRequested);

        final boolean tokenIsValid = tokenService.validToken(token);

        if (tokenIsValid) {
            authUser(token, endpointRequested);
        }

        filterChain.doFilter(request, response);
    }

    private void authUser(String token, String endpointRequested) {
        final UUID userId = tokenService.getUserId(token);

        final Optional<UserModel> userOptional = userRepository.findById(userId);

        if (userOptional.isPresent()) {
            final UserModel userFinded = userOptional.get();

            AuthByTokenFIlter.userEmailRequest = userFinded.getEmail();

            if (userFinded.isEnabled()) {
                //System.out.println("OK");
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userFinded, null, userFinded.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
    }

    private String getToken(HttpServletRequest request) {
        final String token = request.getHeader("Authorization");

        if (token == null || token.isEmpty() || !token.startsWith("Bearer ")) {
            return null;
        }
        return token.substring(7, token.length());
    }
}
