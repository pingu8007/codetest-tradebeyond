package apiserver.dto;

import lombok.Data;

@Data
public class ProductCategoryCreateDTO {
  private String categoryName;
  private String taxRate;
}
