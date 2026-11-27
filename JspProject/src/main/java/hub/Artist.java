package hub;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Artist implements Serializable {
    private String id, username, password, name, bio, guidelines;
    private double price;
    private List<String[]> reviews = new ArrayList<>();   // {rating, text}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getGuidelines() { return guidelines; }
    public void setGuidelines(String guidelines) { this.guidelines = guidelines; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public List<String[]> getReviews() { return reviews; }

    public String getAverageRating() {
        if (reviews.isEmpty()) return "No ratings yet";
        double sum = 0;
        for (String[] r : reviews) sum += Double.parseDouble(r[0]);
        return String.format("%.1f / 5", sum / reviews.size());
    }
}