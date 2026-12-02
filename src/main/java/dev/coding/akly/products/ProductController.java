package dev.coding.akly.products;

import dev.coding.akly.products.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/restaurants/{restaurantId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDto addProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("restaurantId") UUID restaurantId,
            @Valid @RequestBody CreateProductRequestDto dto
    ) throws IOException {
        return productService.addProduct(userDetails.getUsername(), restaurantId, dto);
    }

    @PostMapping(
            value = "/restaurants/{restaurantId}/products/{productId}/images",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDto addProductImages(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("restaurantId") UUID restaurantId,
            @PathVariable("productId") UUID productId,
            @RequestParam("image") MultipartFile image,
            @RequestParam(defaultValue = "false") boolean isPrimary,
            @Valid @Min(0) @RequestParam(defaultValue = "0") Integer displayOrder

    ) throws IOException {
        return productService.addProductImages(
                userDetails.getUsername(),
                restaurantId,
                productId,
                image,
                isPrimary,
                displayOrder
        );
    }

    @GetMapping("/restaurants/{restaurantId}/products/{productId}")
    public ProductResponseDto getProduct(
            @PathVariable("restaurantId") UUID restaurantId,
            @PathVariable("productId") UUID productId
    ) {
        return productService.getProduct(restaurantId, productId);
    }

    @GetMapping("/restaurants/{restaurantId}/products")
    public Page<GetPageProductResponseDto> getAllProducts(
            @PageableDefault Pageable pageable,
            @PathVariable("restaurantId") UUID restaurantId
    ) {
        return productService.getAllActiveByRestaurantId(restaurantId, pageable);
    }

    @DeleteMapping("/restaurants/{restaurantId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("restaurantId") UUID restaurantId,
            @PathVariable("productId") UUID productId
    ) {
        productService.deleteProduct(userDetails.getUsername(), restaurantId, productId);
    }

    @PatchMapping("/restaurants/{restaurantId}/products/{productId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeProductStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("restaurantId") UUID restaurantId,
            @PathVariable("productId") UUID productId
    ) {
        productService.changeProductStatus(userDetails.getUsername(), restaurantId, productId);
    }
}
