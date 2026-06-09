package com.ecommerce.order.clients;

import com.ecommerce.order.dto.UserDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface UserClient {

    @GetExchange("/api/users/{id}")
    UserDto findById(@PathVariable Long id);
}