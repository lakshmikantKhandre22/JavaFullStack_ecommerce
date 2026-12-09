package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.WishlistItemResponse;
import com.ecommerce_backend.entity.Product;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.entity.Wishlist;
import com.ecommerce_backend.entity.WishlistItem;
import com.ecommerce_backend.exception.DuplicateResourceException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.ProductRepository;
import com.ecommerce_backend.repository.UserRepository;
import com.ecommerce_backend.repository.WishlistItemRepository;
import com.ecommerce_backend.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public WishlistService(WishlistRepository wishlistRepository,
                           WishlistItemRepository wishlistItemRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<WishlistItemResponse> addProduct(String email, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(email);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is not available.");
        }

        if (wishlistItemRepository.findByWishlistIdAndProductId(wishlist.getId(), productId).isPresent()) {
            throw new DuplicateResourceException("Product is already in the wishlist.");
        }

        wishlistItemRepository.save(new WishlistItem(wishlist, product));
        return getWishlist(email);
    }

    @Transactional
    public List<WishlistItemResponse> removeProduct(String email, Long productId) {
        Wishlist wishlist = getWishlistByEmail(email);

        WishlistItem item = wishlistItemRepository
                .findByWishlistIdAndProductId(wishlist.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product is not in the wishlist."));

        wishlistItemRepository.delete(item);
        return getWishlist(email);
    }

    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getWishlist(String email) {
        Wishlist wishlist = wishlistRepository.findByUserId(findUser(email).getId()).orElse(null);

        if (wishlist == null) {
            return List.of();
        }

        return wishlist.getItems().stream()
                .filter(item -> item.getProduct().isActive())
                .map(this::toResponse)
                .toList();
    }

    private Wishlist getOrCreateWishlist(String email) {
        User user = findUser(email);
        return wishlistRepository.findByUserId(user.getId())
                .orElseGet(() -> wishlistRepository.save(new Wishlist(user)));
    }

    private Wishlist getWishlistByEmail(String email) {
        User user = findUser(email);
        return wishlistRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found."));
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private WishlistItemResponse toResponse(WishlistItem item) {
        Product product = item.getProduct();
        return new WishlistItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getPrice(),
                product.isActive()
        );
    }
}
