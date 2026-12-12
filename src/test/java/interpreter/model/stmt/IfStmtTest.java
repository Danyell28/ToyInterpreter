package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.*;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IfStmtTest {
    private PrgState state;
    IDictionary<String, IType> typeEnv;

    @BeforeEach
    void setUp() throws ADTException {
        state = PrgState.of(new NopStmt());
        typeEnv = new MyDictionary<>();
    }

    @Test
    void conditionNotBooleanException(){
        IStmt statement = new IfStmt(new ValueExp(new IntValue(5)), new NopStmt(), new NopStmt());
        var ex = assertThrows(StatementException.class, () -> statement.execute(state));
        assertEquals("Condition is not a boolean", ex.getMessage());
    }

    @Test
    void conditionIsMetSoPushesFirstStatement() throws MyException {
        IStmt first = new AssignStmt("x", new ValueExp(new IntValue(15)));
        IStmt second = new NopStmt();

        IStmt statement = new IfStmt( new ValueExp(new BoolValue(true)),  first, second);
        statement.execute(state);
        assertEquals(state.getExeStack().pop(), first);
    }

    @Test
    void conditionIsNotMetSoPushesSecondStatement() throws MyException {
        IStmt first = new AssignStmt("x", new ValueExp(new IntValue(15)));
        IStmt second = new NopStmt();

        IStmt statement = new IfStmt( new ValueExp(new BoolValue(false)),  first, second);
        statement.execute(state);
        assertEquals(state.getExeStack().pop(), second);
    }

    @Test
    void typecheckConditionNotBooleanException(){
        var ex = assertThrows(TypeCheckException.class, () -> new IfStmt(new ValueExp(new IntValue(5)), new NopStmt(), new NopStmt()).typecheck(typeEnv));
        assertEquals("condition is not a boolean", ex.getMessage());
    }

    @Test
    void variableDeclaredInABranchIsNotSeenAfterwards() throws MyException {
        new IfStmt(new ValueExp(new BoolValue(true)), new VarDeclStmt("a", new IntType()), new VarDeclStmt("b", new StringType())).typecheck(typeEnv);
        assertFalse(typeEnv.isDefined("a"));

        new IfStmt(new ValueExp(new BoolValue(false)), new VarDeclStmt("a", new IntType()), new VarDeclStmt("b", new StringType())).typecheck(typeEnv);
        assertFalse(typeEnv.isDefined("b"));
    }
    /*
    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new IfStmt(new RelationalExp(RelOp.LT, new VarExp("v"),
                        new ValueExp(new IntValue(1))),
                        new PrintStmt(new VarExp("v")),
                        new PrintStmt(new ArithExp(ArithOp.ADD,
                                new ValueExp(new BoolValue(true)),
                                new ValueExp(new IntValue(1))))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(typeEnv));
    }
    */
}