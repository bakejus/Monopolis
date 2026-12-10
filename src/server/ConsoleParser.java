package server;

import enums.MessageType;

public class ConsoleParser {
    public static IExpression parse(String line) {
        IExpression expression = null;
        for (String part : line.trim().split("(?i)\\s+and\\s+")) {
            IExpression action = parseAction(part.split("\\s+"));
            if (expression == null) {
                expression = action;
            } else {
                expression = new AndExpression(expression, action);
            }
        }
        return expression;
    }

    private static IExpression parseAction(String[] words) {
        String keyword = words[0].toLowerCase();
        if (words.length == 1 && keyword.equals("roll")) {
            return new RollExpression();
        } else if (words.length == 1 && keyword.equals("buy")) {
            return new BuyExpression(true);
        } else if (words.length == 1 && keyword.equals("decline")) {
            return new BuyExpression(false);
        } else if (words.length == 2 && keyword.equals("build")) {
            return new PropertyExpression(MessageType.BUILD_HOUSE, parseSpace(words[1]));
        } else if (words.length == 2 && keyword.equals("sell")) {
            return new PropertyExpression(MessageType.SELL_HOUSE, parseSpace(words[1]));
        } else if (words.length == 2 && keyword.equals("mortgage")) {
            return new PropertyExpression(MessageType.MORTGAGE, parseSpace(words[1]));
        } else if (words.length == 2 && keyword.equals("unmortgage")) {
            return new PropertyExpression(MessageType.UNMORTGAGE, parseSpace(words[1]));
        } else {
            throw new IllegalArgumentException("Unknown command: " + String.join(" ", words));
        }
    }

    private static int parseSpace(String word) {
        int space;
        try {
            space = Integer.parseInt(word);
        } catch (NumberFormatException e) {
            space = -1;
        }
        if (space < 0 || space > 39) {
            throw new IllegalArgumentException("Space must be a number from 0 to 39: " + word);
        }
        return space;
    }
}
