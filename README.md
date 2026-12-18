# SE-314 Lab 13: Abstract Data Type (`Graph<String>`)

Git link: PASTE_YOUR_GITHUB_LINK_HERE

A mutable weighted directed graph with String labels, specified by one interface
and implemented twice. Based on Problems 1 and 2 of
[MIT 6.005 Problem Set 2](https://ocw.mit.edu/ans7870/6/6.005/s16/psets/ps2/).

| File | Purpose |
|---|---|
| `src/graph/Graph.java` | The ADT interface (specification) |
| `src/graph/ConcreteEdgesGraph.java` | Implementation 1: set of labels + list of immutable `Edge` objects |
| `src/graph/ConcreteVerticesGraph.java` | Implementation 2: list of mutable `Vertex` objects |
| `test/graph/GraphStaticTest.java` | Tests for `Graph.empty()` |
| `test/graph/GraphInstanceTest.java` | Task 1: strategy and tests for all instance methods (abstract) |
| `test/graph/ConcreteEdgesGraphTest.java` | Runs the Task 1 tests on implementation 1, plus `toString` and `Edge` tests |
| `test/graph/ConcreteVerticesGraphTest.java` | Runs the Task 1 tests on implementation 2, plus `toString` and `Vertex` tests |

## Run in Eclipse

1. File > Import > General > Existing Projects into Workspace, and select this folder.
2. Right-click the `test` folder > Run As > JUnit Test.

Needs Java 8 or later and JUnit 4 (included with Eclipse). Assertions must be on
(`-ea`), because `checkRep()` uses `assert`.
