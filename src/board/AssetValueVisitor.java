package board;

public class AssetValueVisitor implements IPropertyVisitor {
    private final RealEstateFacade realEstate;
    private int totalPropertyAndBuildingValue;
    private int availableMortgageValue;
    private int houses;
    private int hotels;
    private int properties;
    private int stations;
    private int utilities;

    public AssetValueVisitor(Board board) {
        this.realEstate = new RealEstateFacade(board);
    }

    @Override
    public void visit(Property property) {
        properties++;
        totalPropertyAndBuildingValue += property.getPrice() + property.getLevel() * property.getHouseCost();
        if (property.getLevel() == 5) {
            hotels++;
        } else {
            houses += property.getLevel();
        }
        addAvailableMortgageValue(property);
    }

    @Override
    public void visit(Station station) {
        stations++;
        totalPropertyAndBuildingValue += station.getPrice();
        addAvailableMortgageValue(station);
    }

    @Override
    public void visit(Utility utility) {
        utilities++;
        totalPropertyAndBuildingValue += utility.getPrice();
        addAvailableMortgageValue(utility);
    }

    private void addAvailableMortgageValue(PropertySpaceStrategy property) {
        if (!property.isMortgaged() && realEstate.canMortgage(property)) {
            availableMortgageValue += property.getMortgageValue();
        }
    }

    public int getTotalPropertyAndBuildingValue() {
        return totalPropertyAndBuildingValue;
    }

    public int getAvailableMortgageValue() {
        return availableMortgageValue;
    }

    public int getHouses() {
        return houses;
    }

    public int getHotels() {
        return hotels;
    }

    public int getProperties() {
        return properties;
    }

    public int getStations() {
        return stations;
    }

    public int getUtilities() {
        return utilities;
    }
}
