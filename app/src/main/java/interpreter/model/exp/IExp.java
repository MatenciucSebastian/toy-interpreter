package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public interface IExp {
    IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException;

    // the type of the expression; default only until every expression has its own
    default IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        throw new UnsupportedOperationException("typecheck is not written yet for " + this);
    }
}
