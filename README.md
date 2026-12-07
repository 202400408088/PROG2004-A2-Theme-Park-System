# PROG2004 Assessment 2 — Theme Park Management System

Student: Juding Lin (25259052)

A console application that manages the attractions of a theme park: the visitors who queue for
them, the staff who operate and inspect them, the history of who was served, a park-wide
register, a text-file backup, and a concurrent runner that operates several attractions at once.

## How to compile and run

The project uses plain Java with no external libraries. It was developed and tested with JDK 17.
There is no package declaration, so the classes can be compiled from the `src` folder as they are.

From a terminal on macOS, Linux or Git Bash, where the shell expands the wildcard:

```
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

From Windows PowerShell, where the wildcard is passed to `javac` unchanged and must be expanded first:

```
javac -encoding UTF-8 -d out (Get-ChildItem src\*.java)
java -cp out AssignmentTwo
```

From Windows Command Prompt, list the sources explicitly or use a response file:

```
dir /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out AssignmentTwo
```

The program prints eight sections, one for each part of the brief. Part 7 writes and reads
`park-backup.txt` and `park-corrupted.txt` in the working directory, so run it from a folder
where the program is allowed to create files.

## Classes

| Class | Purpose |
| --- | --- |
| `Person` | Abstract parent of every person in the park; owns and protects the identifier, name and age. |
| `Visitor` | A park guest with a ticket type; ordered by age, then identifier. |
| `Staff` | A member of staff with a role; can inspect anything that is `Inspectable`. |
| `Inspectable` | The contract shared by rides and facilities that must pass a safety inspection. |
| `Attraction` | Abstract parent of every attraction; owns the waiting line and the visit history, and defines the cycle template. |
| `Ride` | An attraction that is also `Inspectable` and refuses to run while closed. |
| `Show` | An attraction that performs on schedule even to an empty house. |
| `Toilet` | A facility that is inspected but is not an attraction. |
| `Park` | The register of attractions, keyed by identifier, with park-wide statistics. |
| `ParkBackup` | Saves the park to a text file and rebuilds it, skipping damaged lines. |
| `ParkRunner` | Runs several attractions on a thread pool and keeps one correct park-wide total. |
| `AssignmentTwo` | The scripted demonstration, one section per part of the brief. |

## Design notes

- **Encapsulation.** Every field is private, identifiers and ages are checked in the constructor,
  and getters that return collections return a copy so callers cannot change internal state.
- **Abstraction.** `Person` and `Attraction` hold what every subtype shares and leave the small
  decisions (`getPersonType`, `canRunCycle`, `refusalReason`, `getAttractionType`) to the subtypes.
- **Inheritance.** `Visitor` and `Staff` inherit from `Person`; `Ride` and `Show` inherit from
  `Attraction`. Shared behaviour is written once in the parent.
- **Polymorphism.** A `List<Attraction>` is looped over and each element runs its own version of
  `runCycle`, which calls its own `canRunCycle` and `refusalReason`.
- **Collections.** `LinkedList` as a `Queue` for the first-in-first-out line, `ArrayList` for the
  history and for method results, `HashMap` for the park register, `HashSet` for counting distinct
  visitors.
- **Files.** `BufferedReader` and `BufferedWriter` inside try-with-resources, a comma separated
  format with one record type per line, and a per-line guard so one damaged line does not stop
  the restore.
- **Concurrency.** A fixed thread pool with one task per attraction, and an `AtomicInteger` for the
  shared total so simultaneous updates cannot lose a count.