package cl.ifga.demo_fhir.controller;

import ca.uhn.fhir.parser.IParser;
import cl.ifga.demo_fhir.fhir.FhirMapper;
import cl.ifga.demo_fhir.repository.*;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping(value = "/fhir", produces = "application/fhir+json")
public class FhirController {

    private final IParser fhirJson;
    private final PatientRepository patientRepo;
    private final PractitionerRepository practitionerRepo;
    private final AppointmentRepository appointmentRepo;
    private final EncounterRepository encounterRepo;

    public FhirController(IParser fhirJson,
                          PatientRepository patientRepo,
                          PractitionerRepository practitionerRepo,
                          AppointmentRepository appointmentRepo,
                          EncounterRepository encounterRepo) {
        this.fhirJson = fhirJson;
        this.patientRepo = patientRepo;
        this.practitionerRepo = practitionerRepo;
        this.appointmentRepo = appointmentRepo;
        this.encounterRepo = encounterRepo;
    }

    // ---------- READ BY ID ----------

    @GetMapping("/Patient/{id}")
    public String getPatient(@PathVariable Long id) {
        var e = patientRepo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Patient no encontrado"));
        return fhirJson.encodeResourceToString(FhirMapper.toFhir(e));
    }

    @GetMapping("/Practitioner/{id}")
    public String getPractitioner(@PathVariable Long id) {
        var e = practitionerRepo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Practitioner no encontrado"));
        return fhirJson.encodeResourceToString(FhirMapper.toFhir(e));
    }

    @GetMapping("/Appointment/{id}")
    public String getAppointment(@PathVariable Long id) {
        var e = appointmentRepo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Appointment no encontrado"));
        return fhirJson.encodeResourceToString(FhirMapper.toFhir(e));
    }

    @GetMapping("/Encounter/{id}")
    public String getEncounter(@PathVariable Long id) {
        var e = encounterRepo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Encounter no encontrado"));
        return fhirJson.encodeResourceToString(FhirMapper.toFhir(e));
    }

    // ---------- LIST (BUNDLE) ----------

    @GetMapping("/Patient")
    public String listPatients() {
        var bundle = new Bundle();
        bundle.setType(Bundle.BundleType.SEARCHSET);

        patientRepo.findAll().forEach(p -> addEntry(bundle, "Patient/" + p.getId(), FhirMapper.toFhir(p)));
        bundle.setTotal(bundle.getEntry().size());

        return fhirJson.encodeResourceToString(bundle);
    }

    @GetMapping("/Appointment")
    public String listAppointments() {
        var bundle = new Bundle();
        bundle.setType(Bundle.BundleType.SEARCHSET);

        appointmentRepo.findAll().forEach(a -> addEntry(bundle, "Appointment/" + a.getId(), FhirMapper.toFhir(a)));
        bundle.setTotal(bundle.getEntry().size());

        return fhirJson.encodeResourceToString(bundle);
    }

    @GetMapping("/Encounter")
    public String listEncounters() {
        var bundle = new Bundle();
        bundle.setType(Bundle.BundleType.SEARCHSET);

        encounterRepo.findAll().forEach(e -> addEntry(bundle, "Encounter/" + e.getId(), FhirMapper.toFhir(e)));
        bundle.setTotal(bundle.getEntry().size());

        return fhirJson.encodeResourceToString(bundle);
    }

    @GetMapping("/Practitioner")
    public String listPractitioners() {
        var bundle = new Bundle();
        bundle.setType(Bundle.BundleType.SEARCHSET);

        practitionerRepo.findAll().forEach(p -> addEntry(bundle, "Practitioner/" + p.getId(), FhirMapper.toFhir(p)));
        bundle.setTotal(bundle.getEntry().size());

        return fhirJson.encodeResourceToString(bundle);
    }

    private void addEntry(Bundle bundle, String fullUrl, Resource resource) {
        bundle.addEntry()
                .setFullUrl(fullUrl)
                .setResource(resource);
    }
}
