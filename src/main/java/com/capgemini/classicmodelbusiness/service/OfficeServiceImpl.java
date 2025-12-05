package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OfficeDTO;
import com.capgemini.classicmodelbusiness.entity.Office;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.IOfficeRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OfficeServiceImpl implements IOfficeService {


    private final IOfficeRepository officeRepository;
    private final ModelMapper modelMapper;


    @Override
    public Optional<Office> getOfficeById(String officeCode) {
        return officeRepository.findById(officeCode);
    }

    @Override
    public Office saveOffice(Office office) {
        return officeRepository.save(office);
    }

    @Override
    public void deleteOffice(String officeCode) {
        officeRepository.deleteById(officeCode);
    }

    @Override
    public List<Office> getOfficesByCountry(String country) {
        return officeRepository.findByCountry(country);
    }

    @Override
    public List<Office> getOfficesByCity(String city) {
        return officeRepository.findByCity(city);
    }

    @Override
    public List<Office> getOfficesByTerritory(String territory) {
        return officeRepository.findByTerritory(territory);
    }
    @Override
    public List<Office> getOfficesByCities(List<String> cities) {
        return officeRepository.findByCityIn(cities);
    }

    @Override
    public OfficeDTO addOffice(OfficeDTO officeDto) {
        if (officeDto.getOfficeCode() == null || officeDto.getOfficeCode().trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }
        if (officeDto.getCity() == null || officeDto.getCity().trim().isEmpty()) {
            throw new InvalidParameterException("City cannot be null or empty");
        }

        // Validate field lengths to avoid DB constraint errors
        validateOfficeFields(officeDto);

        // Check if office code already exists
        if (officeRepository.findById(officeDto.getOfficeCode()).isPresent()) {
            throw new InvalidParameterException("Office code already exists: " + officeDto.getOfficeCode());
        }

        // Create new Office entity
        Office office = new Office();
        office.setOfficeCode(officeDto.getOfficeCode());
        office.setCity(officeDto.getCity());
        office.setPhone(officeDto.getPhone());
        office.setAddressLine1(officeDto.getAddressLine1());
        office.setAddressLine2(officeDto.getAddressLine2());
        office.setState(officeDto.getState());
        office.setCountry(officeDto.getCountry());
        office.setPostalCode(officeDto.getPostalCode());
        office.setTerritory(officeDto.getTerritory());

        Office saved = officeRepository.save(office);
        return mapToDTO(saved);
    }

    @Override
    public OfficeDTO updateOffice(String officeCode, OfficeDTO officeDto) {
        if (officeCode == null || officeCode.trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }

        // Validate incoming fields lengths before applying
        validateOfficeFields(officeDto);

        Office office = officeRepository.findById(officeCode)
                .orElseThrow(() -> new ResourceNotFoundException("Office not found with code: " + officeCode));

        // Update fields using setters
        if (officeDto.getCity() != null && !officeDto.getCity().trim().isEmpty()) {
            office.setCity(officeDto.getCity());
        }
        if (officeDto.getPhone() != null && !officeDto.getPhone().trim().isEmpty()) {
            office.setPhone(officeDto.getPhone());
        }
        if (officeDto.getAddressLine1() != null && !officeDto.getAddressLine1().trim().isEmpty()) {
            office.setAddressLine1(officeDto.getAddressLine1());
        }
        if (officeDto.getAddressLine2() != null && !officeDto.getAddressLine2().trim().isEmpty()) {
            office.setAddressLine2(officeDto.getAddressLine2());
        }
        if (officeDto.getState() != null && !officeDto.getState().trim().isEmpty()) {
            office.setState(officeDto.getState());
        }
        if (officeDto.getCountry() != null && !officeDto.getCountry().trim().isEmpty()) {
            office.setCountry(officeDto.getCountry());
        }
        if (officeDto.getPostalCode() != null && !officeDto.getPostalCode().trim().isEmpty()) {
            office.setPostalCode(officeDto.getPostalCode());
        }
        if (officeDto.getTerritory() != null && !officeDto.getTerritory().trim().isEmpty()) {
            office.setTerritory(officeDto.getTerritory());
        }

        Office updated = officeRepository.save(office);
        return mapToDTO(updated);
    }

    // New helper to validate field lengths
    private void validateOfficeFields(OfficeDTO dto) {
        if (dto == null) return;
        if (dto.getCity() != null && dto.getCity().length() > 50) {
            throw new InvalidParameterException("City must be at most 50 characters");
        }
        if (dto.getPhone() != null && dto.getPhone().length() > 50) {
            throw new InvalidParameterException("Phone must be at most 50 characters");
        }
        if (dto.getAddressLine1() != null && dto.getAddressLine1().length() > 50) {
            throw new InvalidParameterException("AddressLine1 must be at most 50 characters");
        }
        if (dto.getAddressLine2() != null && dto.getAddressLine2().length() > 50) {
            throw new InvalidParameterException("AddressLine2 must be at most 50 characters");
        }
        if (dto.getState() != null && dto.getState().length() > 50) {
            throw new InvalidParameterException("State must be at most 50 characters");
        }
        if (dto.getCountry() != null && dto.getCountry().length() > 50) {
            throw new InvalidParameterException("Country must be at most 50 characters");
        }
        if (dto.getPostalCode() != null && dto.getPostalCode().length() > 15) {
            throw new InvalidParameterException("PostalCode must be at most 15 characters");
        }
        if (dto.getTerritory() != null && dto.getTerritory().length() > 10) {
            throw new InvalidParameterException("Territory must be at most 10 characters");
        }
    }

    private OfficeDTO mapToDTO(Office office) {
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
        if (office.getEmployees() != null && !office.getEmployees().isEmpty()) {
            try {
                dto.setEmployeeNumbers(office.getEmployees().stream()
                        .map(employee -> employee.getEmployeeNumber())
                        .collect(Collectors.toList()));
            } catch (Exception ex) {
                // defensive: if employees can't be loaded, skip setting them
            }
        }
        return dto;
    }


    public List<OfficeDTO> getAllOffices()
    {
        return officeRepository.findAll()
                .stream()
                .map(office -> modelMapper.map(office,OfficeDTO.class))
                .collect(Collectors.toList());
    }




    @Override
    public Office getOfficeByCode(String officeCode)


    {
        return officeRepository.findById(officeCode).orElse(null);
    }

    @Override
    public OfficeDTO createOffice(OfficeDTO officeDTO) {
        return null;
    }
}