package board;

public interface IPropertyVisitor {
    void visit(Property property);
    void visit(Station station);
    void visit(Utility utility);
}
