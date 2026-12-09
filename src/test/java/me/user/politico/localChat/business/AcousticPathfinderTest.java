package me.user.politico.localChat.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

import me.user.politico.localChat.model.AcousticDirection;
import me.user.politico.localChat.model.AcousticPosition;
import org.junit.jupiter.api.Test;

class AcousticPathfinderTest {
    private static final List<AcousticDirection> SIX_DIRECTIONS = List.of(AcousticDirection.values());
    private final AcousticPathfinder pathfinder = new AcousticPathfinder();

    @Test
    void returnsZeroWhenSenderAndReceiverShareABlockPosition() {
        AcousticPosition samePosition = new AcousticPosition(0, 64, 0);

        OptionalInt distance = pathfinder.findPathDistance(
                samePosition, samePosition, 24, SIX_DIRECTIONS, ignored -> false
        );

        assertTrue(distance.isPresent());
        assertEquals(0, distance.getAsInt());
    }

    @Test
    void findsTheShortestPathThroughTraversablePositions() {
        AcousticPosition start = new AcousticPosition(0, 64, 0);
        AcousticPosition receiver = new AcousticPosition(2, 64, 0);
        Set<AcousticPosition> openPositions = Set.of(
                start,
                new AcousticPosition(1, 64, 0),
                new AcousticPosition(2, 64, 0),
                new AcousticPosition(0, 64, 1),
                new AcousticPosition(1, 64, 1),
                new AcousticPosition(2, 64, 1)
        );

        OptionalInt distance = pathfinder.findPathDistance(
                start, receiver, 6, SIX_DIRECTIONS, openPositions::contains
        );

        assertTrue(distance.isPresent());
        assertEquals(2, distance.getAsInt());
    }

    @Test
    void findsAnOpenRouteAroundACornerAndReturnsItsActualLength() {
        AcousticPosition start = new AcousticPosition(0, 64, 0);
        AcousticPosition receiver = new AcousticPosition(2, 64, 0);
        Set<AcousticPosition> corridorAroundCorner = Set.of(
                start,
                new AcousticPosition(0, 64, 1),
                new AcousticPosition(1, 64, 1),
                new AcousticPosition(2, 64, 1),
                receiver
        );

        OptionalInt distance = pathfinder.findPathDistance(
                start, receiver, 4, SIX_DIRECTIONS, corridorAroundCorner::contains
        );

        assertTrue(distance.isPresent());
        assertEquals(4, distance.getAsInt());
    }

    @Test
    void doesNotFindAPathLongerThanTheConfiguredMaximum() {
        AcousticPosition start = new AcousticPosition(0, 64, 0);
        AcousticPosition receiver = new AcousticPosition(3, 64, 0);
        Set<AcousticPosition> openCorridor = Set.of(
                start,
                new AcousticPosition(1, 64, 0),
                new AcousticPosition(2, 64, 0),
                receiver
        );

        OptionalInt distance = pathfinder.findPathDistance(
                start, receiver, 2, SIX_DIRECTIONS, openCorridor::contains
        );

        assertTrue(distance.isEmpty());
    }

    @Test
    void doesNotPassThroughBlockedPositionsOrDiagonalCorners() {
        AcousticPosition start = new AcousticPosition(0, 64, 0);
        AcousticPosition receiver = new AcousticPosition(1, 64, 1);
        Set<AcousticPosition> openPositions = Set.of(start, receiver);

        OptionalInt distance = pathfinder.findPathDistance(
                start, receiver, 24, SIX_DIRECTIONS, openPositions::contains
        );

        assertTrue(distance.isEmpty());
    }

    @Test
    void rejectsTargetsWhoseMinimumPossibleDistanceExceedsTheMaximum() {
        AcousticPosition start = new AcousticPosition(0, 64, 0);
        AcousticPosition receiver = new AcousticPosition(4, 64, 0);

        OptionalInt distance = pathfinder.findPathDistance(
                start, receiver, 3, SIX_DIRECTIONS, ignored -> true
        );

        assertTrue(distance.isEmpty());
    }
}
