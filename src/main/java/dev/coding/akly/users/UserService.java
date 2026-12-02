package dev.coding.akly.users;

import dev.coding.akly.exceptions.ForbiddenOperationException;
import dev.coding.akly.exceptions.ResourceAlreadyExistsException;
import dev.coding.akly.exceptions.UserNotFoundException;
import dev.coding.akly.images.Image;
import dev.coding.akly.images.ImageRepository;
import dev.coding.akly.images.ImageService;
import dev.coding.akly.images.ImageUtils;
import dev.coding.akly.users.dtos.UserResponseDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ImageService imageService;
    private final UserRepository userRepository;
    private final ImageRepository imageRepository;
    private final ImageUtils imageUtils;
    private final UserMapper userMapper;

    @Transactional
    public UserResponseDto changeProfilePicture(
            String email,
            UUID userId,
            MultipartFile image
    ) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("user not found"));

        if (!user.getId().equals(userId)) {
            throw new ForbiddenOperationException("You are not authorized to perform this action");
        }

        Image savedImage = imageService.uploadImage(image, "/images/profiles");
        user.setImage(savedImage);

        userRepository.save(user);

        return userMapper.toUserResponseTo(user, imageUtils.getImageUrl(savedImage.getImageKey()));
    }

    public void assertEmailAvailable(String email) {
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isPresent()) {
            throw new ResourceAlreadyExistsException("user already exists.");
        }
    }

    public void deleteUserById(
            UUID userId
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(
                        () -> new UserNotFoundException("user not found")
                );
        user.setEnabled(false);

        userRepository.save(user);
    }
}
