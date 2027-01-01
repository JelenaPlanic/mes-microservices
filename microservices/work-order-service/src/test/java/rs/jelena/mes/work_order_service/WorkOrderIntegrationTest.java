package rs.jelena.mes.work_order_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import org.testcontainers.rabbitmq.RabbitMQContainer;
import rs.jelena.mes.work_order_service.client.ProductClient;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;
import rs.jelena.mes.work_order_service.messaging.ProductEvent;
import rs.jelena.mes.work_order_service.model.ProductDto;
import rs.jelena.mes.work_order_service.model.WorkOrderStatus;
import rs.jelena.mes.work_order_service.repository.ProductCopyRepository;
import rs.jelena.mes.work_order_service.repository.WorkOrderRepository;

import java.time.Duration;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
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

    @Container   // novo: prava pošta, samo za test
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management");

    @Autowired MockMvc mockMvc;
    @Autowired WorkOrderRepository workOrderRepository;
    @Autowired ProductCopyRepository productCopyRepository;   //
    @Autowired RabbitTemplate rabbitTemplate;                 //  test glumi product-service
    @MockitoBean ProductClient productClient;

    @BeforeEach
    void cleanDatabase() {
        workOrderRepository.deleteAll();
        productCopyRepository.deleteAll();
    }

    @Test
    void createdOrderIsSavedInDatabase() throws Exception {
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Osovina", 30));

        mockMvc.perform(post("/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":10,\"machineId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plannedTimeSeconds").value(300));

        assertEquals(1, workOrderRepository.count());
    }

    @Test
    void startChangesStatusInDatabase() throws Exception {
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Osovina", 30));
        WorkOrderEntity order = workOrderRepository.save(new WorkOrderEntity(1, 10, 1));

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

    @Test   // novo: ista poruka dvaput, a red je samo jedan
    void repeatedMessageMakesOnlyOneCopy() {
        ProductEvent event = new ProductEvent(5, "Matica", 12);

        rabbitTemplate.convertAndSend("products", "product.created", event);
        rabbitTemplate.convertAndSend("products", "product.created", event);
        rabbitTemplate.convertAndSend("products", "product.updated", new ProductEvent(5, "Matica M8", 12));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertEquals("Matica M8", productCopyRepository.findById(5).orElseThrow().getName()));
        assertEquals(1, productCopyRepository.count());
    }

    @Test   // novo: obrisan proizvod ostaje kao neaktivna kopija
    void deletedProductStaysAsInactiveCopy() {
        rabbitTemplate.convertAndSend("products", "product.created", new ProductEvent(6, "Zavrtanj", 15));
        rabbitTemplate.convertAndSend("products", "product.deleted", new ProductEvent(6, "Zavrtanj", 15));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertFalse(productCopyRepository.findById(6).orElseThrow().isActive()));
    }
}