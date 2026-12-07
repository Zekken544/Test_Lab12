package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    private GumballMachine ready(int stock) {
        GumballMachine machine = new GumballMachine(stock);
        assertTrue(machine.insertCoin());
        return machine;
    }

    private void assertMachine(GumballMachine machine,
                               GumballMachine.State state,
                               int stock, int dispensed) {
        assertAll(
                () -> assertEquals(state, machine.getState()),
                () -> assertEquals(stock, machine.getGumballs()),
                () -> assertEquals(dispensed, machine.getDispensed())
        );
    }

    @Test void startsIdleWithStock() {
        assertMachine(new GumballMachine(2), IDLE, 2, 0);
    }

    @Test void startsSoldOutWithoutStock() {
        assertMachine(new GumballMachine(0), SOLD_OUT, 0, 0);
    }

    @Test void idleInsertMovesToReady() {
        var machine = new GumballMachine(2);
        assertTrue(machine.insertCoin());
        assertMachine(machine, READY, 2, 0);
    }

    @Test void idleEjectIsIgnored() {
        var machine = new GumballMachine(2);
        assertFalse(machine.ejectCoin());
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test void idleTurnIsIgnored() {
        var machine = new GumballMachine(2);
        assertFalse(machine.turnCrank());
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test void idleRefillKeepsIdle() {
        var machine = new GumballMachine(2);
        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 4, 0);
    }

    @Test void readyInsertIsRejected() {
        var machine = ready(2);
        assertFalse(machine.insertCoin());
        assertMachine(machine, READY, 2, 0);
    }

    @Test void readyEjectMovesToIdle() {
        var machine = ready(2);
        assertTrue(machine.ejectCoin());
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test void readyTurnWithStockLeftMovesToIdle() {
        var machine = ready(2);
        assertTrue(machine.turnCrank());
        assertMachine(machine, IDLE, 1, 1);
    }

    @Test void readyTurnWithLastGumballMovesToSoldOut() {
        var machine = ready(1);
        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
    }

    @Test void readyRefillKeepsReady() {
        var machine = ready(2);
        assertTrue(machine.refill(2));
        assertMachine(machine, READY, 4, 0);
    }

    @Test void soldOutInsertIsRejected() {
        var machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test void soldOutEjectIsIgnored() {
        var machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test void soldOutTurnIsIgnored() {
        var machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test void soldOutRefillMovesToIdle() {
        var machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 2, 0);
    }
    @Test
    
    void lastGumballClearsCoin() {
        var machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertEquals(SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin(), "The final sale must clear the coin");
    }
}