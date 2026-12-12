package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record VarDeclStmt(String id, IType type) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if(symTable.isDefined(id))
            throw new StatementException("Variable "+id+" already declared");
        symTable.put(id, type.defaultValue());
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if ( typeEnv.isDefined(id) )
            throw new TypeCheckException("variable " + id + " is already declared");
        typeEnv.put(id, type);
        return typeEnv;
    }

    @Override
    public String toString(){
        return type + " " + id + " ";
    }
}
