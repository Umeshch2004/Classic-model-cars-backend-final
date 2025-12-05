package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import com.capgemini.classicmodelbusiness.entity.OrderDetails;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.IOrderDetailsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.logging.Logger;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OrderDetailsServiceImpl implements IOrderDetailsService {

    private static final Logger logger = Logger.getLogger(OrderDetailsServiceImpl.class.getName());
    private final IOrderDetailsRepository IOrderDetailsRepository;

    @Override
    public void addOrderDetails(OrderDetailsDTO orderDetailsDTO) {

    }

    @Override
    public OrderDetailsDTO getOrderDetails(Integer orderNumber, String productCode) {
        // Validate inputs
        if (orderNumber == null || orderNumber <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }
        if (productCode == null || productCode.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController code cannot be null or empty");
        }

        try {
            logger.info("Fetching OrderDetails for orderNumber: " + orderNumber + ", productCode: " + productCode);

            // Fetch OrderDetails using composite key
            OrderDetails orderDetails = IOrderDetailsRepository
                    .findByOrderNumberAndProductCode(orderNumber, productCode)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "OrderDetails not found for order number: " + orderNumber + " and product code: " + productCode));

            logger.info("Found OrderDetails: " + orderDetails.getId().getOrderNumber() + ", " + orderDetails.getId().getProductCode());

            // Map to DTO
            return mapToDTO(orderDetails);
        } catch (ResourceNotFoundException ex) {
            logger.warning("Resource not found: " + ex.getMessage());
            throw ex;
        } catch (InvalidParameterException ex) {
            logger.warning("Invalid parameter: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.severe("Unexpected error while fetching OrderDetails: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error fetching OrderDetails: " + ex.getMessage(), ex);
        }
    }

    /**
     * Manual mapping from OrderDetails entity to DTO
     * Defensive mapping - avoids accessing lazy-loaded relationships
     */
    private OrderDetailsDTO mapToDTO(OrderDetails orderDetails) {
        try {
            if (orderDetails == null || orderDetails.getId() == null) {
                throw new RuntimeException("OrderDetails or OrderDetailsId is null");
            }

            OrderDetailsDTO dto = new OrderDetailsDTO();
            dto.setOrderNumber(orderDetails.getId().getOrderNumber());
            dto.setProductCode(orderDetails.getId().getProductCode());
            dto.setQuantityOrdered(orderDetails.getQuantityOrdered());
            dto.setPriceEach(orderDetails.getPriceEach());
            dto.setOrderLineNumber(orderDetails.getOrderLineNumber());

            logger.info("Successfully mapped OrderDetailsDTO: " + dto.getOrderNumber() + ", " + dto.getProductCode());
            return dto;
        } catch (Exception ex) {
            logger.severe("Error mapping OrderDetails to DTO: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error mapping OrderDetails to DTO: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<OrderDetailsDTO> getAllOrderDetails() {
        try {
            logger.info("Fetching all OrderDetails");
            List<OrderDetails> orderDetails = IOrderDetailsRepository.findAll();

            if (orderDetails == null || orderDetails.isEmpty()) {
                logger.info("No OrderDetails found");
                return List.of();
            }

            List<OrderDetailsDTO> dtoList = orderDetails.stream()
                    .map(this::mapToDTO)
                    .toList();

            logger.info("Successfully fetched " + dtoList.size() + " OrderDetails");
            return dtoList;
        } catch (Exception ex) {
            logger.severe("Error fetching all OrderDetails: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error fetching OrderDetails: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<OrderDetailsDTO> getOrderDetailsByOrderNumber(Integer orderNumber) {
        // Validate input
        if (orderNumber == null || orderNumber <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }

        try {
            logger.info("Fetching OrderDetails for orderNumber: " + orderNumber);

            // Fetch all OrderDetails for the given order number
            List<OrderDetails> orderDetailsList = IOrderDetailsRepository.findByOrderNumber(orderNumber);

            if (orderDetailsList == null || orderDetailsList.isEmpty()) {
                throw new ResourceNotFoundException("OrderDetails not found for order number: " + orderNumber);
            }

            logger.info("Found " + orderDetailsList.size() + " OrderDetails for order number: " + orderNumber);

            // Map to DTOs
            List<OrderDetailsDTO> dtoList = orderDetailsList.stream()
                    .map(this::mapToDTO)
                    .toList();

            logger.info("Successfully mapped " + dtoList.size() + " OrderDetailsDTO(s)");
            return dtoList;
        } catch (ResourceNotFoundException ex) {
            logger.warning("Resource not found: " + ex.getMessage());
            throw ex;
        } catch (InvalidParameterException ex) {
            logger.warning("Invalid parameter: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.severe("Unexpected error while fetching OrderDetails: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error fetching OrderDetails: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Double getTotalOrderAmountByOrderNumber(Integer orderNumber) {
        // Validate input
        if (orderNumber == null || orderNumber <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }

        try {
            logger.info("Calculating total amount for orderNumber: " + orderNumber);

            // Fetch the total sum for the given order number
            Double totalAmount = IOrderDetailsRepository.findTotalSumByOrderNumber(orderNumber);

            if (totalAmount == null) {
                throw new ResourceNotFoundException("OrderDetails not found for order number: " + orderNumber);
            }

            logger.info("Successfully calculated total amount for order number: " + orderNumber + " = " + totalAmount);
            return totalAmount;
        } catch (ResourceNotFoundException ex) {
            logger.warning("Resource not found: " + ex.getMessage());
            throw ex;
        } catch (InvalidParameterException ex) {
            logger.warning("Invalid parameter: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.severe("Unexpected error while calculating total order amount: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error calculating total order amount: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Double getTotalSalesAllOrderDetails() {
        try {
            logger.info("Calculating total sales for all order details");

            // Fetch the total sum across all order details
            Double totalSales = IOrderDetailsRepository.findTotalSalesAllOrderDetails();

            if (totalSales == null) {
                logger.info("No order details found, returning 0.0");
                return 0.0;
            }

            logger.info("Successfully calculated total sales across all order details = " + totalSales);
            return totalSales;
        } catch (Exception ex) {
            logger.severe("Unexpected error while calculating total sales: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error calculating total sales: " + ex.getMessage(), ex);
        }
    }
}


