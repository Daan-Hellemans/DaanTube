package be.kdg.programming5.presentation.mappers;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.controllers.api.dto.MedalistDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AthleteMapper {

    @Mapping(target = "countryName", source = "country.name")
    @Mapping(target = "medals", source = "medalists")
    AthleteDto toDto(Athlete athlete);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "country", ignore = true)
    @Mapping(target = "medalists", ignore = true)
    @Mapping(target = "user", ignore = true)
    Athlete toEntity(AthleteDto dto);

    @Mapping(target = "sportName", source = "sport.name")
    @Mapping(target = "medalType", expression = "java(medalist.getMedal() != null ? medalist.getMedal().toString() : null)")
    MedalistDto toMedalistDto(Medalist medalist);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "country", ignore = true)
    @Mapping(target = "medalists", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntityFromDto(AthleteDto dto, @MappingTarget Athlete athlete);
}
