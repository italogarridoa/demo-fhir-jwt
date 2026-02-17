package cl.ifga.demo_fhir.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "patients", indexes = {
        @Index(name = "idx_patient_identifier", columnList = "identifier", unique = true)
})
public class PatientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String identifier;

    @Column(nullable = false, length = 80)
    private String givenName;

    @Column(nullable = false, length = 80)
    private String familyName;

    private LocalDate birthDate;

    @Column(length = 16)
    private String gender; // male|female|other|unknown

    public PatientEntity() {}

    public Long getId() { return id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getGivenName() { return givenName; }
    public void setGivenName(String givenName) { this.givenName = givenName; }

    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
}

