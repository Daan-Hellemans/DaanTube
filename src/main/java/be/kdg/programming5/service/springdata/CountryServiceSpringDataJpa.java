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

    private final CountryRepositorySpringData countryRepository;

    public CountryServiceSpringDataJpa(CountryRepositorySpringData countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Override
    public List<Country> getCountries() {
        return countryRepository.findAllWithAthletes();
    }

    @Override
    public Country getCountryById(int id) {
        return countryRepository.findByIdWithAthletes(id).orElse(null);
    }

    @Override
    public void deleteById(int id) {
        countryRepository.deleteById(id);
    }
}
