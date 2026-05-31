package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.User;
import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.mappers.AthleteMapper;
import be.kdg.programming5.service.AthleteService;
import be.kdg.programming5.service.CountryService;
import be.kdg.programming5.service.springdata.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AthletesController.class)
public class AthletesControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AthleteService athleteService;

    @MockitoBean
    private CountryService countryService;

    @MockitoBean
    private AthleteMapper athleteMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void updateAthleteShouldReturnOkWhenUserIsOwner() throws Exception {
        Athlete athlete = new Athlete();
        User owner = new User();
        owner.setUsername("owner");
        owner.setRole(be.kdg.programming5.domain.UserRole.USER);
        athlete.setUser(owner);

        when(athleteService.getAthleteById(1)).thenReturn(Optional.of(athlete));
        when(athleteMapper.toDto(any())).thenReturn(new AthleteDto(1, "Updated", true, null, null, 1.80, null, null));
        mockMvc.perform(patch("/api/athletes/1")
                .with(csrf())
                .with(user(owner))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated\"}"))
                .andExpect(status().isOk());

        verify(athleteService).save(athlete);
    }

    @Test
    void updateAthleteShouldReturnForbiddenWhenUserIsNotOwner() throws Exception {
        Athlete athlete = new Athlete();
        User owner = new User();
        owner.setUsername("owner");
        athlete.setUser(owner);

        User notOwner = new User();
        notOwner.setUsername("not_owner");
        notOwner.setRole(be.kdg.programming5.domain.UserRole.USER);

        when(athleteService.getAthleteById(1)).thenReturn(Optional.of(athlete));
        mockMvc.perform(patch("/api/athletes/1")
                .with(csrf())
                .with(user(notOwner))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated\"}"))
                .andExpect(status().isForbidden());

        verify(athleteService, never()).save(any());
    }

    @Test
    void updateAthleteShouldReturnOkWhenUserIsAdmin() throws Exception {
        Athlete athlete = new Athlete();
        User owner = new User();
        owner.setUsername("owner");
        athlete.setUser(owner);

        User admin = new User();
        admin.setUsername("admin");
        admin.setRole(be.kdg.programming5.domain.UserRole.ADMIN);

        when(athleteService.getAthleteById(1)).thenReturn(Optional.of(athlete));
        when(athleteMapper.toDto(any())).thenReturn(new AthleteDto(1, "Updated", true, null, null, 1.80, null, null));
        mockMvc.perform(patch("/api/athletes/1")
                .with(csrf())
                .with(user(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated\"}"))
                .andExpect(status().isOk());

        verify(athleteService).save(athlete);
    }

    @Test
    void updateAthleteShouldReturnNotFoundWhenAthleteDoesNotExist() throws Exception {
        User regularUser = new User();
        regularUser.setUsername("some_user");
        regularUser.setRole(be.kdg.programming5.domain.UserRole.USER);

        when(athleteService.getAthleteById(999)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/api/athletes/999")
                .with(csrf())
                .with(user(regularUser))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated\"}"))
                .andExpect(status().isNotFound());
    }
}
