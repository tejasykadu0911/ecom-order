package com.ecommerce.order.controllers;


import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartItemResponse;
import com.ecommerce.order.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<String> addToCart(@RequestHeader("X-User-Id") String userId,
                                          @RequestBody CartItemRequest request) {
        if(!cartService.addToCart(userId,request)){
            return ResponseEntity.badRequest().body("Product out of stock or User not found or Product not found");
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeFromCart(@RequestHeader("X-User-Id") String userId,
                                               @PathVariable Long productId){

        boolean deleted = cartService.deleteItemFromCart(userId,productId);
        return deleted?ResponseEntity.noContent().build():ResponseEntity.notFound().build();

    }


    @GetMapping("/usercart")
    public ResponseEntity<List<CartItemResponse>> getCartItemForUser(@RequestHeader("X-User-Id") String userId){
        return ResponseEntity.ok(cartService.getCart(userId));
    }


}
