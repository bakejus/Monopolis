package board;

public class PropertyBuildingProxy implements IPropertyBuilding {
    private final Board board;
    private final int spaceIndex;
    private final String propertyName;
    private final int cachedHouseCost;
    private final int cachedHotelCost;
    private Property realProperty;

    public PropertyBuildingProxy(Board board, int spaceIndex, String propertyName, int houseCost) {
        this.board = board;
        this.spaceIndex = spaceIndex;
        this.propertyName = propertyName;
        this.cachedHouseCost = houseCost;
        this.cachedHotelCost = houseCost;
    }

    @Override
    public int getHouseCost() {
        System.out.println("[Proxy] Returning cached house price for " + propertyName + " (Real Property NOT loaded)");
        return cachedHouseCost;
    }

    @Override
    public int getHotelCost() {
        System.out.println("[Proxy] Returning cached hotel price for " + propertyName + " (Real Property NOT loaded)");
        return cachedHotelCost;
    }

    @Override
    public String getFullInfo() {
        loadRealProperty();
        return realProperty != null ? realProperty.getFullInfo() : propertyName;
    }

    private void loadRealProperty() {
        if (realProperty == null && board != null) {
            Space space = board.getSpace(spaceIndex);
            if (space != null && space.getStrategy() instanceof Property) {
                this.realProperty = (Property) space.getStrategy();
                System.out.println("[Proxy] Lazy-loaded real Property object for " + propertyName);
            }
        }
    }
}