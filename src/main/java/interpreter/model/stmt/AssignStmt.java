package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

import javax.swing.text.html.Option;
import java.util.Optional;

public record AssignStmt(String id, IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if( !symTable.isDefined(id))
            throw new StatementException("Variable "+id+" is not declared");
        IValue val = exp.eval(symTable, state.getHeap() );
        if( !val.getType().equals(symTable.lookup(id).getType()))
            throw new StatementException("declared type of variable " + id
                    + " and type of the assigned expression do not match");
        symTable.update(id, val);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if( !typeEnv.isDefined(id) )
            throw new TypeCheckException("variable " + id + " is not declared");

        IType t1 = typeEnv.lookup(id);
        IType t2 = exp.typecheck(typeEnv);
        if( !t1.equals(t2))
            throw new TypeCheckException("assignment " + this + ": the variable has type "
                    + t1 + " , the expression has type " + t2);

        return typeEnv;
    }

    @Override
    public String toString(){
        return id + " = " + exp + " ";
    }
}
