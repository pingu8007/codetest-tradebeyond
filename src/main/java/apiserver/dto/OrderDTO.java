package apiserver.dto;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Relation(collectionRelation = "orders")
public class OrderDTO extends RepresentationModel<OrderDTO> {
  private Long orderId;
  private Long userId;
  private Long productId;
  private String orderAmount;
  private String totalCost;
}
