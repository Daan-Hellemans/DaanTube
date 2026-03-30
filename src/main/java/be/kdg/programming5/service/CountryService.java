package be.kdg.programming5.service;

import be.kdg.programming5.domain.Country;

import java.util.List;

public interface CountryService {
    List<Country> getCountries();
    Country getCountryById(int id);
    void deleteById(int id);
    Country save(Country country);
    Country getCountryByName(String name);
}

