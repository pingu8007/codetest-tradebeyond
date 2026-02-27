package apiserver.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import apiserver.dto.ProductDTO;
import apiserver.service.ProductService;

@RestController
@RequestMapping("/api/product")
public class ProductController {

  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping("/{product_id}")
  public EntityModel<ProductDTO> getProduct(@PathVariable("product_id") Long productId) {
    ProductDTO dto = productService.getProductById(productId);
    return EntityModel.of(dto,
        linkTo(methodOn(ProductController.class).getProduct(productId)).withSelfRel());
  }
}
