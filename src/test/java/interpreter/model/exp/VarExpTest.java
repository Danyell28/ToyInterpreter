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
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VarExpTest {
    private IDictionary<String, IValue> symTable = new MyDictionary<>();
    private IHeap heap = new MyHeap();
    IDictionary<String, IType> typeEnv = new MyDictionary<>();

    @Test
    void evalChecksUndefinedVariable() {
        IExp v = new VarExp("v");
        var ex = assertThrows(ExpressionException.class, () -> v.eval(symTable,heap ));
        assertEquals("Variable v is not defined!", ex.getMessage());
    }

    @Test
    void evalReturnsCorrectValue() throws MyException {
        symTable.put("v", new IntValue(5));
        assertEquals(new IntValue(5), new VarExp("v").eval(symTable, heap));
        assertNotEquals(new IntValue(6), new VarExp("v").eval(symTable, heap));

        symTable.put("a", new StringValue("abc"));
        assertEquals(new StringValue("abc"), new VarExp("a").eval(symTable, heap));
    }

    @Test
    void typecheckChecksUndefinedVariable(){
        var ex = assertThrows(TypeCheckException.class, () -> new VarExp("v").typecheck(new MyDictionary<>()));
        assertEquals("variable v is not defined", ex.getMessage());
    }

    @Test
    void typecheckReturnsCorrectType() throws MyException {
        typeEnv.put("a", new IntType());
        assertEquals(new IntType(), new VarExp("a").typecheck(typeEnv));

        typeEnv.put("b", new RefType(new StringType()));
        assertEquals(new RefType(new StringType()), new VarExp("b").typecheck(typeEnv));
        assertNotEquals(new RefType(new IntType()), new VarExp("b").typecheck(typeEnv));
    }
}