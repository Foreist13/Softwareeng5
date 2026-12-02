package se.labs;

import io.quarkus.mongodb.panache.PanacheMongoEntity;
import io.quarkus.mongodb.panache.common.MongoEntity;

import java.time.LocalDate;
import java.util.List;

@MongoEntity(database = "diagnosis")
public class Diagnosis extends PanacheMongoEntity {
    public String firstName;
    public String lastName;
    public LocalDate dateOfBirth;
    public List<String> diseaseHistory;
    public List<String> activeMedications;
    public String lastProvider;
    public String bloodType;

}