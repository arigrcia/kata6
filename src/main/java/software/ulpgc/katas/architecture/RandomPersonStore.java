package software.ulpgc.katas.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.architecture.PersonStoreException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RandomPersonStore implements PersonStore {
    private static final String API_URL = "https://randomuser.me/api/?nat=es&results=";

    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();
    private final int size;

    public RandomPersonStore(int size) {
        this.size = size;
    }

    @Override
    public Optional<Person> load(int id) {
        List<JsonObject> results = fetch(1);
        return results.isEmpty()
                ? Optional.empty()
                : Optional.of(toPerson(results.getFirst(), id));
    }

    @Override
    public List<Person> loadAll() {
        List<JsonObject> results = fetch(size);
        List<Person> people = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            people.add(toPerson(results.get(i), i + 1));
        }
        return people;
    }

    private List<JsonObject> fetch(int count) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL + count)).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new PersonStoreException("Random user API answered with status " + response.statusCode());
            }
            return gson.fromJson(response.body(), JsonObject.class)
                    .getAsJsonArray("results").asList().stream()
                    .map(JsonElement::getAsJsonObject)
                    .toList();
        } catch (IOException e) {
            throw new PersonStoreException("Cannot connect to random user API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PersonStoreException("Request to random user API was interrupted", e);
        }
    }

    private Person toPerson(JsonObject json, int id) {
        JsonObject name = json.getAsJsonObject("name");
        String fullName = name.get("first").getAsString() + " " + name.get("last").getAsString();
        Instant birthday = Instant.parse(json.getAsJsonObject("dob").get("date").getAsString());
        return new Person(id, fullName, birthday);
    }

    @Override
    public void add(Person person) {
        throw new UnsupportedOperationException("RandomPersonStore is read only");
    }

    @Override
    public void add(List<Person> people) {
        throw new UnsupportedOperationException("RandomPersonStore is read only");
    }

    @Override
    public void close() {
        client.close();
    }
}