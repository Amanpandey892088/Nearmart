package com.nearmart.nearmart.service;

import com.nearmart.nearmart.dto.OrderRequestDto;
import com.nearmart.nearmart.dto.OrderResponseDto;
import com.nearmart.nearmart.exception.BusinessRuleException;
import com.nearmart.nearmart.exception.ForbiddenException;
import com.nearmart.nearmart.exception.ResourceNotFoundException;
import com.nearmart.nearmart.model.Listing;
import com.nearmart.nearmart.model.Order;
import com.nearmart.nearmart.model.OrderStatus;
import com.nearmart.nearmart.model.User;
import com.nearmart.nearmart.repository.ListingRepository;
import com.nearmart.nearmart.repository.OrderRepository;
import com.nearmart.nearmart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;

   @Transactional
public OrderResponseDto placeOrder(Long buyerId, OrderRequestDto dto) {
    User buyer = userRepository.findById(buyerId)
            .orElseThrow(() -> new ResourceNotFoundException("Buyer not found with id: " + buyerId));
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + dto.getListingId()));

        if (!Boolean.TRUE.equals(listing.getActive())) {
            throw new BusinessRuleException("This listing is no longer available");
        }
        if (listing.getSeller().getId().equals(buyer.getId())) {
            throw new BusinessRuleException("You cannot order your own listing");
        }
        if (dto.getQuantity() > listing.getQuantity()) {
            throw new BusinessRuleException("Only " + listing.getQuantity() + " units available");
        }

        Order order = new Order();
        order.setBuyer(buyer);
        order.setListing(listing);
        order.setQuantity(dto.getQuantity());
        order.setStatus(OrderStatus.PENDING);

        return toResponseDto(orderRepository.save(order));
    }

    @Transactional
    public OrderResponseDto acceptOrder(Long orderId, Long sellerId) {
        Order order = loadOrder(orderId);
        requireSeller(order, sellerId);
        requireStatus(order, OrderStatus.PENDING);

        Listing listing = order.getListing();
        if (order.getQuantity() > listing.getQuantity()) {
            throw new BusinessRuleException("Not enough stock left to accept this order");
        }

        listing.setQuantity(listing.getQuantity() - order.getQuantity());
        order.setStatus(OrderStatus.ACCEPTED);
        return toResponseDto(order);
    }

    @Transactional
    public OrderResponseDto rejectOrder(Long orderId, Long sellerId) {
        Order order = loadOrder(orderId);
        requireSeller(order, sellerId);
        requireStatus(order, OrderStatus.PENDING);

        order.setStatus(OrderStatus.REJECTED);
        return toResponseDto(order);
    }

    @Transactional
    public OrderResponseDto completeOrder(Long orderId, Long sellerId) {
        Order order = loadOrder(orderId);
        requireSeller(order, sellerId);
        requireStatus(order, OrderStatus.ACCEPTED);

        order.setStatus(OrderStatus.COMPLETED);
        return toResponseDto(order);
    }

    @Transactional
    public OrderResponseDto cancelOrder(Long orderId, Long buyerId) {
        Order order = loadOrder(orderId);
        if (!order.getBuyer().getId().equals(buyerId)) {
            throw new ForbiddenException("Only the buyer can cancel this order");
        }
        requireStatus(order, OrderStatus.PENDING);

        order.setStatus(OrderStatus.CANCELLED);
        return toResponseDto(order);
    }

   @Transactional(readOnly = true)
public OrderResponseDto getOrderById(Long id, Long userId) {
    Order order = loadOrder(id);
    boolean isBuyer = order.getBuyer().getId().equals(userId);
    boolean isSeller = order.getListing().getSeller().getId().equals(userId);
    if (!isBuyer && !isSeller) {
        throw new ForbiddenException("You are not part of this order");
    }
    return toResponseDto(order);
}

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersByBuyer(Long buyerId) {
        return orderRepository.findByBuyerId(buyerId).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersBySeller(Long sellerId) {
        return orderRepository.findByListingSellerId(sellerId).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    // ---- helpers ----

    private Order loadOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private void requireSeller(Order order, Long userId) {
        if (!order.getListing().getSeller().getId().equals(userId)) {
            throw new ForbiddenException("Only the seller of this listing can do that");
        }
    }

    private void requireStatus(Order order, OrderStatus expected) {
        if (order.getStatus() != expected) {
            throw new BusinessRuleException(
                    "Order is " + order.getStatus() + ", but must be " + expected + " for this action");
        }
    }

    private OrderResponseDto toResponseDto(Order order) {
        Listing listing = order.getListing();
        return new OrderResponseDto(
                order.getId(),
                listing.getId(),
                listing.getTitle(),
                order.getBuyer().getId(),
                order.getBuyer().getName(),
                listing.getSeller().getId(),
                listing.getSeller().getName(),
                order.getQuantity(),
                listing.getPrice() * order.getQuantity(),
                order.getStatus().name(),
                order.getCreatedAt()
        );
    }
}