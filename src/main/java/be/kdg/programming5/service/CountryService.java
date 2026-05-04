package be.kdg.programming5.service;

import be.kdg.programming5.domain.Country;

import java.util.List;
import java.util.Optional;

public interface CountryService {
    List<Country> getCountries();
    Optional<Country> getCountryById(int id);
    void deleteById(int id);
    Country save(Country country);
    Optional<Country> getCountryByName(String name);
}

