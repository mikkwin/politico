package me.user.politico.localChat.business;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.PriorityQueue;
import java.util.function.Predicate;

import me.user.politico.localChat.model.AcousticDirection;
import me.user.politico.localChat.model.AcousticPosition;

/**
 * Goal-directed A* search over acoustically traversable block positions.
 * Every traversable block has the same movement cost: one per six-directional step.
 */
public final class AcousticPathfinder {

    /**
     * Finds the shortest traversable path between two block positions.
     * The Manhattan heuristic is admissible for six-directional, unit-cost movement.
     */
    public OptionalInt findPathDistance(
            AcousticPosition start,
            AcousticPosition target,
            int maxPathDistance,
            List<AcousticDirection> neighbours,
            Predicate<AcousticPosition> traversable
    ) {
        if (start == null || target == null || neighbours == null || traversable == null) {
            throw new IllegalArgumentException("Search arguments cannot be null.");
        }
        if (maxPathDistance < 0) {
            throw new IllegalArgumentException("Maximum path distance cannot be negative.");
        }
        if (start.equals(target)) {
            return OptionalInt.of(0);
        }
        if (manhattanDistance(start, target) > maxPathDistance) {
            return OptionalInt.empty();
        }

        Map<AcousticPosition, Integer> bestDistances = new HashMap<>();
        PriorityQueue<SearchNode> open = new PriorityQueue<>(
                Comparator.comparingInt(SearchNode::estimatedTotalDistance)
                        .thenComparingInt(SearchNode::remainingDistance)
        );

        bestDistances.put(start, 0);
        open.add(new SearchNode(start, 0, manhattanDistance(start, target)));

        while (!open.isEmpty()) {
            SearchNode current = open.remove();
            Integer bestKnownDistance = bestDistances.get(current.position());
            if (bestKnownDistance == null || current.distance() != bestKnownDistance) {
                continue;
            }

            if (current.position().equals(target)) {
                return OptionalInt.of(current.distance());
            }
            if (current.distance() >= maxPathDistance) {
                continue;
            }

            int nextDistance = current.distance() + 1;
            for (AcousticDirection direction : neighbours) {
                AcousticPosition next = current.position().offset(direction);
                if (nextDistance + manhattanDistance(next, target) > maxPathDistance) {
                    continue;
                }

                Integer previousDistance = bestDistances.get(next);
                if (previousDistance != null && previousDistance <= nextDistance) {
                    continue;
                }
                if (!traversable.test(next)) {
                    continue;
                }

                bestDistances.put(next, nextDistance);
                int remainingDistance = manhattanDistance(next, target);
                open.add(new SearchNode(next, nextDistance, nextDistance + remainingDistance));
            }
        }

        return OptionalInt.empty();
    }

    private static int manhattanDistance(AcousticPosition first, AcousticPosition second) {
        return Math.abs(first.x() - second.x())
                + Math.abs(first.y() - second.y())
                + Math.abs(first.z() - second.z());
    }

    private record SearchNode(
            AcousticPosition position,
            int distance,
            int estimatedTotalDistance
    ) {
        private int remainingDistance() {
            return estimatedTotalDistance - distance;
        }
    }
}
