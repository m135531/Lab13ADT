package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Implementation 2 of {@code Graph<String>}: the graph is stored as a list of
 * Vertex objects, and each Vertex remembers its own outgoing edges.
 *
 * <p>This class deliberately shares no code with {@link ConcreteEdgesGraph};
 * the problem set requires the two implementations to be independent.
 *
 * <p>Methods marked {@code @Override} without their own Javadoc inherit the
 * spec written in {@link Graph}. In addition to that spec, every method here
 * throws IllegalArgumentException if a label is null, and {@code set} also
 * throws it if the weight is negative.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    // The lab requires exactly this one field.
    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph that has one vertex labeled
    //   v.getLabel() for each v in `vertices`, and an edge of weight w from
    //   v.getLabel() to t for each entry (t -> w) in v.getTargets().
    //
    // Representation invariant:
    //   - vertices is not null and contains no null elements
    //   - no two Vertex objects have the same label
    //   - every edge target is the label of some Vertex in `vertices`
    //   (Vertex's own rep invariant guarantees that weights are > 0)
    //
    // Safety from rep exposure:
    //   - the field is private and final
    //   - Vertex is MUTABLE, so a Vertex object is never given to a client or
    //     accepted from one; only Strings and ints cross the interface
    //   - vertices(), sources() and targets() return unmodifiable collections
    //     that are separate from the rep

    /**
     * Make a new empty graph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Check that the rep invariant is true. Called at the end of every method
     * that creates or changes the rep. Runs only if assertions are enabled (-ea).
     */
    private void checkRep() {
        assert vertices != null : "vertices list is null";

        // First pass: collect the labels, making sure each appears once.
        final Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            assert vertex != null : "null vertex";
            final boolean isNew = labels.add(vertex.getLabel());
            assert isNew : "duplicate vertex: " + vertex.getLabel();
        }
        // Second pass: every edge must lead to a vertex that exists.
        for (Vertex vertex : vertices) {
            assert labels.containsAll(vertex.getTargets().keySet())
                : "edge to a missing vertex: " + vertex;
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

    /**
     * Look up a vertex by its label.
     *
     * @param label the label to look for
     * @return the Vertex in the rep with that label, or null if there is none
     */
    private Vertex find(String label) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(label)) {
                return vertex;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        requireLabel(vertex);
        if (find(vertex) != null) {
            return false; // duplicate label: leave the graph unchanged
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        // Validate everything first, so an illegal call changes nothing.
        requireLabel(source);
        requireLabel(target);
        if (weight < 0) {
            throw new IllegalArgumentException("weight must not be negative: " + weight);
        }

        if (weight > 0) {
            // Adding or updating an edge creates any missing endpoint.
            add(source);
            add(target);
        }

        // The source can be missing only when weight is 0, and then there is
        // no edge to remove.
        final Vertex sourceVertex = find(source);
        final int previousWeight =
                (sourceVertex == null) ? 0 : sourceVertex.setTarget(target, weight);
        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        requireLabel(vertex);
        final Vertex toRemove = find(vertex);
        if (toRemove == null) {
            return false;
        }
        // Outgoing edges are stored inside the Vertex, so they go with it.
        vertices.remove(toRemove);
        // Incoming edges are stored in the OTHER vertices: remove them there.
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
        }
        checkRep();
        return true;
    }

    /**
     * {@inheritDoc}
     * The returned set is an unmodifiable snapshot: it cannot be changed, and
     * it does not change when this graph changes later.
     */
    @Override
    public Set<String> vertices() {
        final Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            labels.add(vertex.getLabel());
        }
        return Collections.unmodifiableSet(labels);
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
        // Each vertex knows only its outgoing edges, so ask every vertex
        // whether it has an edge to target.
        for (Vertex vertex : vertices) {
            final int weight = vertex.getWeightTo(target);
            if (weight > 0) {
                result.put(vertex.getLabel(), weight);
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
        final Vertex vertex = find(source);
        if (vertex == null) {
            return Collections.emptyMap(); // this map is also unmodifiable
        }
        return vertex.getTargets(); // already an unmodifiable copy
    }

    /**
     * Human-readable description of this graph: one line per vertex, in
     * alphabetical order, showing the vertex label and then its outgoing edges
     * as "{target=weight, ...}", also in alphabetical order. For example:
     *
     * <pre>
     * A -> {B=5, C=1}
     * B -> {C=2}
     * C -> {}
     * </pre>
     *
     * A graph with no vertices is described as "(empty graph)".
     *
     * @return the description above, with lines separated by "\n" and no
     *         newline at the end
     */
    @Override
    public String toString() {
        if (vertices.isEmpty()) {
            return "(empty graph)";
        }
        // TreeMap keeps its keys sorted, so the output is predictable.
        final Map<String, String> lines = new TreeMap<>();
        for (Vertex vertex : vertices) {
            lines.put(vertex.getLabel(), vertex.toString());
        }
        return String.join("\n", lines.values());
    }

}

/**
 * A mutable vertex of a weighted directed graph: it has a String label that
 * never changes, and a set of outgoing edges that can be added, updated and
 * removed. There is at most one edge to each target label.
 *
 * <p>Vertex does not override equals(); compare vertices with getLabel() and
 * getTargets().
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = the vertex named `label` that has, for each entry
    //   (t -> w) in `targets`, an outgoing edge of weight w to the vertex
    //   named t.
    //
    // Representation invariant:
    //   - label and targets are not null
    //   - targets has no null keys, and every value in it is non-null and > 0
    //
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - label is an immutable String
    //   - targets is a mutable map, so getTargets() returns an unmodifiable
    //     copy and the map itself never leaves this class

    /**
     * Make a new vertex with no outgoing edges.
     *
     * @param label name of the vertex
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        this.label = label;
        checkRep();
    }

    /** Check that the rep invariant is true. */
    private void checkRep() {
        assert label != null : "label is null";
        assert targets != null : "targets map is null";
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null : "null target label";
            assert entry.getValue() != null && entry.getValue() > 0
                : "weight must be positive: " + entry;
        }
    }

    /**
     * @return the label of this vertex
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return an unmodifiable snapshot of the outgoing edges of this vertex,
     *         as a map from target label to (positive) edge weight
     */
    public Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(new HashMap<>(targets));
    }

    /**
     * Get the weight of one outgoing edge.
     *
     * @param target label of the vertex the edge leads to
     * @return the weight of the edge from this vertex to target, or 0 if
     *         there is no such edge
     */
    public int getWeightTo(String target) {
        return targets.getOrDefault(target, 0);
    }

    /**
     * Add, update or remove one outgoing edge. A positive weight adds the edge
     * or replaces its weight; weight 0 removes the edge if it exists.
     * This is the only mutator of Vertex.
     *
     * @param target label of the vertex the edge leads to
     * @param weight the new weight
     * @return the previous weight of the edge, or 0 if there was no such edge
     * @throws IllegalArgumentException if target is null or weight is negative
     */
    public int setTarget(String target, int weight) {
        if (target == null) {
            throw new IllegalArgumentException("target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must not be negative: " + weight);
        }
        final int previousWeight = getWeightTo(target);
        if (weight == 0) {
            targets.remove(target);
        } else {
            targets.put(target, weight);
        }
        checkRep();
        return previousWeight;
    }

    /**
     * @return this vertex in the form "label -> {target=weight, ...}" with the
     *         targets in alphabetical order, for example "A -> {B=5, C=1}"
     */
    @Override
    public String toString() {
        return label + " -> " + new TreeMap<>(targets); // TreeMap sorts by key
    }

}
