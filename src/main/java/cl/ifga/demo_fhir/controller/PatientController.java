package cl.ifga.demo_fhir.controller;

import cl.ifga.demo_fhir.dto.patient.PatientRequest;
import cl.ifga.demo_fhir.dto.patient.PatientResponse;
import cl.ifga.demo_fhir.entity.PatientEntity;
import cl.ifga.demo_fhir.mapper.ApiMapper;
import cl.ifga.demo_fhir.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientRepository patientRepository;
    private final ApiMapper mapper;

    public PatientController(PatientRepository patientRepository, ApiMapper mapper) {
        this.patientRepository = patientRepository;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse create(@Valid @RequestBody PatientRequest request) {
        patientRepository.findByIdentifier(request.identifier()).ifPresent(p -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un paciente con ese identifier");
        });

        PatientEntity entity = new PatientEntity();
        mapper.apply(entity, request);
        entity = patientRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @GetMapping("/{id}")
    public PatientResponse getById(@PathVariable Long id) {
        PatientEntity entity = patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente no encontrado"));
        return mapper.toResponse(entity);
    }

    @GetMapping
    public List<PatientResponse> list() {
        return patientRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}")
    public PatientResponse update(@PathVariable Long id, @Valid @RequestBody PatientRequest request) {
        PatientEntity entity = patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente no encontrado"));

        patientRepository.findByIdentifier(request.identifier()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "identifier ya está en uso por otro paciente");
            }
        });

        mapper.apply(entity, request);
        entity = patientRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente no encontrado");
        }
        patientRepository.deleteById(id);
    }
}
