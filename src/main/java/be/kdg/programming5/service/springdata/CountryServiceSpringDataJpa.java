package be.kdg.programming5.service.springdata;

import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.repository.CountryRepositorySpringData;
import be.kdg.programming5.service.CountryService;

import java.util.List;

@Service
public class CountryServiceSpringDataJpa implements CountryService {

    private final CountryRepositorySpringData countryRepositorySpringData;

    public CountryServiceSpringDataJpa(CountryRepositorySpringData countryRepositorySpringData) {
        this.countryRepositorySpringData = countryRepositorySpringData;
    }

    @Override
    public List<Country> getCountries() {
        return countryRepositorySpringData.findAll();
    }

    @Override
    public Country getCountryById(Integer id) {
        return countryRepositorySpringData.findById(id).orElse(null);
    }

    @Override
    public void save(Country country) {
        countryRepositorySpringData.save(country);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        Country country = countryRepositorySpringData.findById(id).orElse(null);
        if (country == null) return;
        if (country.getAthletes() != null) {
            country.getAthletes().forEach(a -> a.setCountry(null));
        }
        country.getAthletes().clear();
        countryRepositorySpringData.delete(country);
    }

}
