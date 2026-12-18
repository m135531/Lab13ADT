package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph and its Edge class.
 *
 * <p>Run this class with JUnit: it runs all the tests inherited from
 * GraphInstanceTest against ConcreteEdgesGraph, plus the tests below.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /** Makes the inherited tests use ConcreteEdgesGraph. */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // ==================== ConcreteEdgesGraph ====================

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   vertices: 0, 1, > 1 (added out of alphabetical order)
    //   edges:    0, 1, > 1 (added out of alphabetical order)
    //
    // Testing strategy for behavior this class adds to the Graph spec
    //   returned collections are unmodifiable and do not follow later changes
    //   illegal arguments (null label, negative weight) throw
    //   IllegalArgumentException and leave the graph unchanged

    // toString(): 0 vertices, 0 edges
    @Test
    public void testToStringEmptyGraph() {
        assertEquals("Vertices: []\nEdges: none", emptyInstance().toString());
    }

    // toString(): 1 vertex, 0 edges
    @Test
    public void testToStringOneVertex() {
        final Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals("Vertices: [A]\nEdges: none", graph.toString());
    }

    // toString(): > 1 vertex, 1 edge
    @Test
    public void testToStringOneEdge() {
        final Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertEquals("Vertices: [A, B]\nEdges:\n  A -> B (5)", graph.toString());
    }

    // toString(): > 1 vertex, > 1 edge, added out of order
    @Test
    public void testToStringSeveralEdges() {
        final Graph<String> graph = emptyInstance();
        graph.set("B", "C", 2);
        graph.set("A", "B", 5);
        graph.add("D");
        assertEquals("Vertices: [A, B, C, D]\nEdges:\n  A -> B (5)\n  B -> C (2)",
                graph.toString());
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

    // targets(): unmodifiable
    @Test(expected = UnsupportedOperationException.class)
    public void testTargetsUnmodifiable() {
        emptyInstance().targets("A").put("X", 1);
    }

    // vertices(), sources(), targets(): graph changes afterwards
    @Test
    public void testReturnedCollectionsAreSnapshots() {
        final Graph<String> graph = emptyInstance();
        final Set<String> vertices = graph.vertices();
        final Map<String, Integer> sources = graph.sources("B");
        final Map<String, Integer> targets = graph.targets("A");
        graph.set("A", "B", 5);
        assertTrue("old set must not change", vertices.isEmpty());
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

    // ==================== Edge ====================

    // Testing strategy for Edge
    //   Edge(source, target, weight)
    //     source, target: different, the same; null (illegal)
    //     weight: < 0 (illegal), 0, 1, > 1, Integer.MAX_VALUE
    //   getSource(), getTarget(), getWeight()
    //     checked on every legal edge that is created
    //   toString()
    //     weight: 0, > 0; labels: one letter, containing a space

    // Edge: different labels, weight > 1
    @Test
    public void testEdgeObservers() {
        final Edge edge = new Edge("A", "B", 5);
        assertEquals("A", edge.getSource());
        assertEquals("B", edge.getTarget());
        assertEquals(5, edge.getWeight());
    }

    // Edge: same labels, weight 1
    @Test
    public void testEdgeSelfLoop() {
        final Edge edge = new Edge("A", "A", 1);
        assertEquals("A", edge.getSource());
        assertEquals("A", edge.getTarget());
        assertEquals(1, edge.getWeight());
    }

    // Edge: weight 0 and Integer.MAX_VALUE, the two ends of the legal range
    @Test
    public void testEdgeBoundaryWeights() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
        assertEquals(Integer.MAX_VALUE, new Edge("A", "B", Integer.MAX_VALUE).getWeight());
    }

    // Edge: null source
    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    // Edge: null target
    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    // Edge: negative weight
    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }

    // Edge.toString(): the exact format given in the lab handout
    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (5)", new Edge("A", "B", 5).toString());
        assertEquals("New York -> Boston (0)", new Edge("New York", "Boston", 0).toString());
    }

}
