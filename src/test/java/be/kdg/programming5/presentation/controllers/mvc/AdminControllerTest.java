package be.kdg.programming5.presentation.controllers.mvc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousUserAccessingAdminUploadShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/upload-csv"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "regularUser", roles = "USER")
    void regularUserAccessingAdminUploadShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/admin/upload-csv"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "adminUser", roles = "ADMIN")
    void adminUserAccessingAdminUploadShouldSucceed() throws Exception {
        mockMvc.perform(get("/admin/upload-csv"))
                .andExpect(status().isOk())
                .andExpect(view().name("upload-csv"));
    }
}
