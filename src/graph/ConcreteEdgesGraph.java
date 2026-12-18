package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Implementation 1 of {@code Graph<String>}: the graph is stored as a set of
 * vertex labels plus a list of edges.
 *
 * <p>Methods marked {@code @Override} without their own Javadoc inherit the
 * spec written in {@link Graph}. In addition to that spec, every method here
 * throws IllegalArgumentException if a label is null, and {@code set} also
 * throws it if the weight is negative.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    // The lab requires exactly these two fields.
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertices are
    //   the labels in `vertices`, and which has, for each e in `edges`, an
    //   edge from e.getSource() to e.getTarget() of weight e.getWeight().
    //
    // Representation invariant:
    //   - vertices and edges are not null and contain no null elements
    //   - the source and target of every edge are in `vertices`
    //   - every edge has weight > 0 (weight 0 means "no edge", so an edge of
    //     weight 0 is never stored)
    //   - no two edges have the same source AND the same target
    //
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - String and Edge are immutable, so sharing them is harmless
    //   - vertices(), sources() and targets() never return the fields
    //     themselves: they return unmodifiable wrappers around new copies

    /**
     * Make a new empty graph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /**
     * Check that the rep invariant is true. Called at the end of every method
     * that creates or changes the rep. Runs only if assertions are enabled (-ea).
     */
    private void checkRep() {
        assert vertices != null : "vertices set is null";
        assert edges != null : "edges list is null";
        assert !vertices.contains(null) : "null vertex label";

        // For each source, the targets already seen: used to find duplicates.
        final Map<String, Set<String>> seen = new HashMap<>();
        for (Edge edge : edges) {
            assert edge != null : "null edge";
            assert vertices.contains(edge.getSource()) : "source not in graph: " + edge;
            assert vertices.contains(edge.getTarget()) : "target not in graph: " + edge;
            assert edge.getWeight() > 0 : "stored edge must have positive weight: " + edge;

            seen.putIfAbsent(edge.getSource(), new HashSet<>());
            // Set.add() returns false if the element was already there
            final boolean isNew = seen.get(edge.getSource()).add(edge.getTarget());
            assert isNew : "duplicate edge: " + edge;
        }
    }

    /**
     * Fail fast on a null label, before anything is modified.
     *
     * @param label the label to check
     * @throws IllegalArgumentException if label is null
     */
    private static void requireLabel(String label) {
        if (label == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
    }

    @Override
    public boolean add(String vertex) {
        requireLabel(vertex);
        // Set.add() already behaves as the spec asks: false for a duplicate
        final boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        // Creating the Edge first validates all three arguments, so an
        // illegal call throws before the graph is changed.
        final Edge newEdge = new Edge(source, target, weight);

        // Step 1: take out the old edge, if any, and remember its weight.
        // Edge is immutable, so "updating" means replacing the Edge object.
        int previousWeight = 0;
        final Iterator<Edge> iterator = edges.iterator();
        while (iterator.hasNext()) {
            final Edge edge = iterator.next();
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                previousWeight = edge.getWeight();
                iterator.remove(); // the safe way to remove while iterating
                break;             // the RI says there is at most one such edge
            }
        }

        // Step 2: store the new edge, unless weight 0 asked for a removal.
        if (weight > 0) {
            vertices.add(source); // no effect if already present
            vertices.add(target);
            edges.add(newEdge);
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        requireLabel(vertex);
        final boolean removed = vertices.remove(vertex);
        if (removed) {
            // An edge cannot exist without both endpoints, so drop every edge
            // that starts or ends at the removed vertex.
            edges.removeIf(edge -> edge.getSource().equals(vertex)
                                || edge.getTarget().equals(vertex));
        }
        checkRep();
        return removed;
    }

    /**
     * {@inheritDoc}
     * The returned set is an unmodifiable snapshot: it cannot be changed, and
     * it does not change when this graph changes later.
     */
    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    /**
     * {@inheritDoc}
     * The returned map is an unmodifiable snapshot. It is empty if target has
     * no incoming edges or is not in this graph.
     */
    @Override
    public Map<String, Integer> sources(String target) {
        requireLabel(target);
        final Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * {@inheritDoc}
     * The returned map is an unmodifiable snapshot. It is empty if source has
     * no outgoing edges or is not in this graph.
     */
    @Override
    public Map<String, Integer> targets(String source) {
        requireLabel(source);
        final Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Human-readable description of this graph. The first line lists the
     * vertices in alphabetical order; each following line holds one edge as
     * "source -> target (weight)", also in alphabetical order. For example:
     *
     * <pre>
     * Vertices: [A, B, C]
     * Edges:
     *   A -> B (5)
     *   B -> C (2)
     * </pre>
     *
     * If there are no edges, the second line is "Edges: none".
     *
     * @return the description above, with lines separated by "\n" and no
     *         newline at the end
     */
    @Override
    public String toString() {
        // Sorted copies make the output predictable, and so testable: HashSet
        // has no fixed iteration order.
        final List<String> labels = new ArrayList<>(vertices);
        Collections.sort(labels);

        final List<String> edgeLines = new ArrayList<>();
        for (Edge edge : edges) {
            edgeLines.add(edge.toString());
        }
        Collections.sort(edgeLines);

        final StringBuilder text = new StringBuilder("Vertices: " + labels + "\nEdges:");
        if (edgeLines.isEmpty()) {
            text.append(" none");
        }
        for (String line : edgeLines) {
            text.append("\n  ").append(line);
        }
        return text.toString();
    }

}

/**
 * An immutable weighted directed edge between two vertices labeled by Strings.
 *
 * <p>The weight may be 0. A graph never stores such an edge, but the lab
 * defines the constructor to accept any non-negative weight.
 *
 * <p>Edge does not override equals(); compare edges with getSource(),
 * getTarget() and getWeight().
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the directed edge that goes from the
    //   vertex labeled `source` to the vertex labeled `target` and has weight
    //   `weight`.
    //
    // Representation invariant:
    //   source != null, target != null, weight >= 0
    //
    // Safety from rep exposure:
    //   All fields are private and final, and their types (String, int) are
    //   immutable, so returning them gives a client no way to change the rep.
    //   There are no mutator methods.

    /**
     * Make a new edge.
     *
     * @param source label of the vertex where the edge starts
     * @param target label of the vertex where the edge ends
     * @param weight weight of the edge
     * @throws IllegalArgumentException if source or target is null, or if
     *         weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must not be negative: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /** Check that the rep invariant is true. */
    private void checkRep() {
        assert source != null : "source is null";
        assert target != null : "target is null";
        assert weight >= 0 : "weight is negative";
    }

    /**
     * @return the label of the source vertex of this edge
     */
    public String getSource() {
        return source;
    }

    /**
     * @return the label of the target vertex of this edge
     */
    public String getTarget() {
        return target;
    }

    /**
     * @return the weight of this edge, always >= 0
     */
    public int getWeight() {
        return weight;
    }

    /**
     * @return this edge in the form "source -> target (weight)",
     *         for example "A -> B (5)"
     */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }

}
