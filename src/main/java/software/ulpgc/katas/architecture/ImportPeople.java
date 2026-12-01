package software.ulpgc.katas.architecture;

import java.util.ArrayList;
import java.util.List;

public class ImportPeople {
    private final PersonStore source;
    private final PersonStore target;

    public ImportPeople(PersonStore source, PersonStore target) {
        this.source = source;
        this.target = target;
    }

    public List<Person> execute() {
        List<Person> people = source.loadAll();
        target.add(people);
        return target.loadAll();
    }
}
