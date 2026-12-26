package tr.alperendemir.headDatabase.command;

/** Pure argument parsing for {@code /hdb give}. */
public final class CommandArgs {

    private CommandArgs() {
    }

    public static GiveArgs parseGive(String[] args) {
        if (args.length == 0) {
            throw new IllegalArgumentException("Missing head ID");
        }
        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Head ID must be a number: " + args[0]);
        }
        int amount = args.length > 1 ? parsePositive(args[1]) : 1;
        String target = args.length > 2 ? args[2] : null;
        return new GiveArgs(id, amount, target);
    }

    private static int parsePositive(String value) {
        int parsed = Integer.parseInt(value);
        if (parsed < 1) {
            throw new IllegalArgumentException("Amount must be >= 1");
        }
        return parsed;
    }

    public record GiveArgs(int id, int amount, String target) {
    }
}
