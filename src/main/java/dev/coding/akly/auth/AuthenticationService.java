package dev.coding.akly.auth;

import dev.coding.akly.auth.dtos.LoginRequestDto;
import dev.coding.akly.auth.dtos.LoginResponseDto;
import dev.coding.akly.security.JwtService;
import dev.coding.akly.security.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    public LoginResponseDto login(@Valid LoginRequestDto requestDto) {
        System.out.println("Hello");
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        requestDto.getEmail(),
                        requestDto.getPassword()
                )
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(requestDto.getEmail());

        Map<String, Object> claims = new HashMap<>();
        String token = jwtService.generateToken(claims, userDetails);
        return new LoginResponseDto(token);
    }
}
