package me.user.politico.gui.input;

/** Result of a sign input request. Cancelled results contain no submitted text. */
public record SignInputResult(boolean cancelled, String text) {
    public static SignInputResult submitted(String text) { return new SignInputResult(false, text); }
    public static SignInputResult cancelledResult() { return new SignInputResult(true, ""); }
}
