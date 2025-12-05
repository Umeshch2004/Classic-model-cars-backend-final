package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.PaymentsDTO;
import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Payments;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.ICustomersRepository;
import com.capgemini.classicmodelbusiness.repository.IPaymentsRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional

public class PaymentsServiceImp implements IPaymentsService {

    private final IPaymentsRepository paymentsRepository;
    private final ICustomersRepository customersRepository;
    private final ModelMapper modelMapper;


    public PaymentsServiceImp(IPaymentsRepository paymentsRepository,
                              ICustomersRepository customersRepository,
                              ModelMapper modelMapper) {
        this.paymentsRepository = paymentsRepository;
        this.customersRepository = customersRepository;
        this.modelMapper = modelMapper;
    }

    // -------------------- CRUD --------------------

    @Override
    public PaymentsDTO updatePayment(String checkNumber, PaymentsDTO dto) {
        Payments existing = paymentsRepository.findById(checkNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment " + checkNumber + " not found"));

        // Update customer if provided
        if (dto.getCustomerNumber() != null) {
            Customers customer = customersRepository.findById(dto.getCustomerNumber())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Customer " + dto.getCustomerNumber() + " not found"));
            existing.setCustomer(customer);
        }

        // Update date/amount if provided
        if (dto.getPaymentDate() != null) {
            existing.setPaymentDate(dto.getPaymentDate());
        }
        if (dto.getAmount() != null) {
            existing.setAmount(dto.getAmount()); // BigDecimal
        }

        Payments saved = paymentsRepository.save(existing);
        return toDto(saved);
    }

    @Override
    public void deletePayment(String checkNumber) {
        Payments existing = paymentsRepository.findById(checkNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment " + checkNumber + " not found"));
        paymentsRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentsDTO getPaymentByCheckNumber(String checkNumber) {
        Payments p = paymentsRepository.findById(checkNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment " + checkNumber + " not found"));
        return toDto(p);
    }

    // -------------------- Queries --------------------

    @Override
    @Transactional(readOnly = true)
    public List<PaymentsDTO> getPaymentsByCustomerNumber(Integer customerNumber) {
        return paymentsRepository.findByCustomerCustomerNumber(customerNumber).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentsDTO> getPaymentsByAmountGreaterThan(BigDecimal amount) {
        return paymentsRepository.findByAmountGreaterThan(amount).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentsDTO> getPaymentsByAmountLessThan(BigDecimal amount) {
        return paymentsRepository.findByAmountLessThan(amount).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentsDTO> getPaymentsByAmountBetween(BigDecimal minAmount, BigDecimal maxAmount) {
        return paymentsRepository.findByAmountBetween(minAmount, maxAmount).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentsDTO> getPaymentsByDate(LocalDate paymentDate) {
        return paymentsRepository.findByPaymentDate(paymentDate).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentsDTO> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentsRepository.findByPaymentDateBetween(startDate, endDate).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentsDTO updateCheckNumberByCustomerNumber(Integer customerNumber, String newCheckNumber) {
        // Get all payments for the customer
        List<Payments> payments = paymentsRepository.findByCustomerCustomerNumber(customerNumber);

        if (payments == null || payments.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No payments found for customer: " + customerNumber);
        }

        // Get the most recent payment
        Payments latestPayment = payments.stream()
                .max((p1, p2) -> p1.getPaymentDate().compareTo(p2.getPaymentDate()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No payments found for customer: " + customerNumber));

        // Check if new check number already exists
        if (paymentsRepository.findById(newCheckNumber).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Check number " + newCheckNumber + " already exists");
        }

        // Instead of changing the primary key on the managed entity (which can cause JPA/DB errors),
        // create a new PaymentsController entity with the new check number, save it, then delete the old payment.
        Payments newPayment = new Payments();
        newPayment.setCheckNumber(newCheckNumber);
        newPayment.setCustomer(latestPayment.getCustomer());
        newPayment.setPaymentDate(latestPayment.getPaymentDate());
        newPayment.setAmount(latestPayment.getAmount());

        Payments savedNew = paymentsRepository.save(newPayment);

        // delete the old payment record (old check number)
        paymentsRepository.delete(latestPayment);

        return toDto(savedNew);
    }

    // -------------------- Mapping helpers --------------------

    private PaymentsDTO toDto(Payments p) {
        PaymentsDTO dto = modelMapper.map(p, PaymentsDTO.class);
        // Ensure customer number is properly mapped
        if (p.getCustomer() != null) {
            dto.setCustomerNumber(p.getCustomer().getCustomerNumber());
        }
        return dto;
    }

    private Payments toEntity(PaymentsDTO dto) {
        Payments p = modelMapper.map(dto, Payments.class);

        if (dto.getCustomerNumber() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerNumber is required");
        }
        Customers customer = customersRepository.findById(dto.getCustomerNumber())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Customer " + dto.getCustomerNumber() + " not found"));
        p.setCustomer(customer);

        return p;
    }

    @Override
    public List<PaymentsDTO> getPaymentsByCheckNumber(String checkNumber) {
        List<Payments> payments = paymentsRepository.findByCheckNumber(checkNumber)
                .map(List::of) // if repository returns Optional
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Validation failed: No payment found for checkNumber " + checkNumber));

        return payments.stream()
                .map(payment -> modelMapper.map(payment, PaymentsDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByPaymentDateRange(String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        List<Customers> customers = paymentsRepository.findCustomersByPaymentDateRange(start, end);

        if (customers.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Validation failed: No customers found with payments between " + startDate + " and " + endDate
            );
        }

        return customers.stream()
                .map(c -> CustomersDTO.builder()
                        .customerNumber(c.getCustomerNumber())
                        .customerName(c.getCustomerName())
                        .build())
                .collect(Collectors.toList());
    }
    @Override
    public boolean updatePaymentAmount(String checkNumber, BigDecimal amount) {
        return paymentsRepository.findByCheckNumber(checkNumber).stream()
                .findFirst()
                .map(payment -> {
                    payment.setAmount(amount);
                    paymentsRepository.save(payment);
                    return true;
                })
                .orElse(false);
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
    public PaymentsDTO addPayment(PaymentsDTO paymentsDTO) {
        // find customer by ID
        Customers customer = customersRepository.findById(paymentsDTO.getCustomerNumber())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + paymentsDTO.getCustomerNumber()));

        // map DTO → entity
        Payments payment = modelMapper.map(paymentsDTO, Payments.class);
        payment.setCustomer(customer);

        // save entity
        Payments saved = paymentsRepository.save(payment);

        // map back entity → DTO
        PaymentsDTO dto = modelMapper.map(saved, PaymentsDTO.class);
        dto.setCustomerNumber(saved.getCustomer().getCustomerNumber());
        return dto;
    }


    // ✅ Get all payments
    @Override
    public List<PaymentsDTO> getAllPayments() {
        return paymentsRepository.findAll()
                .stream()
                .map(payment -> {
                    PaymentsDTO dto = modelMapper.map(payment, PaymentsDTO.class);
                    dto.setCustomerNumber(payment.getCustomer().getCustomerNumber());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // ✅ Get customer by check number
    @Override
    public CustomersDTO getCustomerByCheckNumber(String checkNumber) {
        Payments payment = paymentsRepository.findByCheckNumber(checkNumber)
                .orElseThrow(() -> new RuntimeException("Payment not found with check number: " + checkNumber));

        Customers customer = payment.getCustomer();
        return modelMapper.map(customer, CustomersDTO.class);
    }

    // ✅ Get customer by max payment amount
    @Override
    public CustomersDTO getCustomerByMaxPaymentAmount() {
        Payments payment = paymentsRepository.findPaymentWithMaxAmount()
                .orElseThrow(() -> new RuntimeException("No payments found"));

        Customers customer = payment.getCustomer();
        return modelMapper.map(customer, CustomersDTO.class);
    }

    // ✅ Add new payment
    @Override
    public Payments addPayment(Payments payment)
    {
        return paymentsRepository.save(payment);
    }
    @Override
    public List<Payments> getPaymentsByPaymentDate(LocalDate paymentDate) {
        return paymentsRepository.findByPaymentDate(paymentDate);
    }

    @Override
    public BigDecimal getTotalAmountByCustomer(Integer customerNumber) {
        return paymentsRepository.findTotalAmountByCustomer(customerNumber);
    }


}
