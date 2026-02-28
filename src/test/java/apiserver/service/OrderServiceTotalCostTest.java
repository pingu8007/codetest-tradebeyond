package apiserver.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import apiserver.dto.OrderCreateDTO;
import apiserver.dto.OrderDTO;
import apiserver.entity.Order;
import apiserver.entity.Product;
import apiserver.entity.ProductCategory;
import apiserver.entity.User;
import apiserver.repo.OrderRepository;
import apiserver.repo.ProductRepository;
import apiserver.repo.UserRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTotalCostTest {

  @Mock
  private OrderRepository orderRepository;
  @Mock
  private UserRepository userRepository;
  @Mock
  private ProductRepository productRepository;

  private OrderService orderService;

  @BeforeEach
  void setUp() {
    orderService = new OrderService(orderRepository, userRepository, productRepository);
  }

  // --- helpers ---

  private ProductCategory category(String taxRate) {
    ProductCategory c = new ProductCategory();
    c.setCategoryId(1L);
    c.setTaxRate(new BigDecimal(taxRate));
    return c;
  }

  private Product product(long id, String unitPrice, String taxRate) {
    Product p = new Product();
    p.setProductId(id);
    p.setUnitPrice(new BigDecimal(unitPrice));
    p.setProductCategory(category(taxRate));
    return p;
  }

  private Order order(long id, User user, Product product, String amount) {
    Order o = new Order();
    o.setOrderId(id);
    o.setUser(user);
    o.setProduct(product);
    o.setOrderAmount(new BigDecimal(amount));
    return o;
  }

  private User user(long id) {
    User u = new User();
    u.setUserId(id);
    u.setUsername("user" + id);
    return u;
  }

  // --- tests ---

  @Test
  void totalCost_standardCase() {
    // amount=2, price=100.00, tax=0.10 → 2 * 100.00 * 1.10 = 220.00
    Product p = product(1L, "100.00", "0.10");
    User u = user(1L);
    Order o = order(10L, u, p, "2");

    when(orderRepository.findById(10L)).thenReturn(Optional.of(o));

    OrderDTO dto = orderService.getOrderById(10L);

    assertThat(new BigDecimal(dto.getTotalCost())).isEqualByComparingTo("220.00");
  }

  @Test
  void totalCost_zeroTaxRate() {
    // amount=1, price=50.00, tax=0.00 → 50.00
    Product p = product(2L, "50.00", "0.00");
    User u = user(1L);
    Order o = order(11L, u, p, "1");

    when(orderRepository.findById(11L)).thenReturn(Optional.of(o));

    OrderDTO dto = orderService.getOrderById(11L);

    assertThat(new BigDecimal(dto.getTotalCost())).isEqualByComparingTo("50.00");
  }

  @Test
  void totalCost_fractionalUnitPrice() {
    // amount=3, price=9.99, tax=0.05 → 3 * 9.99 * 1.05 = 31.4685
    Product p = product(3L, "9.99", "0.05");
    User u = user(1L);
    Order o = order(12L, u, p, "3");

    when(orderRepository.findById(12L)).thenReturn(Optional.of(o));

    OrderDTO dto = orderService.getOrderById(12L);

    assertThat(new BigDecimal(dto.getTotalCost())).isEqualByComparingTo("31.4685");
  }

  @Test
  void totalCost_highTaxRate() {
    // amount=1, price=200.00, tax=0.25 → 250.00
    Product p = product(4L, "200.00", "0.25");
    User u = user(1L);
    Order o = order(13L, u, p, "1");

    when(orderRepository.findById(13L)).thenReturn(Optional.of(o));

    OrderDTO dto = orderService.getOrderById(13L);

    assertThat(new BigDecimal(dto.getTotalCost())).isEqualByComparingTo("250.00");
  }

  @Test
  void totalCost_calculatedOnCreateOrder() {
    // amount=2, price=100.00, tax=0.20 → 240.00
    User u = user(1L);
    Product p = product(5L, "100.00", "0.20");
    Order saved = order(20L, u, p, "2");

    OrderCreateDTO dto = new OrderCreateDTO();
    dto.setUserId(1L);
    dto.setProductId(5L);
    dto.setOrderAmount("2");

    when(userRepository.findById(1L)).thenReturn(Optional.of(u));
    when(productRepository.findById(5L)).thenReturn(Optional.of(p));
    when(orderRepository.save(org.mockito.ArgumentMatchers.any(Order.class))).thenReturn(saved);

    OrderDTO result = orderService.createOrder(dto);

    assertThat(new BigDecimal(result.getTotalCost())).isEqualByComparingTo("240.00");
  }

  @Test
  void totalCost_recalculatedOnUpdateOrder() {
    // original: amount=1, price=50.00, tax=0.10 → 55.00
    // after PUT: amount=3, price=100.00, tax=0.20 → 360.00
    User u = user(1L);
    Product oldProduct = product(6L, "50.00", "0.10");
    Order existing = order(30L, u, oldProduct, "1");

    Product newProduct = product(7L, "100.00", "0.20");
    Order updated = order(30L, u, newProduct, "3");

    OrderCreateDTO dto = new OrderCreateDTO();
    dto.setUserId(1L);
    dto.setProductId(7L);
    dto.setOrderAmount("3");

    when(orderRepository.findById(30L)).thenReturn(Optional.of(existing));
    when(userRepository.findById(1L)).thenReturn(Optional.of(u));
    when(productRepository.findById(7L)).thenReturn(Optional.of(newProduct));
    when(orderRepository.save(org.mockito.ArgumentMatchers.any(Order.class))).thenReturn(updated);

    OrderDTO result = orderService.updateOrder(30L, dto);

    assertThat(new BigDecimal(result.getTotalCost())).isEqualByComparingTo("360.00");
  }

  @Test
  void totalCost_largeQuantity() {
    // amount=100, price=9.99, tax=0.10 → 100 * 9.99 * 1.10 = 1098.90
    Product p = product(8L, "9.99", "0.10");
    User u = user(1L);
    Order o = order(40L, u, p, "100");

    when(orderRepository.findById(40L)).thenReturn(Optional.of(o));

    OrderDTO dto = orderService.getOrderById(40L);

    assertThat(new BigDecimal(dto.getTotalCost())).isEqualByComparingTo("1098.90");
  }
}
