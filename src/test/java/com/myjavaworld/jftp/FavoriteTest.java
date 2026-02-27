package com.myjavaworld.jftp;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

class FavoriteTest {

    // ---- equals() ----

    @Test
    void equals_caseInsensitiveOnName() {
        Favorite a = new Favorite();
        a.setName("MyFtp");
        Favorite b = new Favorite();
        b.setName("myftp");
        assertThat(a).isEqualTo(b);
    }

    @Test
    void equals_null_returnsFalse() {
        Favorite fav = new Favorite();
        fav.setName("test");
        assertThat(fav.equals(null)).isFalse();
    }

    @Test
    void equals_differentName_returnsFalse() {
        Favorite a = new Favorite();
        a.setName("ServerA");
        Favorite b = new Favorite();
        b.setName("ServerB");
        assertThat(a).isNotEqualTo(b);
    }

    // ---- BUG: hashcode() vs hashCode() ----

    /**
     * BUG: Favorite defines {@code hashcode()} (lowercase 'c') instead of
     * {@code hashCode()} (uppercase 'C'). This means it does NOT actually
     * override {@link Object#hashCode()}, so two Favorites that are equal
     * according to {@code equals()} can have different hash codes. This
     * violates the {@code equals}/{@code hashCode} contract and causes
     * incorrect behavior in hash-based collections.
     *
     * The test below demonstrates the bug: two equal Favorites placed into
     * a {@link HashSet} result in a set of size 2 instead of the expected 1.
     */
    @Test
    void hashCode_bug_equalFavoritesProduceDuplicatesInHashSet() {
        Favorite a = new Favorite();
        a.setName("MyFtp");
        Favorite b = new Favorite();
        b.setName("myftp");

        // Verify they ARE equal
        assertThat(a).isEqualTo(b);

        // Because hashcode() (lowercase c) does not override Object.hashCode(),
        // the default identity-based hashCode() is used, and the HashSet treats
        // the two equal Favorites as distinct entries.
        Set<Favorite> set = new HashSet<>();
        set.add(a);
        set.add(b);
        assertThat(set).hasSize(2)
                .as("Known bug: hashcode() (lowercase c) does not override hashCode(), "
                        + "so HashSet sees two equal Favorites as different entries");
    }

    // ---- compareTo() ----

    @Test
    void compareTo_caseInsensitive() {
        Favorite a = new Favorite();
        a.setName("Alpha");
        Favorite b = new Favorite();
        b.setName("alpha");
        assertThat(a.compareTo(b)).isZero();
    }

    @Test
    void compareTo_ordering() {
        Favorite a = new Favorite();
        a.setName("Alpha");
        Favorite b = new Favorite();
        b.setName("Beta");
        assertThat(a.compareTo(b)).isNegative();
        assertThat(b.compareTo(a)).isPositive();
    }
}
