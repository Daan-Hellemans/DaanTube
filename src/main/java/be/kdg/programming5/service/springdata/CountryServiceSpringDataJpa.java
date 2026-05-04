package be.kdg.programming5.service.springdata;

import jakarta.transaction.Transactional;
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

    @Transactional
    @Override
    public List<Country> getCountries() {
        List<Country> countries = countryRepository.findAllWithAthletes();
        countries.forEach(country -> country.getAthletes().forEach(athlete -> {
            athlete.getMedalists().forEach(medal -> {
                medal.getSport().getName();
            });
        }));
        return countries;
    }

    @Transactional
    @Override
    public Country getCountryById(int id) {
        Country country = countryRepository.findByIdWithAthletes(id).orElse(null);
        if (country != null) {
            country.getAthletes().forEach(athlete ->
                    athlete.getMedalists().forEach(medal ->
                            medal.getSport().getName()
                    )
            );
        }
        return country;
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
    public Country getCountryByName(String name) {
        return countryRepository.findByName(name).orElse(null);
    }

}
