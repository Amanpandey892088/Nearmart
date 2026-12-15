package com.nearmart.nearmart.controller;

import com.nearmart.nearmart.dto.OrderRequestDto;
import com.nearmart.nearmart.dto.OrderResponseDto;
import com.nearmart.nearmart.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> placeOrder(@AuthenticationPrincipal Long userId,
                                                       @Valid @RequestBody OrderRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(userId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrder(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.getOrderById(id, userId));
    }

    @GetMapping("/purchases")
    public ResponseEntity<List<OrderResponseDto>> myPurchases(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByBuyer(userId));
    }

    @GetMapping("/sales")
    public ResponseEntity<List<OrderResponseDto>> mySales(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.getOrdersBySeller(userId));
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<OrderResponseDto> accept(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.acceptOrder(id, userId));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<OrderResponseDto> reject(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.rejectOrder(id, userId));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<OrderResponseDto> complete(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.completeOrder(id, userId));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponseDto> cancel(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(orderService.cancelOrder(id, userId));
    }
}