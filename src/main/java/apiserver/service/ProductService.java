package apiserver.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apiserver.dto.ProductDTO;
import apiserver.entity.Product;
import apiserver.exception.ResourceNotFoundException;
import apiserver.repo.ProductRepository;

@Service
@Transactional
public class ProductService {

  private final ProductRepository productRepository;

  public ProductService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  public ProductDTO getProductById(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    return mapToProductDTO(product);
  }

  private ProductDTO mapToProductDTO(Product product) {
    ProductDTO dto = new ProductDTO();
    dto.setProductId(product.getProductId());
    dto.setProductCategoryId(product.getProductCategory().getCategoryId());
    dto.setUnitPrice(product.getUnitPrice().toPlainString());
    return dto;
  }
}
