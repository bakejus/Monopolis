package board;

import enums.PropertyAction;
import player.Player;

import java.util.ArrayList;
import java.util.List;

public class ColorGroupRules {
    private final Board board;

    public ColorGroupRules(Board board) {
        this.board = board;
    }

    public boolean ownsWholeSet(Player player, String colour) {
        for (Property street : group(colour)) {
            if (street.getOwner() != player) {
                return false;
            }
        }
        return true;
    }

    public boolean canBuildEvenly(Property street) {
        if (!street.can(PropertyAction.BUILD_HOUSE)) {
            return false;
        }
        for (Property other : group(street.getColorGroup())) {
            if (other.getLevel() < street.getLevel()) {
                return false;
            }
        }
        return true;
    }

    public boolean canSellEvenly(Property street) {
        for (Property other : group(street.getColorGroup())) {
            if (other.getLevel() > street.getLevel()) {
                return false;
            }
        }
        return true;
    }

    public boolean setHasBuildings(String colour) {
        for (Property street : group(colour)) {
            if (street.getLevel() > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean setHasMortgage(String colour) {
        for (Property street : group(colour)) {
            if (street.isMortgaged()) {
                return true;
            }
        }
        return false;
    }

    private List<Property> group(String colour) {
        List<Property> streets = new ArrayList<>();
        for (Space space : board.getSpaces()) {
            if (space.getStrategy() instanceof Property) {
                Property street = (Property) space.getStrategy();
                if (street.getColorGroup().equals(colour)) {
                    streets.add(street);
                }
            }
        }
        return streets;
    }
}
