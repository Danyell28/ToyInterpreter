package interpreter.model.stmt.heapStatements;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.stmt.IStmt;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record NewStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if ( !symTable.isDefined(varName))
            throw new StatementException("new: " + varName + " is not declared");
        if ( !(symTable.lookup(varName) instanceof RefValue ref))
            throw new StatementException("new: " + varName + " is not a reference");

        IValue value = exp.eval(symTable, state.getHeap());
        if(! value.getType().equals(ref.locationType()))
            throw new StatementException("new: " + exp + " has type " + value.getType()
                + ", expected " + ref.locationType());
        int address = state.getHeap().allocate(value);
        symTable.put(varName, new RefValue(address, ref.locationType()));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if( !typeEnv.isDefined(varName))
            throw new TypeCheckException("new: variable " + varName + " is not declared");
        IType varType = typeEnv.lookup(varName);
        IType expType = exp.typecheck(typeEnv);
        if( !varType.equals( new RefType(expType)))
            throw new TypeCheckException("new: the variable has type " + varType + " , the expression has type " + expType);
        return typeEnv;
    }

    @Override public String toString() {
        return "new(" + varName + ", " + exp + ")";
    }
}
