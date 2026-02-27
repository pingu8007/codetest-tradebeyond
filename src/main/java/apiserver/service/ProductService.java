package apiserver.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apiserver.dto.ProductCreateDTO;
import apiserver.dto.ProductDTO;
import apiserver.entity.Product;
import apiserver.entity.ProductCategory;
import apiserver.exception.ResourceNotFoundException;
import apiserver.repo.ProductCategoryRepository;
import apiserver.repo.ProductRepository;

@Service
@Transactional
public class ProductService {

  private final ProductRepository productRepository;
  private final ProductCategoryRepository productCategoryRepository;

  public ProductService(ProductRepository productRepository,
      ProductCategoryRepository productCategoryRepository) {
    this.productRepository = productRepository;
    this.productCategoryRepository = productCategoryRepository;
  }

  public ProductDTO getProductById(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    return mapToProductDTO(product);
  }

  public List<ProductDTO> getAllProducts() {
    return productRepository.findAll().stream()
        .map(this::mapToProductDTO)
        .collect(Collectors.toList());
  }

  public ProductDTO createProduct(ProductCreateDTO dto) {
    ProductCategory category = productCategoryRepository.findById(dto.getCategoryId())
        .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", dto.getCategoryId()));
    Product product = new Product();
    product.setProductCategory(category);
    product.setUnitPrice(new BigDecimal(dto.getUnitPrice()));
    Product saved = productRepository.save(product);
    return mapToProductDTO(saved);
  }

  public ProductDTO updateProduct(Long id, ProductCreateDTO dto) {
    Product product = productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    ProductCategory category = productCategoryRepository.findById(dto.getCategoryId())
        .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", dto.getCategoryId()));
    product.setProductCategory(category);
    product.setUnitPrice(new BigDecimal(dto.getUnitPrice()));
    Product saved = productRepository.save(product);
    return mapToProductDTO(saved);
  }

  public void deleteProduct(Long id) {
    productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    productRepository.deleteById(id);
  }

  private ProductDTO mapToProductDTO(Product product) {
    ProductDTO dto = new ProductDTO();
    dto.setProductId(product.getProductId());
    dto.setProductCategoryId(product.getProductCategory().getCategoryId());
    dto.setUnitPrice(product.getUnitPrice().toPlainString());
    return dto;
  }
}
