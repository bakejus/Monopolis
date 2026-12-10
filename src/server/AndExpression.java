package server;

public class AndExpression implements IExpression {
    private final IExpression left;
    private final IExpression right;

    public AndExpression(IExpression left, IExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public void interpret(ConsoleContext context) {
        left.interpret(context);
        right.interpret(context);
    }
}
