package software.ulpgc.katas;

import software.ulpgc.katas.architecture.ImportPeople;
import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.architecture.PersonStoreException;
import software.ulpgc.katas.infrastructure.MySqlPersonStore;
import software.ulpgc.katas.infrastructure.RandomPersonStore;
import software.ulpgc.katas.infrastructure.SqlitePersonStore;

import java.io.File;
import java.util.List;

public class Main {
    private static final File SQLITE_FILE = new File("people.db");
    private static final String MYSQL_URL = "//localhost:3306/people";
    private static final int PEOPLE_COUNT = 5;                            // NEW

    public static void main(String[] args) {
        try (PersonStore api = new RandomPersonStore(PEOPLE_COUNT);
             PersonStore sqlite = new SqlitePersonStore(SQLITE_FILE)) {
            print("API -> SQLite", new ImportPeople(api, sqlite).execute());
            printById(sqlite, 2);                                         // NEW
            printById(sqlite, 99);                                        // NEW
        } catch (PersonStoreException e) {
            printError(e);
        }

        try (PersonStore sqlite = new SqlitePersonStore(SQLITE_FILE);
             PersonStore mysql = new MySqlPersonStore(MYSQL_URL, "user", "1234")) {
            print("SQLite -> MySQL", new ImportPeople(sqlite, mysql).execute());
        } catch (PersonStoreException e) {
            printError(e);
        }
    }

    private static void print(String title, List<Person> people) {
        System.out.println("=== " + title + " ===");
        people.forEach(System.out::println);
    }

    private static void printById(PersonStore store, int id) {           // NEW
        String result = store.load(id)
                .map(Person::toString)
                .orElse("not found");
        System.out.println("load(" + id + ") -> " + result);
    }

    private static void printError(PersonStoreException e) {
        System.err.println("ERROR: " + e.getMessage());
        if (e.getCause() != null) {
            System.err.println("  Cause: " + e.getCause().getMessage());
        }
    }
}