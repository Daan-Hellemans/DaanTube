package be.kdg.programming5.service;

import be.kdg.programming5.domain.Country;

import java.util.List;

public interface CountryService {
    List<Country> getCountries();
    Country getCountryById(Integer id);
    void save(Country country);
    void deleteById(Integer id);
}
