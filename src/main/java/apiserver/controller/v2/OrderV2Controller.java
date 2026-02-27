package apiserver.controller.v2;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import apiserver.dto.OrderCreateDTO;
import apiserver.dto.OrderDTO;
import apiserver.service.OrderService;

@RestController
@RequestMapping("/api/v2/order")
public class OrderV2Controller {

  private final OrderService orderService;

  public OrderV2Controller(OrderService orderService) {
    this.orderService = orderService;
  }

  @GetMapping
  public CollectionModel<EntityModel<OrderDTO>> getAllOrders() {
    List<EntityModel<OrderDTO>> orders = orderService.getAllOrders().stream()
        .map(dto -> EntityModel.of(dto,
            linkTo(methodOn(OrderV2Controller.class).getOrderById(dto.getOrderId())).withSelfRel(),
            linkTo(methodOn(OrderV2Controller.class).getAllOrders()).withRel("orders")))
        .collect(Collectors.toList());
    return CollectionModel.of(orders,
        linkTo(methodOn(OrderV2Controller.class).getAllOrders()).withSelfRel());
  }

  @GetMapping("/{orderId}")
  public EntityModel<OrderDTO> getOrderById(@PathVariable Long orderId) {
    OrderDTO dto = orderService.getOrderById(orderId);
    return EntityModel.of(dto,
        linkTo(methodOn(OrderV2Controller.class).getOrderById(orderId)).withSelfRel(),
        linkTo(methodOn(OrderV2Controller.class).getAllOrders()).withRel("orders"));
  }

  @PostMapping
  public ResponseEntity<EntityModel<OrderDTO>> createOrder(@RequestBody OrderCreateDTO dto) {
    OrderDTO created = orderService.createOrder(dto);
    EntityModel<OrderDTO> model = EntityModel.of(created,
        linkTo(methodOn(OrderV2Controller.class).getOrderById(created.getOrderId())).withSelfRel(),
        linkTo(methodOn(OrderV2Controller.class).getAllOrders()).withRel("orders"));
    URI location = linkTo(methodOn(OrderV2Controller.class).getOrderById(created.getOrderId())).toUri();
    return ResponseEntity.created(location).body(model);
  }

  @PutMapping("/{orderId}")
  public EntityModel<OrderDTO> updateOrder(@PathVariable Long orderId,
      @RequestBody OrderCreateDTO dto) {
    OrderDTO updated = orderService.updateOrder(orderId, dto);
    return EntityModel.of(updated,
        linkTo(methodOn(OrderV2Controller.class).getOrderById(orderId)).withSelfRel(),
        linkTo(methodOn(OrderV2Controller.class).getAllOrders()).withRel("orders"));
  }

  @DeleteMapping("/{orderId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteOrder(@PathVariable Long orderId) {
    orderService.deleteOrder(orderId);
  }
}
