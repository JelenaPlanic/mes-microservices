package rs.jelena.mes.machine_service.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.jelena.mes.machine_service.model.Machine;
import rs.jelena.mes.machine_service.model.MachineRequest;
import rs.jelena.mes.machine_service.service.MachineService;

import java.net.URI;
import java.util.List;

@RestController
public class MachineController {
    private final MachineService service;

    public MachineController(MachineService service){
        this.service = service;
    }

    @GetMapping("/machines/{id}")
    public ResponseEntity<Machine> getMachine(@PathVariable int id){
        return ResponseEntity.ok(service.getMachine(id));
    }

    @GetMapping("/machines")
    public ResponseEntity<List<Machine>> getAllMachines(){
        return  ResponseEntity.ok(service.getAllMachines());
    }

    @PostMapping("/machines")
    public ResponseEntity<Machine> createMachine(@Valid @RequestBody MachineRequest request){
        Machine created = service.createMachine(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.machineId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
