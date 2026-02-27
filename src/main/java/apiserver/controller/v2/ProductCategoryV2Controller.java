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

import apiserver.dto.ProductCategoryCreateDTO;
import apiserver.dto.ProductCategoryDTO;
import apiserver.service.ProductCategoryService;

@RestController
@RequestMapping("/api/v2/category")
public class ProductCategoryV2Controller {

  private final ProductCategoryService productCategoryService;

  public ProductCategoryV2Controller(ProductCategoryService productCategoryService) {
    this.productCategoryService = productCategoryService;
  }

  @GetMapping
  public CollectionModel<EntityModel<ProductCategoryDTO>> getAllCategories() {
    List<EntityModel<ProductCategoryDTO>> categories = productCategoryService.getAllCategories().stream()
        .map(dto -> EntityModel.of(dto,
            linkTo(methodOn(ProductCategoryV2Controller.class).getCategoryById(dto.getCategoryId())).withSelfRel(),
            linkTo(methodOn(ProductCategoryV2Controller.class).getAllCategories()).withRel("categories")))
        .collect(Collectors.toList());
    return CollectionModel.of(categories,
        linkTo(methodOn(ProductCategoryV2Controller.class).getAllCategories()).withSelfRel());
  }

  @GetMapping("/{categoryId}")
  public EntityModel<ProductCategoryDTO> getCategoryById(@PathVariable Long categoryId) {
    ProductCategoryDTO dto = productCategoryService.getCategoryById(categoryId);
    return EntityModel.of(dto,
        linkTo(methodOn(ProductCategoryV2Controller.class).getCategoryById(categoryId)).withSelfRel(),
        linkTo(methodOn(ProductCategoryV2Controller.class).getAllCategories()).withRel("categories"));
  }

  @PostMapping
  public ResponseEntity<EntityModel<ProductCategoryDTO>> createCategory(@RequestBody ProductCategoryCreateDTO dto) {
    ProductCategoryDTO created = productCategoryService.createCategory(dto);
    EntityModel<ProductCategoryDTO> model = EntityModel.of(created,
        linkTo(methodOn(ProductCategoryV2Controller.class).getCategoryById(created.getCategoryId())).withSelfRel(),
        linkTo(methodOn(ProductCategoryV2Controller.class).getAllCategories()).withRel("categories"));
    URI location = linkTo(methodOn(ProductCategoryV2Controller.class).getCategoryById(created.getCategoryId())).toUri();
    return ResponseEntity.created(location).body(model);
  }

  @PutMapping("/{categoryId}")
  public EntityModel<ProductCategoryDTO> updateCategory(@PathVariable Long categoryId,
      @RequestBody ProductCategoryCreateDTO dto) {
    ProductCategoryDTO updated = productCategoryService.updateCategory(categoryId, dto);
    return EntityModel.of(updated,
        linkTo(methodOn(ProductCategoryV2Controller.class).getCategoryById(categoryId)).withSelfRel(),
        linkTo(methodOn(ProductCategoryV2Controller.class).getAllCategories()).withRel("categories"));
  }

  @DeleteMapping("/{categoryId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteCategory(@PathVariable Long categoryId) {
    productCategoryService.deleteCategory(categoryId);
  }
}
