package com.tea.mall.service;
import com.tea.mall.entity.Product;
import com.tea.mall.exception.BusinessException;
import com.tea.mall.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    public Product getProductById(Long id) {
        Optional<Product> result = productRepository.findById(id);
        return result.orElseThrow(() -> new BusinessException("商品不存在"));
    }
    public void saveProduct(Product product) {
        validateProduct(product);
        productRepository.save(product); // JPA save 方法会自动判断是新增还是更新
    }
    public void deleteProduct(Long id) {
        if(productRepository.existsById(id)) { // 先检查是否存在
            productRepository.deleteById(id);
        } else {
            throw new BusinessException("商品不存在");
        }
    }

    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new BusinessException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().signum() <= 0) {
            throw new BusinessException("商品价格必须大于 0");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new BusinessException("商品库存不能小于 0");
        }
    }
}
