package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArithExpTest {
    private IDictionary<String, IValue> symTable;
    private IHeap heap;
    private IDictionary<String, IType> typeEnv;

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
        heap = new MyHeap();
        typeEnv = new MyDictionary<>();
    }

    @Test
    void evalFirstOperandNotOfIntType(){
        IExp e = new ArithExp(ArithOp.ADD, new ValueExp(new BoolValue(true)), new ValueExp(new IntValue(1)));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(symTable,heap ));
        assertEquals("first operand is not an integer", ex.getMessage());
    }

    @Test
    void evalSecondOperandNotOfIntType(){
        IExp e = new ArithExp(ArithOp.ADD, new ValueExp(new IntValue(1)), new ValueExp(new BoolValue(true)));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(symTable,heap ));
        assertEquals("second operand is not an integer", ex.getMessage());
    }

    @Test
    void additionCorrectResult() throws MyException {
        IExp e = new ArithExp(ArithOp.ADD, new ValueExp( new IntValue(6)), new ValueExp(new IntValue(7)));
        IValue result = e.eval(symTable, heap);
        assertEquals( new IntValue(13), result);
    }

    @Test
    void substractionCorrectResult() throws MyException {
        IExp e = new ArithExp(ArithOp.SUB, new ValueExp( new IntValue(6)), new ValueExp(new IntValue(7)));
        IValue result = e.eval(symTable, heap);
        assertEquals( new IntValue(-1), result);
    }

    @Test
    void multiplicationCorrectResult() throws MyException {
        IExp e = new ArithExp(ArithOp.MUL, new ValueExp( new IntValue(6)), new ValueExp(new IntValue(7)));
        IValue result = e.eval(symTable, heap);
        assertEquals( new IntValue(42), result);
    }

    @Test
    void divisionCorrectResult() throws MyException {
        IExp e = new ArithExp(ArithOp.DIV, new ValueExp( new IntValue(42)), new ValueExp(new IntValue(6)));
        IValue result = e.eval(symTable, heap );
        assertEquals( new IntValue(7), result);
    }

    @Test
    void divisionByZeroExpression() {
        IExp e = new ArithExp(ArithOp.DIV, new ValueExp(new IntValue(1)), new ValueExp(new IntValue(0)) );
        var ex = assertThrows(ExpressionException.class, () -> e.eval(symTable,heap ));
        assertEquals("division by zero", ex.getMessage());
    }

    @Test
    void typecheckFirstOperandNotIntegerException(){
        var ex = assertThrows(TypeCheckException.class, () -> new ArithExp(ArithOp.ADD, new ValueExp(new StringValue("abc")), new ValueExp(new IntValue(6))).typecheck(typeEnv));
        assertEquals("first operand is not an integer", ex.getMessage());
    }

    @Test
    void typecheckSecondOperandNotIntegerException(){
        var ex = assertThrows(TypeCheckException.class, () -> new ArithExp(ArithOp.ADD, new ValueExp(new IntValue(6)), new ValueExp(new StringValue("abc")) ).typecheck(typeEnv));
        assertEquals("second operand is not an integer", ex.getMessage());
    }

    @Test
    void typecheckReturnsCorrectType() throws MyException {
        IType t = new ArithExp(ArithOp.ADD, new ValueExp(new IntValue(6)), new ValueExp(new IntValue(7))).typecheck(typeEnv);
        assertEquals(new IntType(), t);
    }

}