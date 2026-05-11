package com.tea.mall.controller;
import com.tea.mall.dto.ApiResponse;
import com.tea.mall.entity.Product;
import com.tea.mall.exception.BusinessException;
import com.tea.mall.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api")
public class ProductController {
    @Autowired
    private ProductService productService;
    // 1. 获取所有商品
    @GetMapping("/products")
    public ApiResponse<List<Product>> list() {
        return ApiResponse.ok(productService.getAllProducts());
    }
    // 2. 根据ID获取商品详情
    @GetMapping("/products/{id}")
    public ApiResponse<Product> getById(@PathVariable Long id) {
        return ApiResponse.ok(productService.getProductById(id));
    }
    // 3. 添加商品
    @PostMapping("/products")
    public ApiResponse<Product> add(@RequestBody Product product) {
        productService.saveProduct(product);
        return ApiResponse.ok("商品添加成功", product);
    }
    // 4. 更新商品
    @PutMapping("/products/{id}")
    public ApiResponse<Product> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.saveProduct(product);
        return ApiResponse.ok("商品更新成功", product);
    }
    // 5. 删除商品
    @DeleteMapping("/products/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.ok("商品删除成功", null);
    }
    // 6. 上传商品图片
    @PostMapping("/products/upload")
    public ApiResponse<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传失败，请选择文件");
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new BusinessException("图片大小不能超过 2MB");
        }
        // 获取文件后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException("图片文件名不正确");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!List.of(".jpg", ".jpeg", ".png", ".webp").contains(suffix)) {
            throw new BusinessException("仅支持 jpg、png、webp 图片");
        }
        String newFileName = UUID.randomUUID() + suffix;
        // 文件保存路径
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File dest = new File(dir, newFileName);
        try {
            file.transferTo(dest);
            // 返回相对路径，避免前端和部署环境绑定 localhost
            return ApiResponse.ok("上传成功", "/images/" + newFileName);
        } catch (IOException e) {
            throw new BusinessException("图片保存失败");
        }
    }
}
