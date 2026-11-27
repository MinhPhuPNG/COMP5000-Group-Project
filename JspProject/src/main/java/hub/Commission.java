package hub;

import java.io.Serializable;

public class Commission implements Serializable {
    private String id, artistId, client, description, status;

    public Commission(String id, String artistId, String client, String description, String status) {
        this.id = id; this.artistId = artistId; this.client = client;
        this.description = description; this.status = status;
    }
    public String getId() { return id; }
    public String getArtistId() { return artistId; }
    public String getClient() { return client; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public boolean isOngoing() {
        return status.equals("pending") || status.equals("accepted");
    }
}