package apiserver.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apiserver.dto.OrderCreateDTO;
import apiserver.dto.OrderDTO;
import apiserver.dto.OrderPatchDTO;
import apiserver.entity.Order;
import apiserver.entity.Product;
import apiserver.entity.User;
import apiserver.exception.ResourceNotFoundException;
import apiserver.repo.OrderRepository;
import apiserver.repo.ProductRepository;
import apiserver.repo.UserRepository;

@Service
@Transactional
public class OrderService {

  private final OrderRepository orderRepository;
  private final UserRepository userRepository;
  private final ProductRepository productRepository;

  public OrderService(OrderRepository orderRepository, UserRepository userRepository,
      ProductRepository productRepository) {
    this.orderRepository = orderRepository;
    this.userRepository = userRepository;
    this.productRepository = productRepository;
  }

  public OrderDTO createOrder(OrderCreateDTO dto) {
    User user = userRepository.findById(dto.getUserId())
        .orElseThrow(() -> new ResourceNotFoundException("User", dto.getUserId()));
    Product product = productRepository.findById(dto.getProductId())
        .orElseThrow(() -> new ResourceNotFoundException("Product", dto.getProductId()));

    Order order = new Order();
    order.setUser(user);
    order.setProduct(product);
    order.setOrderAmount(new BigDecimal(dto.getOrderAmount()));

    Order saved = orderRepository.save(order);
    return mapToOrderDTO(saved);
  }

  public OrderDTO patchOrder(Long orderId, OrderPatchDTO dto) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

    if (dto.getOrderAmount() != null) {
      order.setOrderAmount(new BigDecimal(dto.getOrderAmount()));
    }

    Order saved = orderRepository.save(order);
    return mapToOrderDTO(saved);
  }

  public void deleteOrder(Long orderId) {
    orderRepository.findById(orderId)
        .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    orderRepository.deleteById(orderId);
  }

  public List<OrderDTO> getOrdersByUserId(Long userId) {
    userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    return orderRepository.findByUser_UserId(userId)
        .stream()
        .map(this::mapToOrderDTO)
        .collect(Collectors.toList());
  }

  public List<OrderDTO> getAllOrders() {
    return orderRepository.findAll().stream()
        .map(this::mapToOrderDTO)
        .collect(Collectors.toList());
  }

  public OrderDTO getOrderById(Long orderId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    return mapToOrderDTO(order);
  }

  public OrderDTO updateOrder(Long orderId, OrderCreateDTO dto) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    User user = userRepository.findById(dto.getUserId())
        .orElseThrow(() -> new ResourceNotFoundException("User", dto.getUserId()));
    Product product = productRepository.findById(dto.getProductId())
        .orElseThrow(() -> new ResourceNotFoundException("Product", dto.getProductId()));

    order.setUser(user);
    order.setProduct(product);
    order.setOrderAmount(new BigDecimal(dto.getOrderAmount()));

    Order saved = orderRepository.save(order);
    return mapToOrderDTO(saved);
  }

  private OrderDTO mapToOrderDTO(Order order) {
    OrderDTO dto = new OrderDTO();
    dto.setOrderId(order.getOrderId());
    dto.setUserId(order.getUser().getUserId());
    dto.setProductId(order.getProduct().getProductId());
    dto.setOrderAmount(order.getOrderAmount().toPlainString());

    BigDecimal unitPrice = order.getProduct().getUnitPrice();
    BigDecimal taxRate = order.getProduct().getProductCategory().getTaxRate();
    BigDecimal totalCost = order.getOrderAmount()
        .multiply(unitPrice)
        .multiply(BigDecimal.ONE.add(taxRate));
    dto.setTotalCost(totalCost.toPlainString());

    return dto;
  }
}
