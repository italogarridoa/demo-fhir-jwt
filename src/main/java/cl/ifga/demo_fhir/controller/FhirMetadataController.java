package cl.ifga.demo_fhir.controller;

import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.r4.model.CapabilityStatement;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.UriType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/fhir", produces = "application/fhir+json")
public class FhirMetadataController {

    private final IParser fhirJson;

    public FhirMetadataController(IParser fhirJson) {
        this.fhirJson = fhirJson;
    }

    @GetMapping("/metadata")
    public String metadata() {
        CapabilityStatement cs = new CapabilityStatement();

        cs.setStatus(Enumerations.PublicationStatus.ACTIVE);
        cs.setFhirVersion(Enumerations.FHIRVersion._4_0_1);
        cs.setKind(CapabilityStatement.CapabilityStatementKind.INSTANCE);

        cs.getSoftware()
                .setName("IFGA Demo FHIR Server")
                .setVersion("0.0.1");

        cs.getImplementation()
                .setDescription("Demo FHIR facade sobre DB PostgreSQL (JPA) + JWT");

        // Formatos soportados
        cs.addFormat("application/fhir+json");

        // Seguridad (Bearer JWT)
        cs.getRestFirstRep()
                .getSecurity()
                .setCors(true)
                .addService()
                .addCoding()
                .setSystem("http://terminology.hl7.org/CodeSystem/restful-security-service")
                .setCode("Bearer")
                .setDisplay("Bearer Token (JWT)");

        // REST section
        var rest = cs.getRestFirstRep();
        rest.setMode(CapabilityStatement.RestfulCapabilityMode.SERVER);

        // Recursos expuestos
        addResource(rest, "Patient");
        addResource(rest, "Practitioner");
        addResource(rest, "Appointment");
        addResource(rest, "Encounter");

        // (opcional) Documentación general
        cs.getText().setStatus(org.hl7.fhir.r4.model.Narrative.NarrativeStatus.GENERATED);
        cs.getText().setDivAsString("""
                <div xmlns="http://www.w3.org/1999/xhtml">
                  <h2>IFGA Demo FHIR Server</h2>
                  <p>Endpoints FHIR de lectura/búsqueda (Bundle) para Patient, Practitioner, Appointment, Encounter.</p>
                  <p>Seguridad: Authorization: Bearer &lt;jwt&gt;</p>
                </div>
                """);

        return fhirJson.encodeResourceToString(cs);
    }

    private void addResource(CapabilityStatement.CapabilityStatementRestComponent rest, String type) {
        var r = rest.addResource();
        r.setType(type);

        // Interacciones soportadas:
        r.addInteraction().setCode(CapabilityStatement.TypeRestfulInteraction.READ);
        r.addInteraction().setCode(CapabilityStatement.TypeRestfulInteraction.SEARCHTYPE);

        // (opcional) profile URL (si no tienes perfiles propios, puedes omitirlo)
        // r.setProfile(new CanonicalType("http://hl7.org/fhir/StructureDefinition/" + type));

        // search params típicos (opcional, solo para verse más pro)
        if ("Patient".equals(type)) {
            r.addSearchParam().setName("identifier").setType(Enumerations.SearchParamType.TOKEN);
            r.addSearchParam().setName("name").setType(Enumerations.SearchParamType.STRING);
        }
        if ("Appointment".equals(type)) {
            r.addSearchParam().setName("patient").setType(Enumerations.SearchParamType.REFERENCE);
            r.addSearchParam().setName("practitioner").setType(Enumerations.SearchParamType.REFERENCE);
        }
        if ("Encounter".equals(type)) {
            r.addSearchParam().setName("appointment").setType(Enumerations.SearchParamType.REFERENCE);
            r.addSearchParam().setName("patient").setType(Enumerations.SearchParamType.REFERENCE);
        }
    }
}
