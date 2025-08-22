package br.com.hugo.habilitacao_onu_new.security;

import br.com.hugo.habilitacao_onu_new.repository.UserRepository;
import br.com.hugo.habilitacao_onu_new.service.AuthService;
import br.com.hugo.habilitacao_onu_new.service.TokenService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@Profile("prod")
public class SecurityConfigs extends WebSecurityConfigurerAdapter {

    private final AuthService authService;
    private final TokenService tokenService;
    private final UserRepository userRepository;

    public SecurityConfigs(AuthService authService, TokenService tokenService, UserRepository userRepository) {
        this.authService = authService;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    @Bean
    protected AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }

    // autenticação
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(authService).passwordEncoder(new BCryptPasswordEncoder());
    }

    // autorização
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests()
                .antMatchers(HttpMethod.POST, "/usuario/cadastrar").permitAll()
                .antMatchers(HttpMethod.POST, "/auth/login").permitAll()
                .antMatchers(HttpMethod.DELETE, "/usuario/deletar/*").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.PATCH, "/usuario/atualizar/*").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/usuario/buscar/**").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/olt/buscar/*").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/olt/buscar-habilitadas").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/usuario/buscar-todos/*").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/cidade/buscar/*").hasAuthority("ADMIN")
                //.antMatchers(HttpMethod.GET, "/actuator/**").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/actuator/**").permitAll()
                //.antMatchers(HttpMethod.GET, "/usuario/buscar/*").permitAll()
                .anyRequest().authenticated()
                .and().csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().addFilterBefore(new AuthByTokenFIlter(tokenService, userRepository), UsernamePasswordAuthenticationFilter.class);

    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
