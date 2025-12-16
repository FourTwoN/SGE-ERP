package com.erp.service;

import com.erp.dto.request.LoginRequest;
import com.erp.dto.response.LoginResponse;
import com.erp.dto.response.UsuarioResponse;
import com.erp.entity.Usuario;
import com.erp.repository.UsuarioRepository;
import com.erp.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UsuarioRepository usuarioRepository;

    public LoginResponse login(LoginRequest request) {
        log.info("Intento de login para: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtTokenProvider.generateToken(authentication);
        long expiration = jwtTokenProvider.getExpirationTime();

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow();

        log.info("Login exitoso para: {}", request.getEmail());

        return LoginResponse.builder()
                .token(token)
                .tipo("Bearer")
                .expiraEn(expiration)
                .usuario(UsuarioResponse.builder()
                        .id(usuario.getId())
                        .email(usuario.getEmail())
                        .nombre(usuario.getNombre())
                        .rol(usuario.getRol())
                        .build())
                .build();
    }
}
