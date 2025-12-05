package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.OfficeDTO;
import com.capgemini.classicmodelbusiness.entity.Office;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IOfficeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Office Controller Tests")
class OfficeControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IOfficeService officeService;

    @InjectMocks
    private OfficeController officeController;

    private OfficeDTO testOfficeDTO;
    private Office testOffice;

    @BeforeEach
    void setUp() {
        testOfficeDTO = new OfficeDTO();
        testOfficeDTO.setOfficeCode("1");
        testOfficeDTO.setCity("New York");
        testOfficeDTO.setPhone("212-555-1234");
        testOfficeDTO.setAddressLine1("123 Main St");
        testOfficeDTO.setCountry("USA");
        testOfficeDTO.setPostalCode("10001");

        testOffice = new Office();
        testOffice.setOfficeCode("1");
        testOffice.setCity("New York");
        testOffice.setEmployees(new java.util.ArrayList<>()); // Initialize empty employees list
    }

    @Test
    @DisplayName("Should add office successfully")
    void testAddOffice_Success() {
        when(officeService.addOffice(any(OfficeDTO.class))).thenReturn(testOfficeDTO);

        ResponseEntity<SuccessResponse> response = officeController.addOffice(testOfficeDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(officeService, times(1)).addOffice(any(OfficeDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when adding null office")
    void testAddOffice_NullOffice() {
        assertThrows(InvalidParameterException.class, () ->
            officeController.addOffice(null)
        );
    }

    @Test
    @DisplayName("Should update office successfully")
    void testUpdateOffice_Success() {
        when(officeService.updateOffice(eq("1"), any(OfficeDTO.class))).thenReturn(testOfficeDTO);

        ResponseEntity<SuccessResponse> response = officeController.updateOffice("1", testOfficeDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(officeService, times(1)).updateOffice(eq("1"), any(OfficeDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when office code is empty")
    void testUpdateOffice_EmptyCode() {
        assertThrows(InvalidParameterException.class, () ->
            officeController.updateOffice("", testOfficeDTO)
        );
    }

    @Test
    @DisplayName("Should throw exception when updating with null office")
    void testUpdateOffice_NullOffice() {
        assertThrows(InvalidParameterException.class, () ->
            officeController.updateOffice("1", null)
        );
    }

    @Test
    @DisplayName("Should update office phone number successfully")
    void testUpdateOfficePhoneNumber_Success() {
        when(officeService.updateOffice(eq("1"), any(OfficeDTO.class))).thenReturn(testOfficeDTO);

        ResponseEntity<SuccessResponse> response = officeController.updateOfficePhoneNumber("1", "212-555-9999");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(officeService, times(1)).updateOffice(eq("1"), any(OfficeDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when office code is empty in phone update")
    void testUpdateOfficePhoneNumber_EmptyCode() {
        assertThrows(InvalidParameterException.class, () ->
            officeController.updateOfficePhoneNumber("", "212-555-9999")
        );
    }

    @Test
    @DisplayName("Should throw exception when phone number is empty")
    void testUpdateOfficePhoneNumber_EmptyPhone() {
        assertThrows(InvalidParameterException.class, () ->
            officeController.updateOfficePhoneNumber("1", "")
        );
    }

    @Test
    @DisplayName("Should retrieve all offices successfully")
    void testGetAllOffices_Success() {
        List<OfficeDTO> offices = Collections.singletonList(testOfficeDTO);
        when(officeService.getAllOffices()).thenReturn(offices);

        ResponseEntity<?> response = officeController.getAllOffices();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(officeService, times(1)).getAllOffices();
    }

    @Test
    @DisplayName("Should return bad request when no offices found")
    void testGetAllOffices_Empty() {
        when(officeService.getAllOffices()).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = officeController.getAllOffices();

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Should retrieve office by code successfully")
    void testGetOfficeByCode_Success() {
        when(officeService.getOfficeByCode("1")).thenReturn(testOffice);

        OfficeDTO response = officeController.getOfficeByCode("1");

        assertNotNull(response);
        assertEquals("1", response.getOfficeCode());
        verify(officeService, times(1)).getOfficeByCode("1");
    }

    @Test
    @DisplayName("Should retrieve offices by cities successfully")
    void testGetOfficesByCities_Success() {
        List<Office> offices = Collections.singletonList(testOffice);
        when(officeService.getOfficesByCities(anyList())).thenReturn(offices);

        List<OfficeDTO> response = officeController.getOfficesByCities("New York,Boston");

        assertNotNull(response);
        verify(officeService, times(1)).getOfficesByCities(anyList());
    }

    @Test
    @DisplayName("Should handle exception in get all offices")
    void testGetAllOffices_Exception() {
        when(officeService.getAllOffices()).thenThrow(new RuntimeException("DB Error"));

        ResponseEntity<?> response = officeController.getAllOffices();

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}

