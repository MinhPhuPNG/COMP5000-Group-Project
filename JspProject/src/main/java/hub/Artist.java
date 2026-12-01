package hub;

import java.util.ArrayList;
import java.util.List;

public class Artist {
    private String id, username, password, name, bio, guidelines;
    private double minPrice, maxPrice;
    private List<String> works = new ArrayList<>();
    private List<String[]> reviews = new ArrayList<>();   // {rating, text}

    public Artist(String id, String username, String password, String name,
                  String bio, String guidelines, double minPrice, double maxPrice) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.bio = bio;
        this.guidelines = guidelines;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getBio() { return bio; }
    public String getGuidelines() { return guidelines; }
    public double getMinPrice() { return minPrice; }
    public double getMaxPrice() { return maxPrice; }
    public List<String> getWorks() { return works; }
    public List<String[]> getReviews() { return reviews; }

    public String getAverageRating() {
        if (reviews.isEmpty()) {
            return "no ratings yet";
        }
        double sum = 0;
        for (String[] r : reviews) {
            sum += Double.parseDouble(r[0]);
        }
        return String.format("%.1f / 5", sum / reviews.size());
    }
}