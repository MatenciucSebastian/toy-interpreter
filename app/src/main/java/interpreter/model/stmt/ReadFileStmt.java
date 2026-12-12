package interpreter.model.stmt;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;
import java.util.Optional;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import java.io.BufferedReader;
import java.io.IOException;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(varName))
            throw new StatementException("readFile: variable " + varName + " was not declared");
        if (!symTable.lookup(varName).getType().equals(new IntType()))
            throw new StatementException("readFile: variable " + varName + " is not of type int");

        if (!(exp.eval(symTable, state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("readFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(fileName))
            throw new StatementException("readFile: " + fileName + " is not open");
        BufferedReader reader = fileTable.lookup(fileName);

        String line = null;
        int n;
        try {
            line = reader.readLine();
            n = (line == null) ? 0 : Integer.parseInt(line.strip());
        } catch (IOException e) {
            throw new StatementException("readFile: cannot read from " + fileName + ": " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new StatementException("readFile: the line \"" + line + "\" of " + fileName + " is not an integer");
        }

        symTable.update(varName, new IntValue(n));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType()))
            throw new TypeCheckException("readFile: " + exp + " is not a string");
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("readFile: variable " + varName + " is not declared");
        if (!typeEnv.lookup(varName).equals(new IntType()))
            throw new TypeCheckException("readFile: variable " + varName + " is not of type int");
        return typeEnv;
    }

    @Override public String toString() { return "readFile(" + exp + ", " + varName + ")"; }
}
