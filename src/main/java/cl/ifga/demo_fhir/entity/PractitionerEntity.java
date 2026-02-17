package cl.ifga.demo_fhir.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "practitioners", indexes = {
        @Index(name = "idx_practitioner_identifier", columnList = "identifier", unique = true)
})
public class PractitionerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String identifier;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 120)
    private String specialty;

    public PractitionerEntity() {}

    public Long getId() { return id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
}
