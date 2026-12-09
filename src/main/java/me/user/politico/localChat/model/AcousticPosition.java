package me.user.politico.localChat.model;

/** Integer block coordinate used by the acoustic propagation search. */
public record AcousticPosition(int x, int y, int z) {
    public AcousticPosition offset(AcousticDirection direction) {
        return new AcousticPosition(
                x + direction.dx(),
                y + direction.dy(),
                z + direction.dz()
        );
    }
}
