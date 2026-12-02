package dev.coding.akly.customers;

import dev.coding.akly.customers.dto.CreateCustomerResponseDto;
import dev.coding.akly.users.dtos.UserRegisterDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CreateCustomerResponseDto> createCustomer(
            @Valid @RequestBody UserRegisterDto dto
    ) {
       return new ResponseEntity<>(
               customerService.createCustomer(dto),
               HttpStatus.CREATED
       );
    }

    @DeleteMapping("/{customerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomerById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("customerId")UUID customerId
    ) {
        customerService.deleteCustomerById(userDetails.getUsername(), customerId);
    }


}
