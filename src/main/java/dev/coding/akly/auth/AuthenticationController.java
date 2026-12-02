package dev.coding.akly.auth;

import dev.coding.akly.auth.dtos.LoginRequestDto;
import dev.coding.akly.auth.dtos.LoginResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponseDto login(
            @Valid @RequestBody LoginRequestDto requestDto
    ) {
        return authenticationService.login(requestDto);
    }
}
