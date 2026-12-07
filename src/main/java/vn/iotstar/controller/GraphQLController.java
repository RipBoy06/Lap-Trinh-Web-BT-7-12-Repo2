package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class GraphQLController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // 1. Hiển thị tất cả product có price từ thấp đến cao
    @QueryMapping
    public List<Product> productsOrderByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    // 2. Lấy tất cả product của 01 category
    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    // 3. Tìm kiếm có phân trang trên bảng Product
    @QueryMapping
    public Map<String, Object> productsPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int p = (page != null && page >= 0) ? page : 0;
        int s = (size != null && size > 0) ? size : 5;
        Pageable pageable = PageRequest.of(p, s, Sort.by("id").descending());
        Page<Product> result = (keyword != null && !keyword.isBlank())
                ? productRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable)
                : productRepository.findAll(pageable);

        return toPageMap(result);
    }

    // 4. Tìm kiếm có phân trang trên bảng Category
    @QueryMapping
    public Map<String, Object> categoriesPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int p = (page != null && page >= 0) ? page : 0;
        int s = (size != null && size > 0) ? size : 5;
        Pageable pageable = PageRequest.of(p, s, Sort.by("id").descending());
        Page<Category> result = (keyword != null && !keyword.isBlank())
                ? categoryRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable)
                : categoryRepository.findAll(pageable);

        return toPageMap(result);
    }

    @QueryMapping
    public List<Category> allCategories() {
        return categoryRepository.findAll();
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    // ==================== MUTATIONS: CATEGORY ====================

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category cate = Category.builder()
                .name(input.getName())
                .images(input.getImages())
                .build();
        return categoryRepository.save(cate);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category cate = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category: " + id));
        cate.setName(input.getName());
        cate.setImages(input.getImages());
        return categoryRepository.save(cate);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }

    // ==================== MUTATIONS: PRODUCT ====================

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category cate = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category: " + input.getCategoryId()));
        Product product = Product.builder()
                .title(input.getTitle())
                .quantity(input.getQuantity())
                .desc(input.getDesc())
                .price(input.getPrice())
                .images(input.getImages())
                .category(cate)
                .build();
        return productRepository.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Product: " + id));
        Category cate = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category: " + input.getCategoryId()));

        product.setTitle(input.getTitle());
        product.setQuantity(input.getQuantity());
        product.setDesc(input.getDesc());
        product.setPrice(input.getPrice());
        product.setImages(input.getImages());
        product.setCategory(cate);
        return productRepository.save(product);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private Map<String, Object> toPageMap(Page<?> page) {
        Map<String, Object> map = new HashMap<>();
        map.put("content", page.getContent());
        map.put("totalPages", page.getTotalPages());
        map.put("totalElements", (int) page.getTotalElements());
        map.put("number", page.getNumber());
        map.put("size", page.getSize());
        return map;
    }
}
