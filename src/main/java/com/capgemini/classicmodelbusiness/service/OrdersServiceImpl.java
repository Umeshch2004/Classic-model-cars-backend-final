package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.entity.OrderDetails;
import com.capgemini.classicmodelbusiness.entity.Orders;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.IOrdersRepository;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrdersServiceImpl implements IOrdersService {
    private final IOrdersRepository ordersRepository;
    private final ModelMapper modelMapper;
    private static final Logger logger = Logger.getLogger(OrdersServiceImpl.class.getName());

    @Override
    public List<OrdersDTO> getOrdersByStatus(String status) {
        // Validate input
        if (status == null || status.trim().isEmpty()) {
            throw new InvalidParameterException("Status cannot be null or empty");
        }

        try {
            logger.info("Fetching orders with status: " + status);

            // Fetch orders by status (case-insensitive)
            List<Orders> orders = ordersRepository.findByStatusIgnoreCase(status);

            if (orders.isEmpty()) {
                logger.warning("No orders found with status: " + status);
                return List.of(); // Return empty list instead of throwing exception
            }

            logger.info("Found " + orders.size() + " orders with status: " + status);

            // Map to DTOs
            return orders.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
        } catch (InvalidParameterException ex) {
            logger.warning("Invalid parameter: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.severe("Unexpected error while fetching orders by status: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error fetching orders by status: " + ex.getMessage(), ex);
        }
    }

    @Override
    public OrdersDTO updateShippedDate(Integer orderNumber, LocalDate shippedDate) {
        // Validate inputs
        if (orderNumber == null || orderNumber <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }
        if (shippedDate == null) {
            throw new InvalidParameterException("Shipped date cannot be null");
        }

        try {
            logger.info("Updating shipped date for order: " + orderNumber);

            // Fetch the order
            Orders order = ordersRepository.findById(orderNumber)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Order not found with order number: " + orderNumber));

            // Validate shipped date is not in the past or after today
            if (shippedDate.isBefore(order.getOrderDate())) {
                throw new InvalidParameterException(
                        "Shipped date cannot be before order date: " + order.getOrderDate());
            }

            // Update shipped date
            order.setShippedDate(shippedDate);

            // Update status to "Shipped" if not already
            if (order.getStatus() == null || !order.getStatus().equalsIgnoreCase("Shipped")) {
                order.setStatus("Shipped");
            }

            Orders updated = ordersRepository.save(order);

            logger.info("Successfully updated shipped date for order: " + orderNumber);

            return mapToDTO(updated);
        } catch (ResourceNotFoundException ex) {
            logger.warning("Resource not found: " + ex.getMessage());
            throw ex;
        } catch (InvalidParameterException ex) {
            logger.warning("Invalid parameter: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.severe("Unexpected error while updating shipped date: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error updating shipped date: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<OrdersDTO> getShippedOrdersWithProducts() {
        return ordersRepository.findByStatus("Shipped")
                .stream()
                .map(order -> modelMapper.map(order, OrdersDTO.class))
                .collect(Collectors.toList());
    }

    public List<OrdersDTO> getOrdersByCustomerAndStatus(Integer customerNumber, String status) {
        //List<Orders> orders = ordersRepository.findByCustomerNumberAndStatus(customerNumber, status);
        List<Orders> orders = ordersRepository.findByCustomerCustomerNumberAndStatus(customerNumber, status);
        return orders.stream()
                .map(order -> modelMapper.map(order, OrdersDTO.class))
                .collect(Collectors.toList());
    }
    public boolean updateOrderStatus(Integer orderNumber, String status) {
        Optional<Orders> order = ordersRepository.findById(orderNumber);
        if (order.isPresent()) {
            order.get().setStatus(status);
            ordersRepository.save(order.get());
            return true;
        }
        return false;
    }
    @Override
    public List<OrdersDTO> getOrdersByCustomerNumber(Integer customerNumber) {
        List<Orders> orders = ordersRepository.findByCustomerCustomerNumber(customerNumber);
        return orders.stream()
                .map(order -> modelMapper.map(order, OrdersDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public OrdersDTO getOrderByOrderNumber(int orderNumber) {
        Orders order = ordersRepository.findById(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderNumber));
        OrdersDTO dto = modelMapper.map(order, OrdersDTO.class);
        dto.setCustomerNumber(order.getCustomer().getCustomerNumber());
        return dto;
    }

    @Override
    public List<OrdersDTO> getOrdersByOrderDate(LocalDate orderDate) {
        return ordersRepository.findByOrderDate(orderDate)
                .stream()
                .map(order -> {
                    OrdersDTO dto = modelMapper.map(order, OrdersDTO.class);
                    dto.setCustomerNumber(order.getCustomer().getCustomerNumber());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<OrdersDTO> getOrdersByShippedDate(LocalDate shippedDate) {
        return ordersRepository.findByShippedDate(shippedDate)
                .stream()
                .map(order -> {
                    OrdersDTO dto = modelMapper.map(order, OrdersDTO.class);
                    dto.setCustomerNumber(order.getCustomer().getCustomerNumber());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductDTO> getProductsByOrderNumber(int orderNumber) {
        Orders order = ordersRepository.findById(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderNumber));

        return order.getOrderDetails()
                .stream()
                .map(OrderDetails::getProduct)
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .collect(Collectors.toList());
    }


    @Override
    public List<OrdersDTO> getAllOrders() {
        return ordersRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<OrdersDTO> getOrdersByRequiredDate(LocalDate requiredDate) {
        return ordersRepository.findByRequiredDate(requiredDate)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public OrdersDTO addOrder(OrdersDTO ordersDTO) {
        // Validate required fields
        if (ordersDTO == null) {
            throw new InvalidParameterException("Order data cannot be null");
        }

        if (ordersDTO.getCustomerNumber() == null || ordersDTO.getCustomerNumber() <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        if (ordersDTO.getOrderDate() == null) {
            throw new InvalidParameterException("Order date is required");
        }

        if (ordersDTO.getRequiredDate() == null) {
            throw new InvalidParameterException("Required date is required");
        }

        if (ordersDTO.getRequiredDate().isBefore(ordersDTO.getOrderDate())) {
            throw new InvalidParameterException("Required date cannot be before order date");
        }

        try {
            logger.info("Adding new order for customer: " + ordersDTO.getCustomerNumber());

            // Map DTO to entity
            Orders order = mapToEntity(ordersDTO);

            // Set default status if not provided
            if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
                order.setStatus("Pending");
            }

            // Save order
            Orders savedOrder = ordersRepository.save(order);

            logger.info("Successfully added new order with number: " + savedOrder.getOrderNumber());

            return mapToDTO(savedOrder);
        } catch (InvalidParameterException ex) {
            logger.warning("Invalid parameter: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.severe("Unexpected error while adding order: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Error adding order: " + ex.getMessage(), ex);
        }
    }

    // Helper method to map OrdersDTO to Orders entity
    private Orders mapToEntity(OrdersDTO dto) {
        if (dto == null) {
            return null;
        }

        Orders order = new Orders();
        order.setOrderNumber(dto.getOrderNumber());
        order.setOrderDate(dto.getOrderDate());
        order.setRequiredDate(dto.getRequiredDate());
        order.setShippedDate(dto.getShippedDate());
        order.setStatus(dto.getStatus());
        order.setComments(dto.getComments());

        return order;
    }

    // Helper method to map Orders entity to OrdersDTO
    private OrdersDTO mapToDTO(Orders order) {
        if (order == null) {
            return null;
        }

        OrdersDTO dto = new OrdersDTO();
        dto.setOrderNumber(order.getOrderNumber());
        dto.setOrderDate(order.getOrderDate());
        dto.setRequiredDate(order.getRequiredDate());
        dto.setShippedDate(order.getShippedDate());
        dto.setStatus(order.getStatus());
        dto.setComments(order.getComments());
        dto.setCustomerNumber(order.getCustomer() != null ? order.getCustomer().getCustomerNumber() : null);

        return dto;
    }

}