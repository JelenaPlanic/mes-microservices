package rs.jelena.mes.product_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mssqlserver.MSSQLServerContainer;
import rs.jelena.mes.product_service.entity.ProductEntity;
import rs.jelena.mes.product_service.repository.ProductRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import rs.jelena.mes.product_service.messaging.ProductEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@Testcontainers
class ProductIntegrationTest {

    @Container
    @ServiceConnection
    static MSSQLServerContainer sqlServer =
            new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();

    @Autowired MockMvc mockMvc;
    @Autowired ProductRepository productRepository;
    @MockitoBean ProductEventPublisher eventPublisher;   // lažni poštar

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
    }

    @Test
    void createdProductIsSavedInDatabase() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Osovina\",\"cycleTimeSeconds\":30}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Osovina"));

        assertEquals(1, productRepository.count());
    }

    @Test
    void invalidProductIsRejected() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"cycleTimeSeconds\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.cycleTimeSeconds").exists());

        assertEquals(0, productRepository.count());
    }

    @Test
    void serbianLettersAreSavedCorrectly() {
        ProductEntity saved = productRepository.save(new ProductEntity("Vođica šćž", 45));

        ProductEntity fromDb = productRepository.findById(saved.getId()).orElseThrow();

        assertEquals("Vođica šćž", fromDb.getName());
    }

    @Test
    void missingProductReturns404() throws Exception {
        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound());
    }
}

