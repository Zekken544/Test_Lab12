package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    @Test
    void checksAllSequencesThroughDepthFive() {
        String[] events = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
        int checked = 0;
        int violations = 0;
        String shortest = null;

        for (int depth = 0, combinations = 1; depth <= 5; depth++, combinations *= 4) {
            for (int stock : new int[]{0, 1, 3}) {
                for (int sequence = 0; sequence < combinations; sequence++) {
                    var machine = new GumballMachine(stock);
                    var actions = new ArrayList<String>();
                    int remaining = sequence;

                    for (int step = 0; step < depth; step++) {
                        int event = remaining % 4;
                        remaining /= 4;
                        actions.add(events[event]);
                        switch (event) {
                            case 0 -> machine.insertCoin();
                            case 1 -> machine.ejectCoin();
                            case 2 -> machine.turnCrank();
                            case 3 -> machine.refill(2);
                        }
                    }

                    checked++;
                    List<String> broken = new ArrayList<>();
                    if (machine.getGumballs() < 0) broken.add("I1");
                    if ((machine.getState() == SOLD_OUT) != (machine.getGumballs() == 0)) {
                        broken.add("I2");
                    }
                    if (machine.hasCoin() != (machine.getState() == READY)) broken.add("I3");

                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "stock=" + stock + ", actions=" + actions
                                    + ", violated=" + broken;
                        }
                    }
                }
            }
        }

        System.out.println("Sequences checked: " + checked);
        System.out.println("Sequences with violations: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked, "All sequences must be checked");
        assertEquals(0, violations, "Invariant violations found");
    }
}