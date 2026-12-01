public class User {
    private String username;
    private String encryptedPassword;
    private String role;
    private String fullName;
    private int failedAttempts;
    private String phone;
    private boolean locked;

    public User(String username, String encryptedPassword, String role, String fullName, String phone) {
        this.username = username;
        this.encryptedPassword = encryptedPassword;
        this.role = role;
        this.fullName = fullName;
        this.phone = phone;
        failedAttempts = 0;
        locked = false;
    }

    public String getUsername() {return username;}
    public String getRole() {return role;}
    public String getFullName() {return fullName;}
    public String getPhone() {return phone;}
    public boolean isLocked() {return locked;}

    public boolean checkPassword(String typed) {
        return encryptedPassword.equals(encrypt(typed));
    }

    public void recordFailure() {
        final int MAX_ATTEMPTS = 3;
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS)
            locked = true;
    }

    public void resetFailure() {
        failedAttempts = 0;
    }

    public static String encrypt(String text) {
        String result = "";
        for (int i = 0; i < text.length(); i++)
            result = result + shiftChar(text.charAt(i), 3);
        return result;
    }

    private static char shiftChar(char c, int shift) {
        if (c >= 'a' && c <= 'z')
            return (char) ('a' + (c - 'a' + shift) % 26);
        else if (c >= 'A' && c <= 'Z')
            return (char) ('A' + (c - 'A' + shift) % 26);
        else
            return c;
    }
}
