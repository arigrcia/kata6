package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;
import java.util.Optional;

public interface PersonStore extends Closeable {
    Optional<Person> load(int id);
    List<Person> loadAll();
    void add(Person person);
    void add(List<Person> people);

    @Override
    void close();
}
