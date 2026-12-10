package es.safareyes.parkingapp.config;

import es.safareyes.parkingapp.security.AccesoDenegado;
import es.safareyes.parkingapp.security.EntradaNoAutenticada;
import es.safareyes.parkingapp.security.JwtAuthenticationFilter;
import es.safareyes.parkingapp.security.JwtService;
import es.safareyes.parkingapp.security.UsuarioDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final EntradaNoAutenticada entradaNoAutenticada;
    private final AccesoDenegado accesoDenegado;

    // Cadena para /error: si no se permite, cualquier fallo real se convierte en un 401 incomprensible
    @Bean
    @Order(1)
    SecurityFilterChain cadenaPublica(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/error")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain cadenaApi(HttpSecurity http,
                                  JwtService jwtService,
                                  UsuarioDetailsService usuarioDetailsService) throws Exception {
        return http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Públicas: login y consulta general para quien llega al parking
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/tarifas/vigente").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/plazas/disponibilidad").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/promociones").permitAll()

                        // Solo ADMIN: informes, tarifas, altas de plazas y todo lo de abonados (listado y alta)
                        .requestMatchers("/api/v1/informes/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/tarifas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/plazas").hasRole("ADMIN")
                        .requestMatchers("/api/v1/abonados", "/api/v1/abonados/**").hasRole("ADMIN")

                        // OPERADOR y ADMIN: la operativa diaria del parking
                        .requestMatchers("/api/v1/plazas/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/tickets/*/importe").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/tickets/**").hasAnyRole("OPERADOR", "ADMIN")

                        // Cualquier usuario autenticado: sus tickets (el controlador filtra por dueño a los ABONADO)
                        .requestMatchers(HttpMethod.GET, "/api/v1/tickets", "/api/v1/tickets/*").authenticated()

                        // Todo lo demás, cerrado por defecto
                        .anyRequest().authenticated())
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtService, usuarioDetailsService),
                        UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(entradaNoAutenticada)
                        .accessDeniedHandler(accesoDenegado))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(UsuarioDetailsService detallesService,
                                                PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(detallesService);
        proveedor.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(proveedor);
    }
}
