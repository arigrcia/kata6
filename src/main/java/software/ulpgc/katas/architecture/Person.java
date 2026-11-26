package software.ulpgc.katas.architecture;

import java.time.Instant;

public record Person(int id, String name, Instant birthday) {
}