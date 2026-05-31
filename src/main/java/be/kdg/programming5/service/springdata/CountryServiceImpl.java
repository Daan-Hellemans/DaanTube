package be.kdg.programming5.service.springdata;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.repository.CountryRepository;
import be.kdg.programming5.service.CountryService;

import java.util.List;
import java.util.Optional;

@Service
public class CountryServiceImpl implements CountryService {

    private final CountryRepository countryRepository;

    public CountryServiceImpl(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Transactional
    @Override
    public List<Country> getCountries() {
        return countryRepository.findAllWithAthletesAndMedals();
    }

    @Transactional
    @Override
    public Optional<Country> getCountryById(int id) {
        return countryRepository.findByIdWithAthletesAndMedals(id);
    }

    @Override
    public void deleteById(int id) {
        countryRepository.deleteById(id);
    }
    @Override
    public Country save(Country country){
        return countryRepository.save(country);
    }

    @Override
    public Optional<Country> getCountryByName(String name) {
        return countryRepository.findByName(name);
    }

}
