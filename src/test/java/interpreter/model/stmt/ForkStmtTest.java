package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void checkCorrectStructureForChild() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        Optional<PrgState> child = new ForkStmt(new NopStmt()).execute(state);
        assertFalse(state.getSymTable() == child.get().getSymTable());
        assertTrue(state.getOut() == child.get().getOut());
        assertTrue(state.getFileTable() == child.get().getFileTable());
        assertTrue(state.getHeap() == child.get().getHeap());
    }

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures()
            throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap()); // shared
        assertSame(parent.getOut(), child.getOut()); // shared
        assertNotSame(parent.getSymTable(), child.getSymTable()); // a copy
        child.oneStep(); // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }


}