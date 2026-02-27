package apiserver.dto;

import lombok.Data;

@Data
public class ProductCreateDTO {
  private Long categoryId;
  private String unitPrice;
}
