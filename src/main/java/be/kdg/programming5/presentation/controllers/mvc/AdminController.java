package be.kdg.programming5.presentation.controllers.mvc;

import be.kdg.programming5.service.OlympicSportService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.logging.Logger;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final Logger logger = Logger.getLogger(this.getClass().getName());
    private final OlympicSportService olympicSportService;

    public AdminController(OlympicSportService olympicSportService) {
        this.olympicSportService = olympicSportService;
    }

    @GetMapping("/upload-csv")
    public String showUploadCsvForm() {
        return "upload-csv";
    }

    @PostMapping("/upload-csv")
    public String handleCsvUpload(@RequestParam("file") MultipartFile file,
                                  RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid CSV file to upload.");
            return "redirect:/admin/upload-csv";
        }

        try {
            byte[] bytes = file.getBytes();
            logger.info("Controller received CSV file: " + file.getOriginalFilename() + " (" + bytes.length + " bytes)");
            
            // Trigger asynchronous processing
            olympicSportService.importSportsAsync(bytes);

            redirectAttributes.addFlashAttribute("successMessage", "CSV file upload started successfully! The Olympic events are being processed in the background.");
        } catch (IOException e) {
            logger.severe("Failed to read uploaded CSV file: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "An error occurred while reading the uploaded file.");
        }

        return "redirect:/admin/upload-csv";
    }
}
