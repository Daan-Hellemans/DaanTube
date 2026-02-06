package be.kdg.programming5.service.springdata;

import be.kdg.programming5.repository.CountryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.repository.CountryRepositorySpringData;

import java.util.List;

@Service
public class CountryRepositoryAdapter implements CountryRepository {

    private final CountryRepositorySpringData countryRepositorySpringData;

    public CountryRepositoryAdapter(CountryRepositorySpringData countryRepositorySpringData) {
        this.countryRepositorySpringData = countryRepositorySpringData;
    }

    @Override
    public List<Country> getAllCountries() {
        return countryRepositorySpringData.findAll();
    }

    @Override
    public Country getCountryById(int id) {
        return countryRepositorySpringData.findById(id).orElse(null);
    }

    @Override
    public void save(Country country) {
        countryRepositorySpringData.save(country);
    }
    @Override
    public void deleteById(int id) {
        countryRepositorySpringData.deleteById(id);
    }
}
