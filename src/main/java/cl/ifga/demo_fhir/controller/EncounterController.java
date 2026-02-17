package cl.ifga.demo_fhir.controller;

import cl.ifga.demo_fhir.dto.encounter.EncounterRequest;
import cl.ifga.demo_fhir.dto.encounter.EncounterResponse;
import cl.ifga.demo_fhir.entity.AppointmentEntity;
import cl.ifga.demo_fhir.entity.EncounterEntity;
import cl.ifga.demo_fhir.mapper.ApiMapper;
import cl.ifga.demo_fhir.repository.AppointmentRepository;
import cl.ifga.demo_fhir.repository.EncounterRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/encounters")
public class EncounterController {

    private final EncounterRepository encounterRepository;
    private final AppointmentRepository appointmentRepository;
    private final ApiMapper mapper;

    public EncounterController(
            EncounterRepository encounterRepository,
            AppointmentRepository appointmentRepository,
            ApiMapper mapper
    ) {
        this.encounterRepository = encounterRepository;
        this.appointmentRepository = appointmentRepository;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EncounterResponse create(@Valid @RequestBody EncounterRequest request) {

        if (request.endAt().isBefore(request.startAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endAt debe ser posterior a startAt");
        }

        AppointmentEntity appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment no existe"));

        encounterRepository.findByAppointment_Id(request.appointmentId()).ifPresent(e -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita ya tiene un encounter asociado");
        });

        EncounterEntity entity = new EncounterEntity();
        entity.setAppointment(appointment);
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setStatus(request.status());

        entity = encounterRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @GetMapping("/{id}")
    public EncounterResponse getById(@PathVariable Long id) {
        EncounterEntity entity = encounterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter no encontrado"));
        return mapper.toResponse(entity);
    }

    @GetMapping
    public List<EncounterResponse> list() {
        return encounterRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!encounterRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter no encontrado");
        }
        encounterRepository.deleteById(id);
    }
}
