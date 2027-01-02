package rs.jelena.mes.machine_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mssqlserver.MSSQLServerContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import rs.jelena.mes.machine_service.entity.MachineEntity;
import rs.jelena.mes.machine_service.messaging.WorkOrderEvent;
import rs.jelena.mes.machine_service.model.MachineStatus;
import rs.jelena.mes.machine_service.repository.MachineRepository;

import java.time.Duration;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@Testcontainers
class MachineIntegrationTest {

    @Container   // prava baza, samo za test
    @ServiceConnection
    static MSSQLServerContainer sqlServer =
            new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();

    @Container   // prava pošta, samo za test
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management");

    @Autowired MockMvc mockMvc;
    @Autowired MachineRepository machineRepository;
    @Autowired RabbitTemplate rabbitTemplate;   // test glumi work-order-service

    @BeforeEach
    void cleanDatabase() {
        machineRepository.deleteAll();
    }

    @Test
    void createdMachineIsSavedAsAvailable() throws Exception {
        mockMvc.perform(post("/machines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"CNC 1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        assertEquals(1, machineRepository.count());
    }

    @Test
    void emptyNameReturns400() throws Exception {
        mockMvc.perform(post("/machines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingMachineReturns404() throws Exception {
        mockMvc.perform(get("/machines/999"))
                .andExpect(status().isNotFound());
    }

    @Test   // nalog pokrenut pa završen: RUNNING pa AVAILABLE
    void machineFollowsWorkOrder() {
        int id = machineRepository.save(new MachineEntity("CNC 1")).getId();

        send("work-order.started", id);
        waitForStatus(id, MachineStatus.RUNNING);

        send("work-order.completed", id);
        waitForStatus(id, MachineStatus.AVAILABLE);
    }

    @Test   // pismo za nepostojeću mašinu ne sme da zaustavi sledeće pismo
    void unknownMachineDoesNotBlockNextMessage() {
        int id = machineRepository.save(new MachineEntity("CNC 1")).getId();

        send("work-order.started", 999999);
        send("work-order.started", id);

        waitForStatus(id, MachineStatus.RUNNING);
    }

    private void send(String routingKey, int machineId) {
        rabbitTemplate.convertAndSend("work-orders", routingKey, new WorkOrderEvent(5, machineId));
    }

    private void waitForStatus(int machineId, MachineStatus expected) {
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertEquals(expected, machineRepository.findById(machineId).orElseThrow().getStatus()));
    }
}

