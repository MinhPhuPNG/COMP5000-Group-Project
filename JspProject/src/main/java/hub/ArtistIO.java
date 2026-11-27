package hub;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class ArtistIO {
    private final File xml, xsd;

    public ArtistIO(String xmlPath, String xsdPath) {
        xml = new File(xmlPath);
        xsd = new File(xsdPath);
    }

    private Document load() {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);   // needed so the XSD can validate the DOM
            return f.newDocumentBuilder().parse(xml);
        } catch (Exception e) {
            throw new RuntimeException("Cannot read artists.xml", e);
        }
    }

    // Validate against the XSD, then write. Returns null if OK, else the error message.
    private String save(Document doc) {
        try {
            Schema schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(xsd);
            schema.newValidator().validate(new DOMSource(doc));
            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.transform(new DOMSource(doc), new StreamResult(xml));
            return null;
        } catch (SAXException e) {
            return "Invalid data: " + e.getMessage();
        } catch (Exception e) {
            return "Could not save: " + e.getMessage();
        }
    }

    private String text(Element e, String tag) {
        return e.getElementsByTagName(tag).item(0).getTextContent();
    }

    private Element make(Document doc, String tag) {
        return doc.createElementNS(null, tag);
    }

    private void add(Document doc, Element parent, String tag, String value) {
        Element e = make(doc, tag);
        e.setTextContent(value);
        parent.appendChild(e);
    }

    private Artist toArtist(Element e) {
        Artist a = new Artist();
        a.setId(e.getAttribute("id"));
        a.setUsername(text(e, "username"));
        a.setPassword(text(e, "password"));
        a.setName(text(e, "name"));
        a.setBio(text(e, "bio"));
        a.setGuidelines(text(e, "guidelines"));
        a.setPrice(Double.parseDouble(text(e, "price")));
        NodeList rs = e.getElementsByTagName("review");
        for (int i = 0; i < rs.getLength(); i++) {
            Element r = (Element) rs.item(i);
            a.getReviews().add(new String[]{r.getAttribute("rating"), r.getTextContent()});
        }
        return a;
    }

    public List<Artist> getArtists() {
        List<Artist> list = new ArrayList<>();
        NodeList nodes = load().getElementsByTagName("artist");
        for (int i = 0; i < nodes.getLength(); i++) list.add(toArtist((Element) nodes.item(i)));
        return list;
    }

    public Artist findArtist(String id) {
        for (Artist a : getArtists()) if (a.getId().equals(id)) return a;
        return null;
    }

    public Artist findByUsername(String username) {
        for (Artist a : getArtists()) if (a.getUsername().equals(username)) return a;
        return null;
    }

    public List<Commission> getCommissions() {
        List<Commission> list = new ArrayList<>();
        NodeList nodes = load().getElementsByTagName("commission");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            list.add(new Commission(e.getAttribute("id"), text(e, "artistId"),
                    text(e, "client"), text(e, "description"), text(e, "status")));
        }
        return list;
    }

    public Commission findCommission(String id) {
        for (Commission c : getCommissions()) if (c.getId().equals(id)) return c;
        return null;
    }

    public synchronized String addCommission(String artistId, String client, String description) {
        Document doc = load();
        Element parent = (Element) doc.getElementsByTagName("commissions").item(0);
        Element c = make(doc, "commission");
        c.setAttribute("id", "C" + System.currentTimeMillis());
        add(doc, c, "artistId", artistId);
        add(doc, c, "client", client);
        add(doc, c, "description", description == null ? "" : description.trim());
        add(doc, c, "status", "pending");
        parent.appendChild(c);
        return save(doc);
    }

    public synchronized String setStatus(String id, String status) {
        Document doc = load();
        NodeList nodes = doc.getElementsByTagName("commission");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (e.getAttribute("id").equals(id)) {
                e.getElementsByTagName("status").item(0).setTextContent(status);
            }
        }
        return save(doc);
    }

    public synchronized String saveProfile(String artistId, String bio, String guidelines, String price) {
        Document doc = load();
        NodeList nodes = doc.getElementsByTagName("artist");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (e.getAttribute("id").equals(artistId)) {
                e.getElementsByTagName("bio").item(0).setTextContent(bio);
                e.getElementsByTagName("guidelines").item(0).setTextContent(guidelines);
                e.getElementsByTagName("price").item(0).setTextContent(price == null ? "" : price.trim());
            }
        }
        return save(doc);
    }
}