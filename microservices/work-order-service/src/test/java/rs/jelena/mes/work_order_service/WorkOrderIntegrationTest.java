package rs.jelena.mes.work_order_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mssqlserver.MSSQLServerContainer;
import rs.jelena.mes.work_order_service.client.ProductClient;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;
import rs.jelena.mes.work_order_service.model.ProductDto;
import rs.jelena.mes.work_order_service.model.WorkOrderStatus;
import rs.jelena.mes.work_order_service.repository.WorkOrderRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@Testcontainers
class WorkOrderIntegrationTest {

    @Container
    @ServiceConnection
    static MSSQLServerContainer sqlServer =
            new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();

    @Autowired MockMvc mockMvc;
    @Autowired WorkOrderRepository workOrderRepository;
    @MockitoBean ProductClient productClient;

    @BeforeEach
    void cleanDatabase() {
        workOrderRepository.deleteAll();
    }

    @Test
    void createdOrderIsSavedInDatabase() throws Exception {
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Osovina", 30));

        mockMvc.perform(post("/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plannedTimeSeconds").value(300));

        assertEquals(1, workOrderRepository.count());
    }

    @Test
    void startChangesStatusInDatabase() throws Exception {
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Osovina", 30));
        WorkOrderEntity order = workOrderRepository.save(new WorkOrderEntity(1, 10));

        mockMvc.perform(put("/work-orders/" + order.getId() + "/start"))
                .andExpect(status().isOk());

        WorkOrderEntity fromDb = workOrderRepository.findById(order.getId()).orElseThrow();
        assertEquals(WorkOrderStatus.IN_PROGRESS, fromDb.getStatus());
    }

    @Test
    void missingOrderReturns404() throws Exception {
        mockMvc.perform(get("/work-orders/999"))
                .andExpect(status().isNotFound());
    }
}

