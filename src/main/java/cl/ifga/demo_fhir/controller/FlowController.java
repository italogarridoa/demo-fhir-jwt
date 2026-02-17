package cl.ifga.demo_fhir.controller;

import cl.ifga.demo_fhir.service.FlowService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/flow")
public class FlowController {

    private final FlowService flowService;

    public FlowController(FlowService flowService) {
        this.flowService = flowService;
    }

    @PostMapping("/basic")
    @ResponseStatus(HttpStatus.CREATED)
    public FlowService.FlowResult createBasic(@RequestBody FlowService.FlowRequest request) {
        // validación mínima opcional
        if (request.appointmentStartAt() == null || request.appointmentEndAt() == null) {
            throw new IllegalArgumentException("appointmentStartAt y appointmentEndAt son obligatorios");
        }
        return flowService.createBasicFlow(request);
    }
}
