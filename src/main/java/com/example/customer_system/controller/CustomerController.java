package com.example.customer_system.controller;

import com.example.customer_system.entity.Customer;
import com.example.customer_system.entity.CustomerMobile;
import com.example.customer_system.entity.CustomerAddress;
import com.example.customer_system.repository.CustomerRepository;
import com.example.customer_system.repository.CountryRepository;
import com.example.customer_system.repository.CityRepository;
import com.example.customer_system.dto.CustomerExcelData;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private CityRepository cityRepository;


    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }


    @PostMapping
    public Customer createCustomer(@RequestBody Customer customer) {
        if (customer.getMobiles() != null) {
            for (CustomerMobile mobile : customer.getMobiles()) {
                mobile.setCustomer(customer);
            }
        }
        if (customer.getAddresses() != null) {
            for (CustomerAddress address : customer.getAddresses()) {
                address.setCustomer(customer);
            }
        }
        return customerRepository.save(customer);
    }


    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer customerDetails) {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        existingCustomer.setName(customerDetails.getName());
        existingCustomer.setDob(customerDetails.getDob());
        existingCustomer.setNic(customerDetails.getNic());


        if (existingCustomer.getMobiles() != null) {
            existingCustomer.getMobiles().clear();
        } else {
            existingCustomer.setMobiles(new ArrayList<>());
        }
        if (customerDetails.getMobiles() != null) {
            for (CustomerMobile mobile : customerDetails.getMobiles()) {
                mobile.setCustomer(existingCustomer);
                existingCustomer.getMobiles().add(mobile);
            }
        }


        if (existingCustomer.getAddresses() != null) {
            existingCustomer.getAddresses().clear();
        } else {
            existingCustomer.setAddresses(new ArrayList<>());
        }
        if (customerDetails.getAddresses() != null) {
            for (CustomerAddress address : customerDetails.getAddresses()) {
                address.setCustomer(existingCustomer);
                existingCustomer.getAddresses().add(address);
            }
        }

        return customerRepository.save(existingCustomer);
    }


    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable Long id) {
        customerRepository.deleteById(id);
    }


    @PostMapping("/upload")
    public ResponseEntity<?> uploadExcelData(@RequestParam("file") MultipartFile file) {
        try {
            EasyExcel.read(file.getInputStream(), CustomerExcelData.class, new PageReadListener<CustomerExcelData>(dataList -> {
                for (CustomerExcelData excelData : dataList) {
                    if (excelData == null || excelData.getName() == null || excelData.getNic() == null) {
                        continue;
                    }

                    Customer newCustomer = new Customer();
                    newCustomer.setName(excelData.getName());
                    newCustomer.setNic(excelData.getNic());

                    if (excelData.getDob() != null) {
                        try {
                            DateTimeFormatter smartFormatter = DateTimeFormatter.ofPattern("[yyyy-MM-dd][yyyy/MM/dd][yyyy/M/d][yyyy-M-d]");
                            newCustomer.setDob(LocalDate.parse(excelData.getDob().trim(), smartFormatter));
                        } catch (Exception e) {
                            continue;
                        }
                    }


                    if (excelData.getMobiles() != null && !excelData.getMobiles().trim().isEmpty()) {
                        List<CustomerMobile> mobileList = new ArrayList<>();
                        String[] mobileNumbers = excelData.getMobiles().split(",");
                        for (String num : mobileNumbers) {
                            CustomerMobile cm = new CustomerMobile();
                            cm.setMobileNumber(num.trim());
                            cm.setCustomer(newCustomer);
                            mobileList.add(cm);
                        }
                        newCustomer.setMobiles(mobileList);
                    }


                    if (excelData.getAddresses() != null && !excelData.getAddresses().trim().isEmpty()) {
                        List<CustomerAddress> addressList = new ArrayList<>();
                        String[] addressBlocks = excelData.getAddresses().split(";");
                        for (String block : addressBlocks) {
                            String[] parts = block.split("\\|");
                            if (parts.length >= 4) {
                                CustomerAddress newAddress = new CustomerAddress();
                                newAddress.setAddressLine1(parts[0].trim());
                                newAddress.setAddressLine2(parts[1].trim());

                                com.example.customer_system.entity.Country country = countryRepository.findByName(parts[3].trim());
                                if (country == null) {
                                    country = new com.example.customer_system.entity.Country();
                                    country.setName(parts[3].trim());
                                    country = countryRepository.save(country);
                                }

                                com.example.customer_system.entity.City city = cityRepository.findByName(parts[2].trim());
                                if (city == null) {
                                    city = new com.example.customer_system.entity.City();
                                    city.setName(parts[2].trim());
                                    city.setCountry(country);
                                    city = cityRepository.save(city);
                                }
                                newAddress.setCity(city);
                                newAddress.setCustomer(newCustomer);
                                addressList.add(newAddress);
                            }
                        }
                        newCustomer.setAddresses(addressList);
                    }
                    customerRepository.save(newCustomer);
                }
            })).sheet().doRead();

            return ResponseEntity.ok(Collections.singletonMap("message", "Advanced file uploaded successfully!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to upload the file.");
        }
    }
}