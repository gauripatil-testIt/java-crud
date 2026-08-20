package com.techverito.crud.controller;

import com.techverito.crud.model.Product;
import com.techverito.crud.repository.ProductRepository;
import com.techverito.crud.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductService service;

    @BeforeEach
    public void setUp() {
        // Repository is in-memory and persists within the test context.
        repository.delete(1);
        repository.delete(2);
        repository.delete(3);
        repository.delete(4);
        repository.delete(5);
        repository.delete(6);

        service.create("Banana", 1.5, 10);
        service.create("Apple", 2.0, 5);
        service.create("A\"quote", 3.2, 7);
        service.create("Car,rot", 4.1, 3);
    }

    @Test
    public void exportEndpoint_returnsTextCsvAttachment() throws Exception {
        mockMvc.perform(get("/api/products/export"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.valueOf("text/csv")))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"products.csv\""))
                .andExpect(content().string(startsWith("id,name,price,quantity\r\n")));
    }

    @Test
    public void exportEndpoint_sortsByNameAscendingInCsv() throws Exception {
        String csv = mockMvc.perform(get("/api/products/export"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        // Sorted by name ascending: "A\"quote" then "Apple" then "Banana" then "Car,rot"
        int idxQuote = csv.indexOf("\"A\"\"quote\"");
        int idxApple = csv.indexOf("\"Apple\"");
        int idxBanana = csv.indexOf("\"Banana\"");
        int idxCarrot = csv.indexOf("\"Car,rot\"");

        org.junit.jupiter.api.Assertions.assertTrue(idxQuote >= 0, "Expected name with quotes to be present");
        org.junit.jupiter.api.Assertions.assertTrue(idxApple >= 0, "Expected Apple to be present");
        org.junit.jupiter.api.Assertions.assertTrue(idxBanana >= 0, "Expected Banana to be present");
        org.junit.jupiter.api.Assertions.assertTrue(idxCarrot >= 0, "Expected Car,rot to be present");

        org.junit.jupiter.api.Assertions.assertTrue(idxQuote < idxApple);
        org.junit.jupiter.api.Assertions.assertTrue(idxApple < idxBanana);
        org.junit.jupiter.api.Assertions.assertTrue(idxBanana < idxCarrot);
    }

    @Test
    public void exportEndpoint_escapesRfc4180QuotesInName() throws Exception {
        mockMvc.perform(get("/api/products/export"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"A\"\"quote\"")))
                .andExpect(content().string(containsString("\"Car,rot\"")));
    }
}
