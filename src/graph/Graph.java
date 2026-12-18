package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 * Vertices have distinct labels of an immutable type {@code L} when compared
 * using {@link Object#equals(Object) equals}.
 * Edges are directed and have a positive weight of type {@code int}.
 *
 * <p>This interface is the required ADT from MIT 6.005 Problem Set 2.
 * It says WHAT a graph does; the two classes that implement it decide HOW.
 * In this lab the label type is always {@code String}.
 *
 * @param <L> type of vertex labels in this graph, must be immutable
 */
public interface Graph<L> {

    /**
     * Create an empty graph.
     *
     * <p>Lab note: Lab 13 covers only {@code Graph<String>}, so this returns a
     * {@code Graph<String>}. (Problem 3 of the MIT problem set, which is not
     * part of this lab, makes this method generic.)
     *
     * @return a new empty weighted directed graph with String labels
     */
    public static Graph<String> empty() {
        // Clients see only the Graph type, so this choice could be swapped for
        // ConcreteVerticesGraph without changing any client code.
        return new ConcreteEdgesGraph();
    }

    /**
     * Add a vertex to this graph.
     *
     * @param vertex label for the new vertex
     * @return true if this graph did not already include a vertex with the
     *         given label; otherwise false (and this graph is not modified)
     */
    public boolean add(L vertex);

    /**
     * Add, change, or remove a weighted directed edge in this graph.
     * If weight is nonzero, add an edge or update the weight of that edge;
     * vertices with the given labels are added to the graph if they do not
     * already exist.
     * If weight is zero, remove the edge if it exists (the graph is not
     * otherwise modified).
     *
     * @param source label of the source vertex
     * @param target label of the target vertex
     * @param weight nonnegative weight of the edge
     * @return the previous weight of the edge, or zero if there was no such
     *         edge
     */
    public int set(L source, L target, int weight);

    /**
     * Remove a vertex from this graph; any edges to or from the vertex are
     * also removed.
     *
     * @param vertex label of the vertex to remove
     * @return true if this graph included a vertex with the given label;
     *         otherwise false (and this graph is not modified)
     */
    public boolean remove(L vertex);

    /**
     * Get all the vertices in this graph.
     *
     * @return the set of labels of vertices in this graph
     */
    public Set<L> vertices();

    /**
     * Get the source vertices with directed edges to a target vertex and the
     * weights of those edges.
     *
     * @param target a label
     * @return a map where the key set is the set of labels of vertices such
     *         that this graph includes an edge from that vertex to target, and
     *         the value for each key is the (nonzero) weight of the edge from
     *         the key to target
     */
    public Map<L, Integer> sources(L target);

    /**
     * Get the target vertices with directed edges from a source vertex and the
     * weights of those edges.
     *
     * @param source a label
     * @return a map where the key set is the set of labels of vertices such
     *         that this graph includes an edge from source to that vertex, and
     *         the value for each key is the (nonzero) weight of the edge from
     *         source to the key
     */
    public Map<L, Integer> targets(L source);

}
