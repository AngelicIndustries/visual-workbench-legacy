package industries.angelic.visualworkbenchlegacy.client;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TurnTest {

    @Test
    public void usesShortArcAndEasesOverTwentyTicks() {
        Turn turn = new Turn();
        turn.face(-1, 0);
        assertEquals(0, turn.angle(0), 0);
        for (int i = 0; i < 10; i++) turn.tick();
        assertEquals(-67.5, turn.angle(0), .01);
        for (int i = 0; i < 10; i++) turn.tick();
        assertEquals(270, turn.angle(0), 0);
        turn.face(0, 1);
        for (int i = 0; i < 10; i++) turn.tick();
        assertEquals(337.5, turn.angle(0), .01);
        turn.face(1, 0);
        assertEquals(337.5, turn.angle(0), .01);
        for (int i = 0; i < 20; i++) turn.tick();
        assertEquals(90, turn.angle(0), 0);
    }
}
