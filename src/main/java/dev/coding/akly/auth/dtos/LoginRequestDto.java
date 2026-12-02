package dev.coding.akly.auth.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LoginRequestDto {

    @NotBlank(message = "Email required")
    @Email(message = "Please Enter a correct email")
    private String email;

    @NotBlank(message = "Password required")
    @Length(min = 8, max = 20, message = "Password must be at least 8 characters and at most 20")
    private String password;
}
