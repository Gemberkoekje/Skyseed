package dev.gemberkoekje.skyseed.where;

/**
 * A chance the way people say it: 9 in 10, or 1 in 4. Chances that would read the same are the same here, so islands that
 * hardly differ get one line together.
 */
public record Odds(int hits, int islands) {
    /** Every island, or so close to it that nobody will ever notice. */
    public static final Odds ALWAYS = new Odds(1, 1);
    /** A little over half: neither "1 in 2" nor "6 in 10" would be true. */
    public static final Odds OVER_HALF = new Odds(55, 100);

    private static final double AS_GOOD_AS_CERTAIN = 0.97;
    private static final int ROUND_FROM = 12;
    private static final int RAREST = 100;

    public static Odds of(double chance) {
        if (chance >= AS_GOOD_AS_CERTAIN) {
            return ALWAYS;
        }
        if (chance >= 0.58) {
            return new Odds((int) Math.min(9, Math.round(chance * 10)), 10);
        }
        if (chance > 0.52) {
            return OVER_HALF;
        }
        if (chance >= 0.45) {
            return new Odds(1, 2);
        }
        if (chance > 0.36) {
            return new Odds(4, 10);
        }
        final int one = chance <= 0 ? RAREST : (int) Math.min(RAREST, Math.round(1 / chance));
        return new Odds(1, one <= ROUND_FROM ? one : (int) Math.round(one / 5.0) * 5);
    }

    /** The part of the islands these odds stand for, from 0 to 1. */
    public double part() {
        return (double) hits / islands;
    }
}
