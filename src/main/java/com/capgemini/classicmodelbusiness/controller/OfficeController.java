package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.OfficeDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.entity.Office;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IOfficeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/office")
public class OfficeController {

    @Autowired
    private IOfficeService officeService;


    @PostMapping("/add")
    public ResponseEntity<SuccessResponse> addOffice(@RequestBody OfficeDTO officeDto) {
        if (officeDto == null) {
            throw new InvalidParameterException("Office details cannot be null");
        }
        OfficeDTO saved = officeService.addOffice(officeDto);
        SuccessResponse response = new SuccessResponse("Office details added successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PutMapping("/update/{office_code}")
    public ResponseEntity<SuccessResponse> updateOffice( @PathVariable String office_code, @RequestBody OfficeDTO officeDto) {

        if (office_code == null || office_code.trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }
        if (officeDto == null) {
            throw new InvalidParameterException("Office details cannot be null");
        }

        OfficeDTO updated = officeService.updateOffice(office_code, officeDto);
        SuccessResponse response = new SuccessResponse("Office details updated successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{office_code}/{phone_number}")
    public ResponseEntity<SuccessResponse> updateOfficePhoneNumber(
            @PathVariable String office_code,
            @PathVariable String phone_number) {

        if (office_code == null || office_code.trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }
        if (phone_number == null || phone_number.trim().isEmpty()) {
            throw new InvalidParameterException("Phone number cannot be null or empty");
        }

        OfficeDTO officeDto = new OfficeDTO();
        officeDto.setPhone(phone_number);
        OfficeDTO updated = officeService.updateOffice(office_code, officeDto);
        SuccessResponse response = new SuccessResponse("Office phone number updated successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllOffices() {
        try {
            List<OfficeDTO> offices = officeService.getAllOffices();

            if (offices == null || offices.isEmpty()) {
                // No offices found → treat as validation failure
                Map<String, String> response = new HashMap<>();
                response.put("timeStamp", LocalDateTime.now().toString());
                response.put("message", "Validation failed");
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.ok(offices);
        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Validation failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @GetMapping("/office/{officeCode}")
    public OfficeDTO getOfficeByCode(@PathVariable String officeCode) {
        Office office = officeService.getOfficeByCode(officeCode);
        return convertToDTO(office);
    }

    @GetMapping("/cities/{cities}")
    public List<OfficeDTO> getOfficesByCities(@PathVariable String cities) {
        // Split by comma
        List<String> cityList = Arrays.asList(cities.split(","));
        return officeService.getOfficesByCities(cityList)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private OfficeDTO convertToDTO(Office office) {
        OfficeDTO dto = new OfficeDTO();
        dto.setOfficeCode(office.getOfficeCode());
        dto.setCity(office.getCity());
        dto.setPhone(office.getPhone());
        dto.setAddressLine1(office.getAddressLine1());
        dto.setAddressLine2(office.getAddressLine2());
        dto.setState(office.getState());
        dto.setCountry(office.getCountry());
        dto.setPostalCode(office.getPostalCode());
        dto.setTerritory(office.getTerritory());

        // Convert employees to their IDs

        dto.setEmployeeNumbers(
                office.getEmployees().stream()
                        .map(Employee::getEmployeeNumber) // ✅ method reference
                        .collect(Collectors.toList())
        );

        return dto;
    }

}


