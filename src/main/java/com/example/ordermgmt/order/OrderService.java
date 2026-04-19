package com.example.ordermgmt.order;

import com.example.ordermgmt.common.exception.ResourceNotFoundException;
import com.example.ordermgmt.notification.NotificationService;
import com.example.ordermgmt.product.InventoryService;
import com.example.ordermgmt.product.ProductDTO;
import com.example.ordermgmt.product.ProductService;
import com.example.ordermgmt.user.UserDTO;
import com.example.ordermgmt.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;

    public OrderService(OrderRepository orderRepository,
                        UserService userService,
                        ProductService productService,
                        InventoryService inventoryService,
                        NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
    }

    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        log.info("Creating order for customerId={} with {} item(s)",
                request.customerId(), request.items().size());

        UserDTO customer = userService.getUser(request.customerId());

        List<OrderItem> items = request.items().stream()
                .map(this::toDomainItem)
                .toList();

        items.forEach(item -> inventoryService.reserve(item.getSku(), item.getQuantity()));

        Order order = new Order(customer.id(), items);
        Order saved = orderRepository.save(order);

        notificationService.sendOrderCreatedNotification(customer.email(), saved.getId());
        log.info("Created orderId={} customerId={} total={}",
                saved.getId(), saved.getCustomerId(), saved.getTotalAmount());
        return OrderMapper.toDTO(saved);
    }

    public OrderDTO getOrder(Long orderId) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));
        return OrderMapper.toDTO(order);
    }

    public List<OrderDTO> listOrdersForCustomer(Long customerId) {
        Objects.requireNonNull(customerId, "customerId must not be null");
        return orderRepository.findByCustomerId(customerId).stream()
                .map(OrderMapper::toDTO)
                .toList();
    }

    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

        order.cancel();
        order.getItems().forEach(item -> inventoryService.release(item.getSku(), item.getQuantity()));
        log.info("Cancelled orderId={}", orderId);
        return OrderMapper.toDTO(order);
    }

    private OrderItem toDomainItem(CreateOrderRequest.LineItem line) {
        ProductDTO product = productService.getBySku(line.sku());
        return new OrderItem(product.sku(), line.quantity(), product.unitPrice());
    }
}
