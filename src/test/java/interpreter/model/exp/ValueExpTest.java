package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.*;
import interpreter.model.value.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValueExpTest {
    private final IDictionary<String, IValue> symTable = new MyDictionary<>();
    private final IHeap heap = new MyHeap();

    @Test
    void evalReturnsTheCorrectValue() throws MyException {
        assertEquals( new IntValue(5), new ValueExp(new IntValue(5)).eval(symTable, heap));
        assertEquals( new BoolValue(true), new ValueExp(new BoolValue(true)).eval(symTable, heap));
        assertEquals( new StringValue("abc"), new ValueExp(new StringValue("abc")).eval(symTable, heap));
    }

    @Test
    void typecheckReturnsTheCorrectType() throws MyException{
        assertEquals( new IntType(), new ValueExp(new IntValue(5)).typecheck(new MyDictionary<>()));
        assertEquals( new BoolType(), new ValueExp(new BoolValue(false)).typecheck(new MyDictionary<>()));
        assertEquals( new StringType(), new ValueExp(new StringValue("abc")).typecheck(new MyDictionary<>()));
        assertEquals( new RefType(new IntType()), new ValueExp(new RefValue(5, new IntType())).typecheck(new MyDictionary<>()));

        assertNotEquals( new IntType(), new ValueExp(new BoolValue(true)).typecheck(new MyDictionary<>()));
    }
}