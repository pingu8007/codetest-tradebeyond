package apiserver.controller;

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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import apiserver.dto.OrderCreateDTO;
import apiserver.dto.OrderDTO;
import apiserver.dto.OrderPatchDTO;
import apiserver.service.OrderService;

@RestController
@RequestMapping("/api/order")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @GetMapping("/{userId}")
  public CollectionModel<EntityModel<OrderDTO>> getOrdersByUser(@PathVariable Long userId) {
    List<EntityModel<OrderDTO>> orders = orderService.getOrdersByUserId(userId).stream()
        .map(dto -> EntityModel.of(dto,
            linkTo(methodOn(OrderController.class).patchOrder(dto.getOrderId(), null))
                .withSelfRel(),
            linkTo(methodOn(OrderController.class).getOrdersByUser(userId)).withRel("orders")))
        .collect(Collectors.toList());

    return CollectionModel.of(orders,
        linkTo(methodOn(OrderController.class).getOrdersByUser(userId)).withSelfRel());
  }

  @PostMapping
  public ResponseEntity<EntityModel<OrderDTO>> createOrder(@RequestBody OrderCreateDTO dto) {
    OrderDTO created = orderService.createOrder(dto);
    EntityModel<OrderDTO> model = EntityModel.of(created,
        linkTo(methodOn(OrderController.class).patchOrder(created.getOrderId(), null))
            .withSelfRel(),
        linkTo(methodOn(OrderController.class).getOrdersByUser(created.getUserId()))
            .withRel("orders"));

    URI location = linkTo(methodOn(OrderController.class).patchOrder(created.getOrderId(), null))
        .toUri();
    return ResponseEntity.created(location).body(model);
  }

  @PatchMapping("/{order_id}")
  public EntityModel<OrderDTO> patchOrder(@PathVariable("order_id") Long orderId,
      @RequestBody OrderPatchDTO dto) {
    OrderDTO updated = orderService.patchOrder(orderId, dto);
    return EntityModel.of(updated,
        linkTo(methodOn(OrderController.class).patchOrder(orderId, null)).withSelfRel(),
        linkTo(methodOn(OrderController.class).getOrdersByUser(updated.getUserId()))
            .withRel("orders"));
  }

  @DeleteMapping("/{order_id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteOrder(@PathVariable("order_id") Long orderId) {
    orderService.deleteOrder(orderId);
  }
}
