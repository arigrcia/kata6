package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.architecture.PersonStoreException;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlPersonStore implements PersonStore {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS people (
                id INT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                birthday BIGINT NOT NULL
            )
            """;
    private static final String SELECT_BY_ID = "SELECT id, name, birthday FROM people WHERE id = ?";
    private static final String SELECT_ALL = "SELECT id, name, birthday FROM people ORDER BY id";
    private static final String UPSERT = """
            INSERT INTO people (id, name, birthday) VALUES (?, ?, ?) AS new
            ON DUPLICATE KEY UPDATE name = new.name, birthday = new.birthday
            """;

    private final Connection connection;

    public MySqlPersonStore(String url, String user, String password) {
        try {
            this.connection = DriverManager.getConnection("jdbc:mysql:" + url, user, password);
            createTable();
        } catch (SQLException e) {
            throw new PersonStoreException("Cannot connect to MySQL at " + url, e);
        }
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Person> load(int id) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(personFrom(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersonStoreException("Cannot load person " + id + " from MySQL", e);
        }
    }

    @Override
    public List<Person> loadAll() {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            List<Person> people = new ArrayList<>();
            while (resultSet.next()) {
                people.add(personFrom(resultSet));
            }
            return people;
        } catch (SQLException e) {
            throw new PersonStoreException("Cannot load people from MySQL", e);
        }
    }

    @Override
    public void add(Person person) {
        add(List.of(person));
    }

    @Override
    public void add(List<Person> people) {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            for (Person person : people) {
                statement.setInt(1, person.id());
                statement.setString(2, person.name());
                statement.setLong(3, person.birthday().getEpochSecond());
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersonStoreException("Cannot save people into MySQL", e);
        }
    }

    private Person personFrom(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                Instant.ofEpochSecond(resultSet.getLong("birthday")));
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new PersonStoreException("Cannot close MySQL connection", e);
        }
    }
}