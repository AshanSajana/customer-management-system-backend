package com.example.customer_system.controller;

import com.example.customer_system.entity.City;
import com.example.customer_system.entity.Country;
import com.example.customer_system.repository.CityRepository;
import com.example.customer_system.repository.CountryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/master-data")
@CrossOrigin(origins = "*")
public class MasterDataController {

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private CityRepository cityRepository;


    @GetMapping("/countries")
    public List<Country> getAllCountries() {
        return countryRepository.findAll();
    }


    @GetMapping("/cities/{countryId}")
    public List<City> getCitiesByCountry(@PathVariable Long countryId) {
        return cityRepository.findByCountryId(countryId);
    }


    @PostMapping("/countries")
    public Country createCountry(@RequestBody Country country) {
        return countryRepository.save(country);
    }


    @PostMapping("/cities")
    public City createCity(@RequestBody City city) {
        return cityRepository.save(city);
    }
}