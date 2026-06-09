package com.ecommerce.order.services;

import com.ecommerce.order.clients.UserClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartItemResponse;
import com.ecommerce.order.models.CartItem;
import com.ecommerce.order.respository.CartItemRepository;
import com.ecommerce.product.client.ProductClient;
import com.ecommerce.product.dto.ProductResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final ProductClient productClient;
    private final UserClient userClient;
    private final CartItemRepository cartItemRepository;

    public boolean addToCart(String userId, CartItemRequest request) {
        ProductResponse product;
        try {
            product = productClient.findById(request.getProductId());
            userClient.findById(Long.valueOf(userId));
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        }

        if (product.getStockQuantity() < request.getQuantity()) return false;

        Long uid = Long.valueOf(userId);
        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(uid, request.getProductId());

        if (existingCartItem != null) {
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(existingCartItem.getQuantity())));
            cartItemRepository.save(existingCartItem);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(uid);
            cartItem.setProductId(product.getId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItemRepository.save(cartItem);
        }

        return true;
    }

    public boolean deleteItemFromCart(String userId, Long productId) {
        try {
            productClient.findById(productId);
            userClient.findById(Long.valueOf(userId));
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        }

        cartItemRepository.deleteByUserIdAndProductId(Long.valueOf(userId), productId);
        return true;
    }

    public List<CartItemResponse> getCart(String userId) {
        try {
            userClient.findById(Long.valueOf(userId));
        } catch (HttpClientErrorException.NotFound e) {
            return List.of();
        }

        return cartItemRepository.findByUserId(Long.valueOf(userId))
                .stream()
                .map(this::mapToCartItemResponse)
                .toList();
    }

    private CartItemResponse mapToCartItemResponse(CartItem cartItem) {
        ProductResponse product = null;
        try {
            product = productClient.findById(cartItem.getProductId());
        } catch (HttpClientErrorException.NotFound ignored) {
        }

        CartItemResponse response = new CartItemResponse();
        response.setProductId(cartItem.getProductId());
        response.setProduct(product);
        response.setQuantity(cartItem.getQuantity());
        response.setPrice(cartItem.getPrice());
        return response;
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(Long.valueOf(userId));
    }
}