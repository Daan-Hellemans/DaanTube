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
    public Optional<Country> getCountryById(int id) {
        Optional<Country> countryOpt = countryRepository.findByIdWithAthletes(id);
        countryOpt.ifPresent(country -> 
            country.getAthletes().forEach(athlete ->
                athlete.getMedalists().forEach(medal ->
                    medal.getSport().getName()
                )
            )
        );
        return countryOpt;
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
