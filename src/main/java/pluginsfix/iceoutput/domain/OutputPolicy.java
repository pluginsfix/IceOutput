package pluginsfix.iceoutput.domain;

public record OutputPolicy(
        boolean hideAdvancements,
        boolean hideJoin,
        boolean hideQuit,
        boolean hideDeath,
        boolean applyGameRules
) {
    public boolean shouldSuppressAdvancement() {
        return hideAdvancements;
    }

    public boolean shouldSuppressJoin() {
        return hideJoin;
    }

    public boolean shouldSuppressQuit() {
        return hideQuit;
    }

    public boolean shouldSuppressDeath() {
        return hideDeath;
    }
}
