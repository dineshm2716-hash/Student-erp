package com.schoolerp;

import com.schoolerp.util.GradeUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeUtilTest {
    @Test void gradesFollowBoundaries() {
        assertEquals("A+", GradeUtil.grade(95));
        assertEquals("A", GradeUtil.grade(80));
        assertEquals("B", GradeUtil.grade(65));
        assertEquals("D", GradeUtil.grade(40));
        assertEquals("F", GradeUtil.grade(39.9));
    }
    @Test void roundsToOneDecimal() { assertEquals(66.7, GradeUtil.round1(66.666)); }
}
