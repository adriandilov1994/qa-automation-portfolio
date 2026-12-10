package io.github.adriandilov1994.api.data;

import java.util.Collection;

/** Ids for tests: the limits of the API's id type, and an id that is free for a new record. */
public final class Ids {

    /** Limit of a C# int32, the type Swagger gives for every id and number in this API. */
    public static final int INT32_MAX = Integer.MAX_VALUE;

    /**
     * This fake API builds its data again on every request, so the number of authors moves between calls
     * (we saw 594 to 619). A margin above the highest id keeps us clear of that.
     */
    private static final int FREE_ID_MARGIN = 1_000;

    private Ids() {}

    /** An id that is not used by any existing record. */
    public static int freeId(Collection<Integer> existingIds) {
        return existingIds.stream().mapToInt(Integer::intValue).max().orElse(0) + FREE_ID_MARGIN;
    }
}
