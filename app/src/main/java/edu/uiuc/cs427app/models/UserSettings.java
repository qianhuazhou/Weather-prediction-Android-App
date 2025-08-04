package edu.uiuc.cs427app.models;

/**
 * Represents user-specific settings such as preferred UI theme.
 */
public class UserSettings {
    private Theme theme;

    /**
     * Constructs a {@code UserSettings} object with the default theme (DARK).
     */
    public UserSettings() {
        this.theme = Theme.DARK;
    }

    /**
     * Constructs a {@code UserSettings} object with the specified theme.
     *
     * @param theme The preferred UI theme.
     */
    public UserSettings(Theme theme) {
        this.theme = theme;
    }

    /**
     * Returns the user's current theme preference.
     *
     * @return The selected theme.
     */
    public Theme getTheme() {
        return theme;
    }

    /**
     * Sets the user's theme preference.
     *
     * @param theme The theme to be set.
     */
    public void setTheme(Theme theme) {
        this.theme = theme;
    }
}
