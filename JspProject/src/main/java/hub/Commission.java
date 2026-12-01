package hub;

public class Commission {
    private String id, artistId, customerId, description, status;

    public Commission(String id, String artistId, String customerId, String description, String status) {
        this.id = id;
        this.artistId = artistId;
        this.customerId = customerId;
        this.description = description;
        this.status = status;
    }

    public String getId() { return id; }
    public String getArtistId() { return artistId; }
    public String getCustomerId() { return customerId; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }

    public String getStatusLabel() {
        return status.replace('-', ' ');
    }

    public boolean isOngoing() {
        return !status.equals("finished");
    }
}