package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for the static method of Graph: {@code Graph.empty()}.
 *
 * <p>A static method has only one implementation, so these tests run once.
 * Instance methods are tested in GraphInstanceTest.
 */
public class GraphStaticTest {

    // Testing strategy
    //   empty()
    //     no inputs, only output is an empty graph
    //     observe the result with vertices()
    //     call it twice: the two graphs must be independent objects

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }

    @Test
    public void testEmptyReturnsIndependentGraphs() {
        final Graph<String> first = Graph.empty();
        final Graph<String> second = Graph.empty();
        assertNotSame("expected a new graph each time", first, second);

        first.add("A");
        assertTrue("changing one graph must not affect the other",
                second.vertices().isEmpty());
    }

}
