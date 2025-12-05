package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OfficeDTO;
import com.capgemini.classicmodelbusiness.entity.Office;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

public interface IOfficeService {

    //List<Office> getAllOffices();

    Optional<Office> getOfficeById(String officeCode);

    Office saveOffice(Office office);
    List<OfficeDTO> getAllOffices();
    void deleteOffice(String officeCode);

    List<Office> getOfficesByCountry(String country);

    List<Office> getOfficesByCity(String city);

    List<Office> getOfficesByTerritory(String territory);

    // New methods for the endpoints
    OfficeDTO addOffice(OfficeDTO officeDto);

    OfficeDTO updateOffice(String officeCode, OfficeDTO officeDto);

    Office getOfficeByCode(String officeCode);
    OfficeDTO createOffice(@Valid OfficeDTO officeDTO);
    List<Office> getOfficesByCities(List<String> cities);
}