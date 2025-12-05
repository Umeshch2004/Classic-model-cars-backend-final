package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.dto.PaymentsDTO;
import com.capgemini.classicmodelbusiness.entity.Payments;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IPaymentsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/payment")
@Tag(name = "Payments", description = "Endpoints for managing payments")
public class PaymentsController {

    @Autowired
    private IPaymentsService paymentsService;

    @GetMapping("/{customer_number}")
    @Operation(summary = "Get Payments by customer number", description = "Retrieve all payments for a specific customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payments retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentsDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid customer number"),
            @ApiResponse(responseCode = "404", description = "No payments found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<PaymentsDTO>> getPaymentsByCustomerNumber(
            @PathVariable("customer_number")
            @Parameter(description = "The customer number to retrieve payments for", example = "103")
            Integer customer_number) {

        if (customer_number == null || customer_number <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        List<PaymentsDTO> payments = paymentsService.getPaymentsByCustomerNumber(customer_number);
        if (payments == null || payments.isEmpty()) {
            throw new ResourceNotFoundException("No payments found for customer: " + customer_number);
        }

        return ResponseEntity.ok(payments);
    }


    @GetMapping("/payment_date/{payment_date}")
    public ResponseEntity<List<PaymentsDTO>> getPaymentsByDate(@PathVariable String payment_date) {

        LocalDate paymentDate;
        try {
            paymentDate = LocalDate.parse(payment_date);
        } catch (DateTimeParseException e) {
            throw new InvalidParameterException("Invalid date format. Expected yyyy-MM-dd, got: " + payment_date);
        }

        List<PaymentsDTO> payments = paymentsService.getPaymentsByDate(paymentDate);
        if (payments == null || payments.isEmpty()) {
            throw new ResourceNotFoundException("No payments found for date: " + payment_date);
        }

        return ResponseEntity.ok(payments);
    }

    @PutMapping("/check_number/{check_number}/{customer_number}")
    public ResponseEntity<SuccessResponse> updateCheckNumberByCustomerNumber(
            @PathVariable String check_number,
            @PathVariable Integer customer_number) {

        // Validate parameters
        if (check_number == null || check_number.trim().isEmpty()) {
            throw new InvalidParameterException("Check number cannot be null or empty");
        }

        if (customer_number == null || customer_number <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        // Call service which now returns the updated PaymentsDTO
        PaymentsDTO updated = paymentsService.updateCheckNumberByCustomerNumber(customer_number, check_number);
        SuccessResponse response = new SuccessResponse("Check number updated successfully");

        return ResponseEntity.ok(response);
    }


    @GetMapping("/customer/{customer_number}")
    public ResponseEntity<List<PaymentsDTO>> getPaymentsByCustomer(@PathVariable Integer customer_number) {
        if (customer_number == null || customer_number <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }
        List<PaymentsDTO> payments = paymentsService.getPaymentsByCustomerNumber(customer_number);
        if (payments == null || payments.isEmpty()) {
            throw new ResourceNotFoundException("No payments found for customer: " + customer_number);
        }
        return ResponseEntity.ok(payments);
    }
    @GetMapping("/check_number/{checkNumber}")
    public ResponseEntity<?> getPaymentsByCheckNumber(@PathVariable String checkNumber) {
        Map<String, String> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now().toString());

        try {
            //List<PaymentsDTO> payments = paymentService.getPaymentsByCheckNumber(checkNumber);
            List<PaymentsDTO> payments=paymentsService.getPaymentsByCheckNumber(checkNumber);
            if (payments.isEmpty() || payments.stream().anyMatch(p -> p.getCheckNumber() == null)) {
                response.put("message", "Validation failed");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.put("message", "Payments retrieved successfully");
            return ResponseEntity.ok(payments);

        } catch (Exception ex) {
            response.put("message", "Validation failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


    @GetMapping("/customers/{startPaydate}/{endPaydate}")
    public ResponseEntity<?> getCustomersByPaymentDateRange(@PathVariable String startPaydate,
                                                            @PathVariable String endPaydate,
                                                            HttpServletRequest request) {
        try {
            List<CustomersDTO> customers = paymentsService.getCustomersByPaymentDateRange(startPaydate, endPaydate);
            return ResponseEntity.ok(customers);
        } catch (DateTimeParseException ex) {
            Map<String, Object> body = new HashMap<>();
            body.put("timestamp", LocalDateTime.now());
            body.put("status", HttpStatus.BAD_REQUEST.value());
            body.put("error", "Validation failed");
            body.put("message", "Invalid date format: " + ex.getMessage());
            body.put("path", request.getRequestURI());
            return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
        } catch (ResourceNotFoundException ex) {
            Map<String, Object> body = new HashMap<>();
            body.put("timestamp", LocalDateTime.now());
            body.put("status", HttpStatus.BAD_REQUEST.value());
            body.put("error", "Validation failed");
            body.put("message", ex.getMessage());
            body.put("path", request.getRequestURI());
            return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
        }

    }
    @PutMapping("/amount/{amount}/{checkNumber}")
    public ResponseEntity<?> updatePaymentAmount(@PathVariable BigDecimal amount,
                                                 @PathVariable String checkNumber) {
        //boolean updated = paymentService.updatePaymentAmount(checkNumber, amount);
        boolean updated=paymentsService.updatePaymentAmount(checkNumber, amount);

        Map<String, String> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now().toString());

        if (!updated) {
            response.put("message", "Validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        response.put("message", "Amount updated successfully");
        return ResponseEntity.ok(response);
    }
    @PostMapping("/add")
    public PaymentsDTO addPayment(@RequestBody PaymentsDTO paymentsDTO) {
        return paymentsService.addPayment(paymentsDTO);
    }

    // GET /api/v1/payment/all
    @GetMapping("/all")
    public List<PaymentsDTO> getAllPayments() {
        return paymentsService.getAllPayments();
    }

    // GET /api/v1/payment/customers/{check_number}
    @GetMapping("/customers/{checkNumber}")
    public CustomersDTO getCustomerByCheckNumber(@PathVariable String checkNumber) {
        return paymentsService.getCustomerByCheckNumber(checkNumber);
    }

    // GET /api/v1/payment/max_amount/{amount}
    @GetMapping("/max_amount/{amount}")
    public CustomersDTO getCustomerByMaxPaymentAmount(@PathVariable Double amount) {
        // amount path variable is not used directly, since query finds max amount
        return paymentsService.getCustomerByMaxPaymentAmount();
    }

    @GetMapping("/customer_payment_date/{paymentDate}")
    public ResponseEntity<Map<String, Object>> getCustomersByPaymentDate(@PathVariable String paymentDate) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Payments> payments = paymentsService.getPaymentsByPaymentDate(LocalDate.parse(paymentDate));

            List<PaymentsDTO> paymentDTOs = payments.stream()
                    .map(p -> new PaymentsDTO(
                            p.getCheckNumber(),
                            p.getCustomer().getCustomerNumber(),
                            p.getPaymentDate(),
                            p.getAmount()
                    ))
                    .toList();

            response.put("timeStamp", LocalDateTime.now().toString());
            if (paymentDTOs.isEmpty()) {
                response.put("message", "No payments found for given date");
                response.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.put("message", "Payments retrieved successfully");
            response.put("data", paymentDTOs);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Error occurred: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ✅ Endpoint 2: Get total amount for a customer
    @GetMapping("/total_amount/{customerNumber}")
    public ResponseEntity<Map<String, Object>> getTotalAmount(@PathVariable Integer customerNumber) {
        BigDecimal totalAmount = paymentsService.getTotalAmountByCustomer(customerNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now());
        response.put("customerNumber", customerNumber);
        response.put("totalAmount", totalAmount);
        response.put("message", "Total amount fetched successfully");

        return ResponseEntity.ok(response);
    }
}



