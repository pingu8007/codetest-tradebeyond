package apiserver.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apiserver.dto.ProductCategoryCreateDTO;
import apiserver.dto.ProductCategoryDTO;
import apiserver.entity.ProductCategory;
import apiserver.exception.ResourceNotFoundException;
import apiserver.repo.ProductCategoryRepository;

@Service
@Transactional
public class ProductCategoryService {

  private final ProductCategoryRepository productCategoryRepository;

  public ProductCategoryService(ProductCategoryRepository productCategoryRepository) {
    this.productCategoryRepository = productCategoryRepository;
  }

  public List<ProductCategoryDTO> getAllCategories() {
    return productCategoryRepository.findAll().stream()
        .map(this::mapToCategoryDTO)
        .collect(Collectors.toList());
  }

  public ProductCategoryDTO getCategoryById(Long id) {
    ProductCategory category = productCategoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", id));
    return mapToCategoryDTO(category);
  }

  public ProductCategoryDTO createCategory(ProductCategoryCreateDTO dto) {
    ProductCategory category = new ProductCategory();
    category.setCategoryName(dto.getCategoryName());
    category.setTaxRate(new BigDecimal(dto.getTaxRate()));
    ProductCategory saved = productCategoryRepository.save(category);
    return mapToCategoryDTO(saved);
  }

  public ProductCategoryDTO updateCategory(Long id, ProductCategoryCreateDTO dto) {
    ProductCategory category = productCategoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", id));
    category.setCategoryName(dto.getCategoryName());
    category.setTaxRate(new BigDecimal(dto.getTaxRate()));
    ProductCategory saved = productCategoryRepository.save(category);
    return mapToCategoryDTO(saved);
  }

  public void deleteCategory(Long id) {
    productCategoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", id));
    productCategoryRepository.deleteById(id);
  }

  private ProductCategoryDTO mapToCategoryDTO(ProductCategory category) {
    ProductCategoryDTO dto = new ProductCategoryDTO();
    dto.setCategoryId(category.getCategoryId());
    dto.setCategoryName(category.getCategoryName());
    dto.setTaxRate(category.getTaxRate().toPlainString());
    return dto;
  }
}
