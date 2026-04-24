package com.example.customer_system.config;

import com.example.customer_system.entity.City;
import com.example.customer_system.entity.Country;
import com.example.customer_system.repository.CityRepository;
import com.example.customer_system.repository.CountryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private CityRepository cityRepository;

    @Override
    public void run(String... args) throws Exception {
        if (countryRepository.count() == 0) {

            // Add Sri Lanka
            Country sriLanka = new Country();
            sriLanka.setName("Sri Lanka");
            sriLanka = countryRepository.save(sriLanka);

            City kandy = new City();
            kandy.setName("Kandy");
            kandy.setCountry(sriLanka);
            cityRepository.save(kandy);

            City colombo = new City();
            colombo.setName("Colombo");
            colombo.setCountry(sriLanka);
            cityRepository.save(colombo);

            // Add Australia
            Country australia = new Country();
            australia.setName("Australia");
            australia = countryRepository.save(australia);

            City sydney = new City();
            sydney.setName("Sydney");
            sydney.setCountry(australia);
            cityRepository.save(sydney);

            System.out.println("Master Data successfully injected!");
        }
    }
}