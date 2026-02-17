package cl.ifga.demo_fhir.controller;

import cl.ifga.demo_fhir.dto.practitioner.PractitionerRequest;
import cl.ifga.demo_fhir.dto.practitioner.PractitionerResponse;
import cl.ifga.demo_fhir.entity.PractitionerEntity;
import cl.ifga.demo_fhir.mapper.ApiMapper;
import cl.ifga.demo_fhir.repository.PractitionerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/practitioners")
public class PractitionerController {

    private final PractitionerRepository practitionerRepository;
    private final ApiMapper mapper;

    public PractitionerController(PractitionerRepository practitionerRepository, ApiMapper mapper) {
        this.practitionerRepository = practitionerRepository;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PractitionerResponse create(@Valid @RequestBody PractitionerRequest request) {
        practitionerRepository.findByIdentifier(request.identifier()).ifPresent(p -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un médico con ese identifier");
        });

        PractitionerEntity entity = new PractitionerEntity();
        mapper.apply(entity, request);
        entity = practitionerRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @GetMapping("/{id}")
    public PractitionerResponse getById(@PathVariable Long id) {
        PractitionerEntity entity = practitionerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico no encontrado"));
        return mapper.toResponse(entity);
    }

    @GetMapping
    public List<PractitionerResponse> list() {
        return practitionerRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}")
    public PractitionerResponse update(@PathVariable Long id, @Valid @RequestBody PractitionerRequest request) {
        PractitionerEntity entity = practitionerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico no encontrado"));

        practitionerRepository.findByIdentifier(request.identifier()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "identifier ya está en uso por otro médico");
            }
        });

        mapper.apply(entity, request);
        entity = practitionerRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!practitionerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico no encontrado");
        }
        practitionerRepository.deleteById(id);
    }
}
