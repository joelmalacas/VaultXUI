package Security;

import util.Validator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class PasswordEntry {

    private String id;
    private String service;
    private String username;
    private String email;
    private String url;
    private String password;
    private String category;
    private long createdAt;

    public PasswordEntry(String service, String username, String email, String url, String password, String category) {
        this.id       = java.util.UUID.randomUUID().toString();
        this.service  = service;
        this.username = username;
        this.email    = email;
        this.url      = url;
        this.password = password;
        this.category = category;
        this.createdAt = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
    }

    //==GETTERS==
    public String getId() {return id;}
    public String getService() {return service;}
    public long getCreatedAt() {return createdAt;}
    public String getUsername() {return username;}
    public String getEmail() {return email;}
    public String getUrl() {return url;}
    public String getPassword() {return password;}
    public String getCategory() {return category;}

    //==SETTERS==
    public void setId(String id) {this.id = Validator.requireNonBlankTrimmed(id);}
    public void setService(String service) {this.service = Validator.requireNonBlank(service);}
    public void setUsername(String username) {this.username = Validator.requireNonBlank(username);}
    public void setEmail(String email) {this.email = Validator.requireNonBlankTrimmed(email);}
    public void setUrl(String url) {this.url = Validator.requireNonBlankTrimmed(url);}
    public void setPassword(String password) {this.password = Validator.requireNonBlankTrimmed(password);}
    public void setCategory(String category) {this.category = Validator.requireNonBlank(category);}
    public void setCreatedAt(long createdAt) {this.createdAt = Validator.requirePositiveOrZero(createdAt);}

    public int getPasswordStrength() {
        if (password.isBlank())
            return 0;
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 14) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[^A-Za-z0-9].*")) score++;
        return Math.min(score, 4);
    }

    public String getStrengthLabel() {
        String[] label = {"fraca", "Razoavel", "Boa", "Forte", "Muito Forte"};

        return label[getPasswordStrength()];
    }

    public String getInicial() {
        if (service != null && service.isEmpty())
            return service.substring(0, 1).toUpperCase();
        return "?";
    }
}
