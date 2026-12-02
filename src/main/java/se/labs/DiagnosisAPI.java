package se.labs;

import io.quarkus.logging.Log;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.datafaker.Faker;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.LocalDate;
import java.time.Period;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Random;

@Path("/diagnosis")
public class DiagnosisAPI {

    @ConfigProperty(name = "diagnosis.count")
    Integer createCount;

    @POST
    public Response createDiagnosis() {
        var faker = new Faker();
        var random = new Random();
        Log.info("Creating " + createCount + " mock entries");
        for (int i = 0; i < createCount; i++) {
            var diagnosis = new Diagnosis();
            diagnosis.firstName = faker.name().firstName();
            diagnosis.lastName = faker.name().lastName();
            diagnosis.dateOfBirth = faker.timeAndDate().birthday(1, 110);
            diagnosis.diseaseHistory = faker.collection(() -> faker.disease().anyDisease()).len(random.nextInt(3)).generate();
            diagnosis.activeMedications = faker.collection(() -> faker.medication().drugName()).len(random.nextInt(6)).generate();
            diagnosis.lastProvider = faker.careProvider().hospitalName();
            diagnosis.bloodType = faker.bloodtype().bloodGroup();

            diagnosis.persist();
        }

        return Response.status(Response.Status.CREATED).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Diagnosis> getAll() {
        return Diagnosis.listAll();
    }

    @DELETE
    public Response deleteAll() {
        Diagnosis.deleteAll();
        return Response.ok().build();
    }

    @GET
    @Path("/age-stats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAgeStats() {
        List<Diagnosis> diagnoses = Diagnosis.listAll();

        if (diagnoses.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No patients found")
                    .build();
        }

        var today = LocalDate.now();

        IntSummaryStatistics ageStatistics = diagnoses.stream()
                .mapToInt(d -> Period.between(d.dateOfBirth, today).getYears())
                .summaryStatistics();

        var stats = new AgeStats(
                ageStatistics.getAverage(),
                ageStatistics.getMin(),
                ageStatistics.getMax()
        );

        return Response.ok(stats).build();
    }

}
