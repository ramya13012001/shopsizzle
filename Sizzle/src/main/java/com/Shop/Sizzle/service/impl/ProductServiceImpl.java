package com.Shop.Sizzle.service.impl;

import com.Shop.Sizzle.exception.APIException;
import com.Shop.Sizzle.exception.ResourceNotFoundException;
import com.Shop.Sizzle.model.Category;
import com.Shop.Sizzle.model.Product;
import com.Shop.Sizzle.payload.ProductDTO;
import com.Shop.Sizzle.payload.ProductResponse;
import com.Shop.Sizzle.repository.CategoryRepository;
import com.Shop.Sizzle.repository.ProductRepository;
import com.Shop.Sizzle.service.FileService;
import com.Shop.Sizzle.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Value("${project.image}")
    private String path;

    @Override
    public ProductDTO addProduct(ProductDTO productDTO, Long categoryId) {

        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        boolean isProductNotPresent = true;
        List<Product> products = category.getProducts();
        for (Product value : products) {
            if (value.getProductName().equals(productDTO.getProductName())) {
                isProductNotPresent = false;
                break;
            }
        }
        if (isProductNotPresent) {
            Product product = modelMapper.map(productDTO, Product.class);
            product.setCategory(category);
            double specialPrice = product.getPrice() - ((product.getDiscount() * 0.01) * product.getPrice());
            product.setImage("default.png");
            product.setSpecialPrice(specialPrice);
            product.setDescription(product.getDescription());
            Product savedProduct = productRepository.save(product);
            return modelMapper.map(savedProduct, ProductDTO.class);
        } else {
            throw new APIException("Product already exist !!");
        }
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Product> productsPage = productRepository.findAll(pageDetails);


        List<Product> products = productRepository.findAll();
        List<ProductDTO> productDTOs = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();
        if (products.isEmpty()) {
            throw new APIException("No product exists");
        } else {
            ProductResponse productResponse = new ProductResponse();
            productResponse.setContent(productDTOs);
            productResponse.setPageNumber(productsPage.getNumber());
            productResponse.setPageSize(productsPage.getSize());
            productResponse.setTotalElements(productsPage.getTotalElements());
            productResponse.setTotalPages(productsPage.getTotalPages());
            productResponse.setLastPage(productsPage.isLast());
            return productResponse;
        }
    }

    @Override
    public ProductResponse searchProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {


        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Product> productsPage = productRepository.findByCategoryOrderByPriceAsc(category, pageDetails);


        List<Product> products = productsPage.getContent();
        if (products.isEmpty()) {
            throw new APIException("No product exists for category " + category);
        } else {
            List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();
            ProductResponse productResponse = new ProductResponse();
            productResponse.setContent(productDTOS);
            productResponse.setPageNumber(productsPage.getNumber());
            productResponse.setPageSize(productsPage.getSize());
            productResponse.setTotalElements(productsPage.getTotalElements());
            productResponse.setTotalPages(productsPage.getTotalPages());
            productResponse.setLastPage(productsPage.isLast());
            return productResponse;
        }
    }

    @Override
    public ProductResponse searchProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Product> productsPage = productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%", pageDetails);


        List<Product> products = productsPage.getContent();
        if (products.isEmpty()) {
            throw new APIException("No product exists for keyword " + keyword);
        } else {
            List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();
            ProductResponse productResponse = new ProductResponse();
            productResponse.setContent(productDTOS);
            productResponse.setPageNumber(productsPage.getNumber());
            productResponse.setPageSize(productsPage.getSize());
            productResponse.setTotalElements(productsPage.getTotalElements());
            productResponse.setTotalPages(productsPage.getTotalPages());
            productResponse.setLastPage(productsPage.isLast());
            return productResponse;
        }
    }

    @Override
    public ProductDTO updateProduct(ProductDTO productDT0, Long productId) {
        Product product = modelMapper.map(productDT0, Product.class);
        Product productFromDB = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("product", "productId", productId));
        productFromDB.setProductName(product.getProductName());
        productFromDB.setDiscount(product.getDiscount());
        productFromDB.setQuantity(product.getQuantity());
        productFromDB.setPrice(product.getPrice());
        productFromDB.setSpecialPrice(product.getSpecialPrice());
        productFromDB.setDescription(product.getDescription());
        productRepository.save(productFromDB);
        return modelMapper.map(productFromDB, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("product", "productId", productId));
        productRepository.delete(product);
        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product productFromDB = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("product", "productId", productId));
        String fileName = fileService.uploadImage(path, image);
        productFromDB.setImage(fileName);
        Product UpdatedProduct = productRepository.save(productFromDB);
        return modelMapper.map(UpdatedProduct, ProductDTO.class);
    }


}
