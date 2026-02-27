package apiserver.dto;

import lombok.Data;

@Data
public class OrderCreateDTO {
  private Long userId;
  private Long productId;
  private String orderAmount;
}
