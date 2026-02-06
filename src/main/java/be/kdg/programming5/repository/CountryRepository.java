package be.kdg.programming5.repository;

import be.kdg.programming5.domain.Country;

import java.util.List;

public interface CountryRepository {
    List<Country> getAllCountries();
    Country getCountryById(int id);
    void save(Country country);
    void deleteById(int id);
}
