package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.entity.Product;
import com.capgemini.classicmodelbusiness.entity.ProductLine;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.IOrderDetailsRepository;
import com.capgemini.classicmodelbusiness.repository.IProductLineRepository;
import com.capgemini.classicmodelbusiness.repository.IProductRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class ProductServiceImpl implements IProductService {

    private final IProductRepository productRepository;
    private final IOrderDetailsRepository orderDetailsRepository;
    private final IProductLineRepository productLineRepository;
    private final ModelMapper modelMapper;

    @Override
    public ProductDTO saveProduct(ProductDTO productDto) {
        if (productDto.getProductCode() == null || productDto.getProductCode().trim().isEmpty()) {
            throw new InvalidParameterException("ProductController code cannot be null or empty");
        }
        if (productDto.getProductName() == null || productDto.getProductName().trim().isEmpty()) {
            throw new InvalidParameterException("ProductController name cannot be null or empty");
        }
        if (productDto.getProductLine() == null || productDto.getProductLine().trim().isEmpty()) {
            throw new InvalidParameterException("ProductController line cannot be null or empty");
        }

        // Look up the ProductLineController by name
        ProductLine productLine = productLineRepository.findById(productDto.getProductLine())
                .orElseThrow(() -> new ResourceNotFoundException("ProductController line not found: " + productDto.getProductLine()));

        // Create ProductController entity and set all fields including the ProductLineController object
        Product product = new Product(
                productDto.getProductCode(),
                productDto.getProductName(),
                productLine,  // Set the actual ProductLineController entity
                productDto.getProductScale(),
                productDto.getProductVendor(),
                productDto.getProductDescription(),
                productDto.getQuantityInStock(),
                productDto.getBuyPrice(),
                productDto.getMsrp()
        );
        Product saved = productRepository.save(product);
        return mapToDTO(saved);
    }

    @Override
    public ProductDTO getProductByName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController name cannot be null or empty");
        }
        Product product = productRepository.findByProductName(productName)
                .orElseThrow(() -> new ResourceNotFoundException("ProductController not found with name: " + productName));
        return mapToDTO(product);
    }

    @Override
    public List<ProductDTO> getProductsByVendor(String productVendor) {
        if (productVendor == null || productVendor.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController vendor cannot be null or empty");
        }
        List<Product> products = productRepository.findByProductVendor(productVendor);
        if (products == null || products.isEmpty()) {
            throw new ResourceNotFoundException("No products found with vendor: " + productVendor);
        }
        return products.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDTO updateProductVendor(String productCode, String productVendor) {
        if (productCode == null || productCode.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController code cannot be null or empty");
        }
        if (productVendor == null || productVendor.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController vendor cannot be null or empty");
        }

        Product product = productRepository.findById(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("ProductController not found with code: " + productCode));

        // Update vendor using setter
        product.setProductVendor(productVendor);
        Product updated = productRepository.save(product);

        return mapToDTO(updated);
    }

    private ProductDTO mapToDTO(Product p) {
        ProductDTO dto = modelMapper.map(p, ProductDTO.class);
        if (p.getProductLine() != null) {
            dto.setProductLine(p.getProductLine().getProductLine());
        }
        return dto;
    }
    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(product -> modelMapper.map(product,ProductDTO.class))
                .collect(Collectors.toList());
    }
    @Override
    public ProductDTO updateProductScale(String productCode, String productScale) {
        Optional<Product> product = productRepository.findById(productCode);
        if (product.isPresent()) {
            product.get().setProductScale(productScale);
            productRepository.save(product.get());
            ProductDTO dto = ProductDTO.builder()
                    .productCode(product.get().getProductCode())
                    .productName(product.get().getProductName())
                    .productScale(product.get().getProductScale())
                    .build();
        }
        return null; // signals not found
    }
    @Override
    public BigDecimal getTotalSaleByProductCode(String productCode) {
        // Example: assume Product entity has sales relationship
        return productRepository.findTotalSaleByProductCode(productCode);
    }
    @Override
    public ProductDTO updateProductMsrp(String productCode, BigDecimal msrp) {
        return productRepository.findById(productCode)
                .map(product -> {
                    product.setMsrp(msrp);
                    productRepository.save(product);
                    return modelMapper.map(product, ProductDTO.class);
                })
                .orElse(null);
    }
    @Override
    public List<ProductDTO> getProductsByScale(String productScale) {
        return productRepository.findByProductScale(productScale).stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public OrdersDTO getOrderByOrderNumber(int orderNumber) {
        return null;
    }

    @Override
    public List<OrdersDTO> getOrdersByOrderDate(LocalDate orderDate) {
        return List.of();
    }

    @Override
    public List<OrdersDTO> getOrdersByShippedDate(LocalDate shippedDate) {
        return List.of();
    }

    @Override
    public List<ProductDTO> getProductsByOrderNumber(int orderNumber) {
        return List.of();
    }


    @Override
    public ProductDTO updateQuantityInStock(String productCode, int quantityInStock) {
        Product product = productRepository.findById(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found with code: " + productCode));

        product.setQuantityInStock(quantityInStock);
        Product updated = productRepository.save(product);

        ProductDTO dto = modelMapper.map(updated, ProductDTO.class);
        dto.setProductLine(updated.getProductLine().getProductLine());
        return dto;
    }

    @Override
    public ProductDTO updateProductName(String productCode, String productName) {
        Product product = productRepository.findById(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found with code: " + productCode));

        product.setProductName(productName);
        Product updated = productRepository.save(product);

        ProductDTO dto = modelMapper.map(updated, ProductDTO.class);
        dto.setProductLine(updated.getProductLine().getProductLine());
        return dto;
    }


    @Override
    public ProductDTO getProductByCode(String productCode) {
        Product product = productRepository.findById(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found with code: " + productCode));

        ProductDTO dto = modelMapper.map(product, ProductDTO.class);
        dto.setProductLine(product.getProductLine().getProductLine());
        return dto;
    }
    @Override
    public Double getTotalSalesByProductCode(String productCode) {
        Double totalSales = orderDetailsRepository.findTotalSalesByProductCode(productCode);
        return totalSales != null ? totalSales : 0.0;
    }

    @Override
    public ProductDTO updateBuyPrice(String productCode, double buyPrice) {
        Product product = productRepository.findById(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setBuyPrice(BigDecimal.valueOf(buyPrice));
        Product updatedProduct = productRepository.save(product);

        // Convert entity to DTO
        return new ProductDTO(
                updatedProduct.getProductCode(),
                updatedProduct.getProductName(),
                updatedProduct.getProductLine().getProductLine(), // Assuming ProductLine is an entity
                updatedProduct.getProductScale(),
                updatedProduct.getProductVendor(),
                updatedProduct.getProductDescription(),
                updatedProduct.getQuantityInStock(),
                updatedProduct.getBuyPrice(),
                updatedProduct.getMsrp()
        );
    }

    @Override
    public Integer getTotalOrderedQuantityByProductCode(String productCode) {
        // Validate input
        if (productCode == null || productCode.trim().isEmpty()) {
            throw new InvalidParameterException("Product code cannot be null or empty");
        }

        try {
            // Verify product exists
            Product product = productRepository.findById(productCode)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with code: " + productCode));

            // Get total ordered quantity
            Integer totalQuantity = productRepository.getTotalOrderedQuantityByProductCode(productCode);

            // Return 0 if null (no orders found)
            return totalQuantity != null ? totalQuantity : 0;
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (InvalidParameterException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting total ordered quantity: " + ex.getMessage(), ex);
        }
    }

}
