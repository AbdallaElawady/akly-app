package dev.coding.akly.security;

import dev.coding.akly.exceptions.UserNotFoundException;
import dev.coding.akly.users.User;
import dev.coding.akly.users.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(@NonNull String email) {
        User user = userRepository.findByEmailWithRole(email)
                .orElseThrow(() -> new UserNotFoundException("User not found."));


        return new SecurityUser(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                List.of(user.getRole()),
                user.isEnabled()
        );
    }
}
