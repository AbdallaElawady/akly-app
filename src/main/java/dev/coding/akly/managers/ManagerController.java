package dev.coding.akly.managers;

import dev.coding.akly.managers.dto.CreateManagerRequestDto;
import dev.coding.akly.managers.dto.CreateManagerResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/managers")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateManagerResponseDto createManager(
            @Valid @RequestBody CreateManagerRequestDto dto
    ) {
        return managerService.createManager(dto);
    }
}
