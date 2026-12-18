package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for the instance methods of {@code Graph<String>}.
 *
 * <p>This class is ABSTRACT, so it cannot be run by itself. The subclasses
 * ConcreteEdgesGraphTest and ConcreteVerticesGraphTest inherit every test here,
 * so the same tests check both implementations.
 *
 * <p>The tests use only what the Graph spec promises. Anything specific to one
 * implementation (toString format, Edge, Vertex, illegal arguments) is tested
 * in the subclasses.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    //   Each method's inputs are partitioned as below. Every part is covered by
    //   at least one test. Results are checked with the return value AND with
    //   the observers vertices(), sources() and targets().
    //
    //   add(vertex)
    //     graph:   empty, not empty
    //     vertex:  not in graph, already in graph (duplicate),
    //              already in graph and has edges; empty string "";
    //              labels that differ only in case
    //
    //   set(source, target, weight)
    //     edge:    does not exist, already exists
    //     weight:  0, 1, > 1, Integer.MAX_VALUE
    //     source:  in graph, not in graph
    //     target:  in graph, not in graph
    //     source and target: different, the same (self-loop)
    //     opposite edge (target to source): exists, does not exist
    //     edge to remove: first one added, last one added
    //
    //   remove(vertex)
    //     vertex:  not in graph, in graph
    //     edges at vertex: none, incoming, outgoing, both, self-loop
    //     other edges in graph: none, some (they must survive)
    //     afterwards: the vertex can be added again and has no edges
    //
    //   vertices()
    //     number of vertices: 0, 1, > 1
    //     vertex was created by: add, set
    //
    //   sources(target), targets(source)
    //     label:   not in graph, in graph
    //     number of edges in the result: 0, 1, > 1
    //     self-loop included
    //
    //   vertices(), sources(), targets(): safety from rep exposure
    //     client tries to change the returned collection
    //     graph changes after the collection was returned

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    // ---------- helpers ----------

    /** @return a set containing the given labels */
    private static Set<String> setOf(String... labels) {
        return new HashSet<>(Arrays.asList(labels));
    }

    /** @return a map with the single entry label1 -> weight1 */
    private static Map<String, Integer> mapOf(String label1, int weight1) {
        final Map<String, Integer> map = new HashMap<>();
        map.put(label1, weight1);
        return map;
    }

    /** @return a map with the entries label1 -> weight1 and label2 -> weight2 */
    private static Map<String, Integer> mapOf(String label1, int weight1,
                                              String label2, int weight2) {
        final Map<String, Integer> map = mapOf(label1, weight1);
        map.put(label2, weight2);
        return map;
    }

    /** An expected result of sources() or targets() when there are no edges. */
    private static final Map<String, Integer> NO_EDGES = Collections.emptyMap();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ---------- creating a new graph ----------

    // vertices(): 0 vertices
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // sources(), targets(): label not in graph, graph empty
    @Test
    public void testInitialGraphHasNoEdges() {
        final Graph<String> graph = emptyInstance();
        assertEquals("expected no sources", NO_EDGES, graph.sources("A"));
        assertEquals("expected no targets", NO_EDGES, graph.targets("A"));
        assertTrue("observers must not add the label", graph.vertices().isEmpty());
    }

    // ---------- add() ----------

    // add(): empty graph, new vertex; vertices(): 1 vertex
    @Test
    public void testAddToEmptyGraph() {
        final Graph<String> graph = emptyInstance();
        assertTrue("expected true for a new vertex", graph.add("A"));
        assertEquals("expected only the new vertex", setOf("A"), graph.vertices());
    }

    // add(): non-empty graph, new vertex; vertices(): > 1 vertex
    @Test
    public void testAddSeveralVertices() {
        final Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));
        assertEquals("expected all vertices", setOf("A", "B", "C"), graph.vertices());
        assertEquals("a new vertex has no edges", NO_EDGES, graph.sources("B"));
        assertEquals("a new vertex has no edges", NO_EDGES, graph.targets("B"));
    }

    // add(): duplicate vertex
    @Test
    public void testAddDuplicateVertex() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        // new String(...) makes a different object with equal contents, which
        // catches an implementation that compares labels with == by mistake
        assertFalse("expected false for a duplicate", graph.add(new String("A")));
        assertEquals("expected graph unchanged", setOf("A"), graph.vertices());
    }

    // add(): duplicate vertex that has edges
    @Test
    public void testAddDuplicateVertexKeepsEdges() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertFalse(graph.add("A"));
        assertFalse(graph.add("B"));
        assertEquals("expected edge unchanged", mapOf("B", 5), graph.targets("A"));
    }

    // add(): empty string; labels that differ only in case
    @Test
    public void testAddUnusualLabels() {
        final Graph<String> graph = emptyInstance();
        assertTrue("the empty string is a legal label", graph.add(""));
        assertTrue(graph.add("a"));
        assertTrue("labels are case-sensitive", graph.add("A"));
        assertEquals(setOf("", "a", "A"), graph.vertices());
    }

    // ---------- set(): adding edges ----------

    // set(): no edge yet, weight > 1, both vertices in graph
    @Test
    public void testSetNewEdgeBetweenExistingVertices() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertEquals("expected 0: there was no edge before", 0, graph.set("A", "B", 5));
        assertEquals("expected edge A -> B", mapOf("B", 5), graph.targets("A"));
        assertEquals("expected edge A -> B", mapOf("A", 5), graph.sources("B"));
        assertEquals("expected no new vertices", setOf("A", "B"), graph.vertices());
    }

    // set(): weight 1, neither vertex in graph; vertices(): created by set
    @Test
    public void testSetAddsBothMissingVertices() {
        final Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 1));
        assertEquals("expected both vertices added", setOf("A", "B"), graph.vertices());
        assertEquals(mapOf("B", 1), graph.targets("A"));
    }

    // set(): only the source is missing
    @Test
    public void testSetAddsMissingSource() {
        final Graph<String> graph = emptyInstance();
        graph.add("B");
        assertEquals(0, graph.set("A", "B", 2));
        assertEquals(setOf("A", "B"), graph.vertices());
        assertEquals(mapOf("A", 2), graph.sources("B"));
    }

    // set(): only the target is missing
    @Test
    public void testSetAddsMissingTarget() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals(0, graph.set("A", "B", 2));
        assertEquals(setOf("A", "B"), graph.vertices());
        assertEquals(mapOf("B", 2), graph.targets("A"));
    }

    // set(): edges are directed, opposite edge does not exist
    @Test
    public void testSetEdgeIsDirected() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertEquals("expected no edge B -> A", NO_EDGES, graph.targets("B"));
        assertEquals("expected no edge B -> A", NO_EDGES, graph.sources("A"));
    }

    // set(): opposite edge exists
    @Test
    public void testSetOppositeEdgesAreIndependent() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertEquals("B -> A is a different edge", 0, graph.set("B", "A", 7));
        assertEquals(mapOf("B", 5), graph.targets("A"));
        assertEquals(mapOf("A", 7), graph.targets("B"));
    }

    // set(): source equals target; sources(), targets(): self-loop
    @Test
    public void testSetSelfLoop() {
        final Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 3));
        assertEquals("expected one vertex", setOf("A"), graph.vertices());
        assertEquals(mapOf("A", 3), graph.sources("A"));
        assertEquals(mapOf("A", 3), graph.targets("A"));
    }

    // ---------- set(): updating edges ----------

    // set(): edge exists, new weight > 1
    @Test
    public void testSetUpdatesWeight() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        // Equal but not identical labels, again to catch == comparisons
        assertEquals("expected the previous weight", 5,
                graph.set(new String("A"), new String("B"), 9));
        assertEquals("expected new weight", mapOf("B", 9), graph.targets("A"));
        assertEquals("expected new weight", mapOf("A", 9), graph.sources("B"));
    }

    // set(): edge exists, weight Integer.MAX_VALUE
    @Test
    public void testSetMaximumWeight() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        assertEquals(1, graph.set("A", "B", Integer.MAX_VALUE));
        assertEquals(mapOf("B", Integer.MAX_VALUE), graph.targets("A"));
    }

    // set(): updating one edge leaves the others alone
    @Test
    public void testSetUpdateKeepsOtherEdges() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("A", "C", 2);
        assertEquals(1, graph.set("A", "B", 10));
        assertEquals(mapOf("B", 10, "C", 2), graph.targets("A"));
    }

    // ---------- set(): deleting edges ----------

    // set(): edge exists, weight 0
    @Test
    public void testSetZeroRemovesEdge() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertEquals("expected the previous weight", 5, graph.set("A", "B", 0));
        assertEquals("expected edge removed", NO_EDGES, graph.targets("A"));
        assertEquals("expected edge removed", NO_EDGES, graph.sources("B"));
        assertEquals("expected vertices kept", setOf("A", "B"), graph.vertices());
        assertEquals("edge is really gone", 0, graph.set("A", "B", 4));
    }

    // set(): weight 0, edge to remove is the first added, then the last added
    @Test
    public void testSetZeroKeepsOtherEdges() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("A", "C", 2);
        graph.set("B", "C", 3);
        assertEquals(1, graph.set("A", "B", 0));
        assertEquals(mapOf("C", 2), graph.targets("A"));
        assertEquals(mapOf("A", 2, "B", 3), graph.sources("C"));
        assertEquals(3, graph.set("B", "C", 0));
        assertEquals(mapOf("A", 2), graph.sources("C"));
    }

    // set(): no such edge, weight 0, both vertices in graph
    @Test
    public void testSetZeroWhenNoEdge() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals(NO_EDGES, graph.targets("A"));
        assertEquals(setOf("A", "B"), graph.vertices());
    }

    // set(): no such edge, weight 0, one or both vertices missing
    @Test
    public void testSetZeroDoesNotAddVertices() {
        final Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals("weight 0 must not add vertices",
                Collections.emptySet(), graph.vertices());
        graph.add("A");
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals(0, graph.set("B", "A", 0));
        assertEquals("weight 0 must not add vertices", setOf("A"), graph.vertices());
    }

    // ---------- remove() ----------

    // remove(): vertex not in graph
    @Test
    public void testRemoveMissingVertex() {
        final Graph<String> graph = emptyInstance();
        assertFalse("expected false on an empty graph", graph.remove("A"));
        graph.set("A", "B", 5);
        assertFalse("expected false for a missing vertex", graph.remove("C"));
        assertEquals("expected graph unchanged", setOf("A", "B"), graph.vertices());
        assertEquals("expected graph unchanged", mapOf("B", 5), graph.targets("A"));
    }

    // remove(): vertex with no edges, no other edges
    @Test
    public void testRemoveVertexWithoutEdges() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertTrue("expected true: vertex existed", graph.remove(new String("A")));
        assertEquals(setOf("B"), graph.vertices());
        assertFalse("expected false the second time", graph.remove("A"));
    }

    // remove(): vertex with only an outgoing edge
    @Test
    public void testRemoveVertexWithOutgoingEdge() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertTrue(graph.remove("A"));
        assertEquals(setOf("B"), graph.vertices());
        assertEquals("expected edge removed", NO_EDGES, graph.sources("B"));
    }

    // remove(): vertex with only an incoming edge
    @Test
    public void testRemoveVertexWithIncomingEdge() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertTrue(graph.remove("B"));
        assertEquals(setOf("A"), graph.vertices());
        assertEquals("expected edge removed", NO_EDGES, graph.targets("A"));
    }

    // remove(): incoming edges, outgoing edges and a self-loop; other edges survive
    @Test
    public void testRemoveVertexKeepsUnrelatedEdges() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1); // into B
        graph.set("C", "B", 2); // into B
        graph.set("B", "B", 3); // self-loop
        graph.set("B", "C", 4); // out of B
        graph.set("A", "C", 5); // does not touch B, so it must survive
        assertTrue(graph.remove("B"));
        assertEquals(setOf("A", "C"), graph.vertices());
        assertEquals(mapOf("C", 5), graph.targets("A"));
        assertEquals(mapOf("A", 5), graph.sources("C"));
        assertEquals(NO_EDGES, graph.targets("C"));
        assertEquals(NO_EDGES, graph.sources("B"));
        assertEquals(NO_EDGES, graph.targets("B"));
    }

    // remove(): add the same vertex again afterwards
    @Test
    public void testRemoveThenAddAgainHasNoOldEdges() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        graph.set("B", "A", 6);
        graph.remove("A");
        assertTrue("expected true: A was removed", graph.add("A"));
        assertEquals("old edges must not return", NO_EDGES, graph.targets("A"));
        assertEquals("old edges must not return", NO_EDGES, graph.sources("A"));
    }

    // ---------- sources() and targets() ----------

    // sources(): label in graph, > 1 edge; also 0 edges
    @Test
    public void testSourcesSeveral() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "C", 1);
        graph.set("B", "C", 2);
        graph.set("C", "D", 3); // out of C, so not one of its sources
        assertEquals(mapOf("A", 1, "B", 2), graph.sources("C"));
        assertEquals("nothing points to A", NO_EDGES, graph.sources("A"));
    }

    // targets(): label in graph, > 1 edge; also 0 edges
    @Test
    public void testTargetsSeveral() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("A", "C", 2);
        graph.set("D", "A", 3); // into A, so not one of its targets
        assertEquals(mapOf("B", 1, "C", 2), graph.targets("A"));
        assertEquals("B points to nothing", NO_EDGES, graph.targets("B"));
    }

    // sources(), targets(): label not in a non-empty graph
    @Test
    public void testSourcesAndTargetsOfMissingVertex() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        assertEquals(NO_EDGES, graph.sources("Z"));
        assertEquals(NO_EDGES, graph.targets("Z"));
        assertEquals("observers must not add the label", setOf("A", "B"), graph.vertices());
    }

    // ---------- safety from rep exposure ----------

    // The Graph spec does not say whether a returned collection can be
    // modified, so these tests accept an UnsupportedOperationException. What
    // matters is that the graph itself never changes.

    @Test
    public void testChangingReturnedVerticesDoesNotChangeGraph() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        try {
            graph.vertices().add("X");
        } catch (UnsupportedOperationException e) {
            // allowed: the returned set is unmodifiable
        }
        assertEquals("graph must not change", setOf("A"), graph.vertices());
    }

    @Test
    public void testChangingReturnedMapsDoesNotChangeGraph() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        try {
            graph.sources("B").put("X", 1);
        } catch (UnsupportedOperationException e) {
            // allowed: the returned map is unmodifiable
        }
        try {
            graph.targets("A").put("X", 1);
        } catch (UnsupportedOperationException e) {
            // allowed: the returned map is unmodifiable
        }
        assertEquals("graph must not change", mapOf("A", 5), graph.sources("B"));
        assertEquals("graph must not change", mapOf("B", 5), graph.targets("A"));
    }

}
