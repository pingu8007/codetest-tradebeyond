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

import apiserver.dto.ProductCreateDTO;
import apiserver.dto.ProductDTO;
import apiserver.service.ProductService;

@RestController
@RequestMapping("/api/v2/product")
public class ProductV2Controller {

  private final ProductService productService;

  public ProductV2Controller(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping
  public CollectionModel<EntityModel<ProductDTO>> getAllProducts() {
    List<EntityModel<ProductDTO>> products = productService.getAllProducts().stream()
        .map(dto -> EntityModel.of(dto,
            linkTo(methodOn(ProductV2Controller.class).getProductById(dto.getProductId())).withSelfRel(),
            linkTo(methodOn(ProductV2Controller.class).getAllProducts()).withRel("products")))
        .collect(Collectors.toList());
    return CollectionModel.of(products,
        linkTo(methodOn(ProductV2Controller.class).getAllProducts()).withSelfRel());
  }

  @GetMapping("/{productId}")
  public EntityModel<ProductDTO> getProductById(@PathVariable Long productId) {
    ProductDTO dto = productService.getProductById(productId);
    return EntityModel.of(dto,
        linkTo(methodOn(ProductV2Controller.class).getProductById(productId)).withSelfRel(),
        linkTo(methodOn(ProductV2Controller.class).getAllProducts()).withRel("products"));
  }

  @PostMapping
  public ResponseEntity<EntityModel<ProductDTO>> createProduct(@RequestBody ProductCreateDTO dto) {
    ProductDTO created = productService.createProduct(dto);
    EntityModel<ProductDTO> model = EntityModel.of(created,
        linkTo(methodOn(ProductV2Controller.class).getProductById(created.getProductId())).withSelfRel(),
        linkTo(methodOn(ProductV2Controller.class).getAllProducts()).withRel("products"));
    URI location = linkTo(methodOn(ProductV2Controller.class).getProductById(created.getProductId())).toUri();
    return ResponseEntity.created(location).body(model);
  }

  @PutMapping("/{productId}")
  public EntityModel<ProductDTO> updateProduct(@PathVariable Long productId,
      @RequestBody ProductCreateDTO dto) {
    ProductDTO updated = productService.updateProduct(productId, dto);
    return EntityModel.of(updated,
        linkTo(methodOn(ProductV2Controller.class).getProductById(productId)).withSelfRel(),
        linkTo(methodOn(ProductV2Controller.class).getAllProducts()).withRel("products"));
  }

  @DeleteMapping("/{productId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteProduct(@PathVariable Long productId) {
    productService.deleteProduct(productId);
  }
}
