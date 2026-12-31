package dev.gemberkoekje.skyseed.growing;

/** How far a growing island is, for who looks at it. */
public enum GrowthStage {
    /** Its ground is growing. */
    GROUND,
    /** Its ground is there, and its trees and building come next. A large building can take many seconds. */
    WAITING,
    /** Everything stands. */
    DONE
}
