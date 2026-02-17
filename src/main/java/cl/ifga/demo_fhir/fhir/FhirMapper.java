package cl.ifga.demo_fhir.fhir;

import cl.ifga.demo_fhir.entity.*;
import org.hl7.fhir.r4.model.*;

import java.util.Date;

public class FhirMapper {

    private static Date toDate(java.time.OffsetDateTime odt) {
        return odt == null ? null : Date.from(odt.toInstant());
    }

    public static Patient toFhir(PatientEntity e) {
        Patient p = new Patient();
        p.setId(e.getId().toString());

        // identifier (tu rut / id)
        if (e.getIdentifier() != null) {
            p.addIdentifier().setSystem("urn:ifga:patient-identifier").setValue(e.getIdentifier());
        }

        // name
        HumanName name = new HumanName();
        if (e.getGivenName() != null) name.addGiven(e.getGivenName());
        if (e.getFamilyName() != null) name.setFamily(e.getFamilyName());
        p.addName(name);

        // gender: "male" / "female" / "other" / "unknown"
        if (e.getGender() != null) {
            try {
                p.setGender(Enumerations.AdministrativeGender.fromCode(e.getGender()));
            } catch (Exception ignore) {
                // si algún día guardas "M/F", no rompas, déjalo sin gender
            }
        }

        // birthDate
        if (e.getBirthDate() != null) {
            p.setBirthDate(java.sql.Date.valueOf(e.getBirthDate()));
        }

        return p;
    }

    public static Practitioner toFhir(PractitionerEntity e) {
        Practitioner pr = new Practitioner();
        pr.setId(e.getId().toString());

        if (e.getIdentifier() != null) {
            pr.addIdentifier().setSystem("urn:ifga:practitioner-identifier").setValue(e.getIdentifier());
        }

        // Nombre del médico (texto simple)
        if (e.getName() != null) {
            pr.addName().setText(e.getName());
        }

        if (e.getSpecialty() != null) {
            pr.addQualification()
                    .getCode()
                    .addCoding()
                    .setSystem("urn:ifga:specialty")
                    .setCode(e.getSpecialty())
                    .setDisplay(e.getSpecialty());
        }

        return pr;
    }

    public static Appointment toFhir(AppointmentEntity a) {
        Appointment ap = new Appointment();
        ap.setId(a.getId().toString());

        // status FHIR Appointment: proposed | pending | booked | arrived | fulfilled | cancelled | noshow | entered-in-error | checked-in | waitlist
        if (a.getStatus() != null) {
            try {
                ap.setStatus(Appointment.AppointmentStatus.fromCode(a.getStatus()));
            } catch (Exception ignore) {
                // si tu status no calza 1:1, no rompas
            }
        }

        ap.setStart(toDate(a.getStartAt()));
        ap.setEnd(toDate(a.getEndAt()));

        // participant: Patient y Practitioner
        if (a.getPatient() != null) {
            ap.addParticipant()
                    .setActor(new Reference("Patient/" + a.getPatient().getId()))
                    .setStatus(Appointment.ParticipationStatus.ACCEPTED);
        }

        if (a.getPractitioner() != null) {
            ap.addParticipant()
                    .setActor(new Reference("Practitioner/" + a.getPractitioner().getId()))
                    .setStatus(Appointment.ParticipationStatus.ACCEPTED);
        }

        return ap;
    }

    public static Encounter toFhir(EncounterEntity e) {
        Encounter enc = new Encounter();
        enc.setId(e.getId().toString());

        // status FHIR Encounter: planned | arrived | triaged | in-progress | onleave | finished | cancelled | entered-in-error | unknown
        if (e.getStatus() != null) {
            try {
                enc.setStatus(Encounter.EncounterStatus.fromCode(e.getStatus()));
            } catch (Exception ignore) { }
        }

        Period period = new Period();
        period.setStart(toDate(e.getStartAt()));
        period.setEnd(toDate(e.getEndAt()));
        enc.setPeriod(period);

        // link a Appointment
        if (e.getAppointment() != null) {
            enc.addAppointment(new Reference("Appointment/" + e.getAppointment().getId()));

            // subject = patient
            if (e.getAppointment().getPatient() != null) {
                enc.setSubject(new Reference("Patient/" + e.getAppointment().getPatient().getId()));
            }

            // participant = practitioner
            if (e.getAppointment().getPractitioner() != null) {
                enc.addParticipant().setIndividual(
                        new Reference("Practitioner/" + e.getAppointment().getPractitioner().getId())
                );
            }
        }

        return enc;
    }
}
