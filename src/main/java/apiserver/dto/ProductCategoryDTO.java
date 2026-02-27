package apiserver.dto;

import org.springframework.hateoas.RepresentationModel;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ProductCategoryDTO extends RepresentationModel<ProductCategoryDTO> {
  private Long categoryId;
  private String categoryName;
  private String taxRate;
}
