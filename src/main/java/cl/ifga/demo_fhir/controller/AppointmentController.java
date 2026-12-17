package cl.ifga.demo_fhir.controller;

import cl.ifga.demo_fhir.dto.appointment.AppointmentRequest;
import cl.ifga.demo_fhir.dto.appointment.AppointmentResponse;
import cl.ifga.demo_fhir.entity.AppointmentEntity;
import cl.ifga.demo_fhir.entity.PatientEntity;
import cl.ifga.demo_fhir.entity.PractitionerEntity;
import cl.ifga.demo_fhir.mapper.ApiMapper;
import cl.ifga.demo_fhir.repository.AppointmentRepository;
import cl.ifga.demo_fhir.repository.PatientRepository;
import cl.ifga.demo_fhir.repository.PractitionerRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;
    private final ApiMapper mapper;

    public AppointmentController(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            PractitionerRepository practitionerRepository,
            ApiMapper mapper
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.practitionerRepository = practitionerRepository;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(@Valid @RequestBody AppointmentRequest request) {

        if (request.endAt().isBefore(request.startAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endAt debe ser posterior a startAt");
        }

        PatientEntity patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente no existe"));

        PractitionerEntity practitioner = practitionerRepository.findById(request.practitionerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico no existe"));

        AppointmentEntity entity = new AppointmentEntity();
        entity.setPatient(patient);
        entity.setPractitioner(practitioner);
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setStatus("booked");

        entity = appointmentRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @GetMapping("/{id}")
    public AppointmentResponse getById(@PathVariable Long id) {
        AppointmentEntity entity = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
        return mapper.toResponse(entity);
    }

    @GetMapping
    public List<AppointmentResponse> list() {
        return appointmentRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada");
        }
        appointmentRepository.deleteById(id);
    }
}
