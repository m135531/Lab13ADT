package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph and its Vertex class.
 *
 * <p>Run this class with JUnit: it runs all the tests inherited from
 * GraphInstanceTest against ConcreteVerticesGraph, plus the tests below.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /** Makes the inherited tests use ConcreteVerticesGraph. */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // ==================== ConcreteVerticesGraph ====================

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   vertices: 0, 1, > 1 (added out of alphabetical order)
    //   outgoing edges of a vertex: 0, 1, > 1
    //
    // Testing strategy for behavior this class adds to the Graph spec
    //   returned collections are unmodifiable (for targets(): label in graph
    //   and label not in graph) and do not follow later changes
    //   illegal arguments (null label, negative weight) throw
    //   IllegalArgumentException and leave the graph unchanged

    // toString(): 0 vertices
    @Test
    public void testToStringEmptyGraph() {
        assertEquals("(empty graph)", emptyInstance().toString());
    }

    // toString(): 1 vertex, 0 edges
    @Test
    public void testToStringOneVertex() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals("A -> {}", graph.toString());
    }

    // toString(): > 1 vertex with 0, 1 and > 1 edges, added out of order
    @Test
    public void testToStringSeveralVertices() {
        final Graph<String> graph = emptyInstance();
        graph.set("B", "C", 2);
        graph.set("A", "C", 1);
        graph.set("A", "B", 5);
        assertEquals("A -> {B=5, C=1}\nB -> {C=2}\nC -> {}", graph.toString());
    }

    // vertices(): unmodifiable
    @Test(expected = UnsupportedOperationException.class)
    public void testVerticesUnmodifiable() {
        emptyInstance().vertices().add("X");
    }

    // sources(): unmodifiable
    @Test(expected = UnsupportedOperationException.class)
    public void testSourcesUnmodifiable() {
        emptyInstance().sources("A").put("X", 1);
    }

    // targets(): unmodifiable, label not in graph
    @Test(expected = UnsupportedOperationException.class)
    public void testTargetsOfMissingVertexUnmodifiable() {
        emptyInstance().targets("A").put("X", 1);
    }

    // targets(): unmodifiable, label in graph
    @Test(expected = UnsupportedOperationException.class)
    public void testTargetsOfExistingVertexUnmodifiable() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.targets("A").put("X", 1);
    }

    // vertices(), sources(), targets(): graph changes afterwards
    @Test
    public void testReturnedCollectionsAreSnapshots() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        final Set<String> vertices = graph.vertices();
        final Map<String, Integer> sources = graph.sources("B");
        final Map<String, Integer> targets = graph.targets("A");
        graph.set("A", "B", 5);
        assertEquals("old set must not change", Collections.singleton("A"), vertices);
        assertTrue("old map must not change", sources.isEmpty());
        assertTrue("old map must not change", targets.isEmpty());
    }

    // add(), remove(), sources(), targets(): null label
    @Test
    public void testNullLabelsRejected() {
        final Graph<String> graph = emptyInstance();
        try {
            graph.add(null);
            fail("add(null) should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            graph.remove(null);
            fail("remove(null) should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            graph.sources(null);
            fail("sources(null) should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            graph.targets(null);
            fail("targets(null) should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // set(): null source, null target, negative weight
    @Test
    public void testSetIllegalArgumentsLeaveGraphUnchanged() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        final String before = graph.toString();
        try {
            graph.set(null, "X", 1);
            fail("null source should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            graph.set("X", null, 1);
            fail("null target should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            graph.set("A", "B", -1);
            fail("negative weight should throw");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertEquals("graph must not change", before, graph.toString());
    }

    // ==================== Vertex ====================

    // Testing strategy for Vertex
    //   Vertex(label)
    //     label: legal, null (illegal)
    //   setTarget(target, weight)
    //     edge:   does not exist, exists
    //     weight: < 0 (illegal), 0, > 0
    //     target: another label, the vertex's own label, null (illegal)
    //   getWeightTo(target)
    //     edge:   does not exist, exists
    //   getTargets()
    //     number of edges: 0, 1, > 1
    //     result is unmodifiable and does not follow later changes
    //   toString()
    //     number of edges: 0, > 1 (added out of alphabetical order)

    // Vertex: legal label; getTargets(): 0 edges; getWeightTo(): no edge
    @Test
    public void testNewVertex() {
        final Vertex vertex = new Vertex("A");
        assertEquals("A", vertex.getLabel());
        assertEquals(Collections.emptyMap(), vertex.getTargets());
        assertEquals(0, vertex.getWeightTo("B"));
    }

    // Vertex: null label
    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    // setTarget(): no edge yet, weight > 0; getTargets(): 1 edge
    @Test
    public void testVertexAddTarget() {
        final Vertex vertex = new Vertex("A");
        assertEquals("expected 0: there was no edge", 0, vertex.setTarget("B", 5));
        assertEquals(5, vertex.getWeightTo("B"));
        assertEquals(Collections.singletonMap("B", 5), vertex.getTargets());
    }

    // setTarget(): edge exists, weight > 0
    @Test
    public void testVertexUpdateTarget() {
        final Vertex vertex = new Vertex("A");
        vertex.setTarget("B", 5);
        assertEquals("expected previous weight", 5, vertex.setTarget("B", 8));
        assertEquals(8, vertex.getWeightTo("B"));
    }

    // setTarget(): weight 0, edge exists and does not exist
    @Test
    public void testVertexRemoveTarget() {
        final Vertex vertex = new Vertex("A");
        vertex.setTarget("B", 5);
        assertEquals("expected previous weight", 5, vertex.setTarget("B", 0));
        assertEquals(Collections.emptyMap(), vertex.getTargets());
        assertEquals("removing again has no effect", 0, vertex.setTarget("B", 0));
    }

    // setTarget(): own label; getTargets(): > 1 edge
    @Test
    public void testVertexSeveralTargets() {
        final Vertex vertex = new Vertex("A");
        vertex.setTarget("A", 1);
        vertex.setTarget("B", 2);
        final Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        assertEquals(expected, vertex.getTargets());
    }

    // setTarget(): null target
    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullTarget() {
        new Vertex("A").setTarget(null, 1);
    }

    // setTarget(): negative weight
    @Test(expected = IllegalArgumentException.class)
    public void testVertexNegativeWeight() {
        new Vertex("A").setTarget("B", -1);
    }

    // getTargets(): unmodifiable
    @Test(expected = UnsupportedOperationException.class)
    public void testVertexTargetsUnmodifiable() {
        new Vertex("A").getTargets().put("B", 1);
    }

    // getTargets(): vertex changes afterwards
    @Test
    public void testVertexTargetsIsSnapshot() {
        final Vertex vertex = new Vertex("A");
        final Map<String, Integer> targets = vertex.getTargets();
        vertex.setTarget("B", 1);
        assertTrue("old map must not change", targets.isEmpty());
    }

    // toString(): 0 edges, > 1 edge
    @Test
    public void testVertexToString() {
        final Vertex vertex = new Vertex("A");
        assertEquals("A -> {}", vertex.toString());
        vertex.setTarget("C", 1);
        vertex.setTarget("B", 5);
        assertEquals("A -> {B=5, C=1}", vertex.toString());
    }

}
