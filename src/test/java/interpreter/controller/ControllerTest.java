package interpreter.controller;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.stmt.heapStatements.NewStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

// extra imports
import interpreter.model.exp.ValueExp;
import interpreter.model.type.RefType;
import org.junit.jupiter.api.AfterEach;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

class ControllerTest {
    private Controller controller;
    private IRepository repo;
    private PrgState state;

    @TempDir
    Path dir;

    @BeforeEach
    void setUp() throws ADTException {
        state = PrgState.of(new NopStmt());
        state.getExeStack().pop();
        repo = new Repository(state, dir.resolve("log.txt").toString());
        controller = new Controller(repo, false);
    }

    @Test
    void oneStepOnEmptyStackException() {
        var ex = assertThrows(StatementException.class, () -> controller.oneStep(state));
        assertEquals("program state stack is empty", ex.getMessage());
    }

    @Test
    void oneStepOnCompStmtLeavesItsPartsOnTheStack() throws MyException {
        IStmt decl = new VarDeclStmt("v", new IntType());
        IStmt print = new PrintStmt(new VarExp("v"));
        PrgState s = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(),
               new MyHeap(), new CompStmt(decl, print));

        controller.oneStep(s);
        assertSame(decl, s.getExeStack().pop());
        assertSame(print, s.getExeStack().pop());
        assertTrue(s.getExeStack().isEmpty());
    }


    @Test
    void allStepOnCompStmtWillExecuteEverythingOnTheStack() throws MyException, InterruptedException {
        IStmt decl = new VarDeclStmt("v", new IntType());
        IStmt print = new PrintStmt(new VarExp("v"));
        IStmt comp = new CompStmt(decl, print);
        state = PrgState.of(comp);
        repo = new Repository(state, dir.resolve("log.txt").toString());
        controller = new Controller(repo, false);
        controller.allStep();
        assertTrue(state.getExeStack().isEmpty());
    }

    private PrgState run(IStmt program) throws MyException, InterruptedException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep(); // display off
        return state;
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }


    private final PrintStream originalOut = System.out;

    @AfterEach
    void restoreStdout() {
        System.setOut(originalOut);
    }

    // ---------- known APIs only ----------

    @Test
    void allStepRemovesCompletedPrograms() throws MyException, InterruptedException {
        PrgState s = PrgState.of(new NopStmt());
        var r = new Repository(s, dir.resolve("log.txt").toString());
        var c = new Controller(r, false);

        c.allStep();

        assertTrue(c.removeCompletedPrg(r.getPrgList()).isEmpty());
    }

    @Test
    void allStepPropagatesRuntimeErrors() throws MyException {
        PrgState s = PrgState.of(new PrintStmt(new VarExp("undeclared")));
        var c = new Controller(new Repository(s, dir.resolve("log.txt").toString()), false);

        assertThrows(MyException.class, c::allStep);
    }

    @Test
    void executorIsShutDownEvenAfterAnError() throws MyException {
        var bad = PrgState.of(new PrintStmt(new VarExp("undeclared")));
        var r = new Repository(bad, dir.resolve("log.txt").toString());
        var c = new Controller(r, false);
        assertThrows(MyException.class, c::allStep);

        // the first program was consumed by the failed step, so load a new one
        r.setPrgList(new ArrayList<>(List.of(PrgState.of(new PrintStmt(new VarExp("undeclared"))))));
        assertThrows(MyException.class, c::allStep); // would be RejectedExecutionException if the pool were reused after shutdownNow()
    }

    @Test
    void logFileHasAtLeastABeforeAndAfterEntryPerStep() throws Exception {
        run(new NopStmt());
        String log = Files.readString(dir.resolve("log.txt"));
        int count = log.split("ExeStack:", -1).length - 1;
        assertTrue(count >= 2, "expected before/after entries, got " + count);
    }

    // ---------- terminal output (needs the display(prg) call added in oneStepForAllPrg) ----------

    private String captureStdout(boolean displayFlag) throws Exception {
        var buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        PrgState s = PrgState.of(new CompStmt(new VarDeclStmt("v", new IntType()),
                new PrintStmt(new ValueExp(new IntValue(7)))));
        var r = new Repository(s, dir.resolve("log.txt").toString());
        new Controller(r, displayFlag).allStep();
        System.out.flush();
        return buffer.toString();
    }

    @Test
    void displayFlagOnPrintsProgramStatesToTheTerminal() throws Exception {
        String printed = captureStdout(true);
        originalOut.println(printed); // so you still see it in the test report
        assertTrue(printed.contains("ExeStack"));
    }

    @Test
    void displayFlagOffPrintsNothing() throws Exception {
        assertEquals("", captureStdout(false));
    }

    // ---------- ADAPT: relies on statement/expression classes I'm guessing the names of ----------

    @Test
    void assignedValueIsPrinted() throws Exception {
        PrgState s = run(new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v")))));
        assertEquals(new IntValue(2), s.getOut().get(0));
    }

    @Test
    void garbageCollectorFreesCellsNoLongerReferenced() throws Exception {
        // Ref int a; new(a,1); new(a,2); print(0)  -> first cell is unreachable
        PrgState s = run(new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(1))),
                        new CompStmt(new NewStmt("a", new ValueExp(new IntValue(2))),
                                new PrintStmt(new ValueExp(new IntValue(0)))))));
        assertEquals(1, s.getHeap().getContent().size());
    }

}