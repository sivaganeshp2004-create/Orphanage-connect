package com.orphanageconnect;

import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.repository.OrphanageRepository;
import com.orphanageconnect.service.OrphanageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OrphanageDirectoryAndDistrictTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrphanageService orphanageService;

    @Autowired
    private OrphanageRepository orphanageRepository;

    private Long chennaiOrphanageId;

    @BeforeEach
    public void setup() {
        orphanageRepository.deleteAll();

        // Seed test orphanages
        Orphanage o1 = new Orphanage();
        o1.setOrphanageName("Madurai Anbu Illam");
        o1.setDistrict("Madurai");
        o1.setAddress("123 Temple Road, Madurai");
        o1.setContact("+91 94444 11111");
        o1.setEmail("maduraianbu@example.org");
        o1.setDescription("Caring home for children in Madurai");
        o1.setChildrenCount(30);
        o1.setBankName("State Bank of India");
        o1.setAccountNumber("111222333");
        o1.setIfscCode("SBIN0001111");
        o1.setUpiId("maduraianbu@sbi");
        o1.setApproved(true);
        orphanageRepository.save(o1);

        Orphanage o2 = new Orphanage();
        o2.setOrphanageName("Chennai Karunai Home");
        o2.setDistrict("Chennai");
        o2.setAddress("45 Anna Salai, Chennai");
        o2.setContact("+91 94444 22222");
        o2.setEmail("chennaikarunai@example.org");
        o2.setDescription("Loving home for children in Chennai");
        o2.setChildrenCount(45);
        o2.setBankName("Indian Bank");
        o2.setAccountNumber("444555666");
        o2.setIfscCode("IDIB0002222");
        o2.setUpiId("chennaikarunai@indianbk");
        o2.setApproved(true);
        o2 = orphanageRepository.save(o2);
        this.chennaiOrphanageId = o2.getId();
    }

    @Test
    @DisplayName("7. District Selection Page Displays All Tamil Nadu Districts")
    public void testDistrictSelectionPage() throws Exception {
        mockMvc.perform(get("/districts"))
                .andExpect(status().isOk())
                .andExpect(view().name("districts/select-district"))
                .andExpect(model().attributeExists("districtSummaries"))
                .andExpect(model().attribute("totalDistricts", 38));
    }

    @Test
    @DisplayName("8. Orphanage Filtering by District")
    public void testOrphanageDistrictFiltering() throws Exception {
        mockMvc.perform(get("/orphanages").param("district", "Chennai"))
                .andExpect(status().isOk())
                .andExpect(view().name("orphanages/list"))
                .andExpect(model().attribute("selectedDistrict", "Chennai"))
                .andExpect(model().attribute("orphanages", hasSize(1)))
                .andExpect(model().attribute("totalFound", 1));

        List<Orphanage> chennaiHomes = orphanageService.getApprovedOrphanagesByDistrict("Chennai");
        assertEquals(1, chennaiHomes.size());
        assertEquals("Chennai Karunai Home", chennaiHomes.get(0).getOrphanageName());
    }

    @Test
    @DisplayName("8b. Orphanage Search by Name Keyword")
    public void testOrphanageKeywordSearch() throws Exception {
        mockMvc.perform(get("/orphanages").param("keyword", "Madurai"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("orphanages", hasSize(1)))
                .andExpect(model().attribute("totalFound", 1));
    }

    @Test
    @DisplayName("9. Orphanage Details View with Direct Donation Information")
    public void testOrphanageDetails() throws Exception {
        mockMvc.perform(get("/orphanages/" + chennaiOrphanageId))
                .andExpect(status().isOk())
                .andExpect(view().name("orphanages/details"))
                .andExpect(model().attributeExists("orphanage"))
                .andExpect(model().attributeExists("upiPaymentUrl"))
                .andExpect(model().attribute("orphanage", hasProperty("orphanageName", is("Chennai Karunai Home"))))
                .andExpect(model().attribute("orphanage", hasProperty("upiId", is("chennaikarunai@indianbk"))));
    }

    @Test
    @DisplayName("9b. Non-Existent Orphanage Returns Error")
    public void testNonExistentOrphanageReturnsError() throws Exception {
        mockMvc.perform(get("/orphanages/999999"))
                .andExpect(status().isOk())
                .andExpect(view().name("error/error"))
                .andExpect(model().attributeExists("errorMessage"));
    }
}
