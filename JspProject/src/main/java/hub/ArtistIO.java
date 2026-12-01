package hub;

import jakarta.servlet.ServletContext;
import java.io.File;
import java.io.StringWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public class ArtistIO {
    private File dir;

    public ArtistIO(ServletContext context) {
        String folder = context.getInitParameter("dataDir");
        dir = new File(context.getRealPath(folder));
    }

    private Document load(String fileName) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            return f.newDocumentBuilder().parse(new File(dir, fileName));
        } catch (Exception e) {
            throw new RuntimeException("Could not read " + fileName, e);
        }
    }

    private String text(Element e, String name) {
        return e.getElementsByTagNameNS("*", name).item(0).getTextContent();
    }

    private String save(Document doc, String fileName) {
        File file = new File(dir, fileName);
        try {
            byte[] backup = Files.readAllBytes(file.toPath());
            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");  // the files are used as entities
            t.transform(new DOMSource(doc), new StreamResult(file));
            String error = check();
            if (error != null) {
                Files.write(file.toPath(), backup);
            }
            return error;
        } catch (Exception e) {
            return "Could not save: " + e.getMessage();
        }
    }

    private String check() {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            f.setValidating(true);
            DocumentBuilder b = f.newDocumentBuilder();
            b.setErrorHandler(new DefaultHandler() {
                public void error(SAXParseException e) throws SAXParseException {
                    throw e;
                }
            });
            b.parse(new File(dir, "hub.xml"));
            return null;
        } catch (Exception e) {
            return "Invalid data: " + e.getMessage();
        }
    }


    public List<Artist> getArtists() {
        List<Artist> list = new ArrayList<>();
        NodeList artists = load("artists.xml").getElementsByTagNameNS("*", "artist");
        NodeList reviews = load("reviews.xml").getElementsByTagNameNS("*", "review");

        for (int i = 0; i < artists.getLength(); i++) {
            Element e = (Element) artists.item(i);
            Artist a = new Artist(e.getAttribute("id"), text(e, "username"), text(e, "password"),
                    text(e, "name"), text(e, "bio"), text(e, "guidelines"),
                    Double.parseDouble(text(e, "minPrice")), Double.parseDouble(text(e, "maxPrice")));

            NodeList files = e.getElementsByTagNameNS("*", "file");
            for (int j = 0; j < files.getLength(); j++) {
                a.getWorks().add(files.item(j).getTextContent().trim());
            }
            for (int j = 0; j < reviews.getLength(); j++) {
                Element r = (Element) reviews.item(j);
                if (r.getAttribute("artist").equals(a.getId())) {
                    a.getReviews().add(new String[]{r.getAttribute("rating"), r.getTextContent()});
                }
            }
            list.add(a);
        }
        return list;
    }

    public Artist findArtist(String id) {
        for (Artist a : getArtists()) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public Artist findArtistByUsername(String username) {
        for (Artist a : getArtists()) {
            if (a.getUsername().equals(username)) {
                return a;
            }
        }
        return null;
    }

    // returns {id, password} or null
    public String[] findCustomer(String username) {
        NodeList nodes = load("customers.xml").getElementsByTagNameNS("*", "customer");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (text(e, "username").equals(username)) {
                return new String[]{e.getAttribute("id"), text(e, "password")};
            }
        }
        return null;
    }


    public Map<String, String> getNames() {
        Map<String, String> names = new HashMap<>();
        for (Artist a : getArtists()) {
            names.put(a.getId(), a.getName());
        }
        NodeList nodes = load("customers.xml").getElementsByTagNameNS("*", "customer");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            names.put(e.getAttribute("id"), text(e, "username"));
        }
        return names;
    }

    public String saveProfile(String id, String bio, String guidelines, String min, String max) {
        Document doc = load("artists.xml");
        NodeList nodes = doc.getElementsByTagNameNS("*", "artist");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (e.getAttribute("id").equals(id)) {
                e.getElementsByTagNameNS("*", "bio").item(0).setTextContent(bio.trim());
                e.getElementsByTagNameNS("*", "guidelines").item(0).setTextContent(guidelines.trim());
                e.getElementsByTagNameNS("*", "minPrice").item(0).setTextContent(min.trim());
                e.getElementsByTagNameNS("*", "maxPrice").item(0).setTextContent(max.trim());
            }
        }
        return save(doc, "artists.xml");
    }


    public List<Commission> getRequests() {
        List<Commission> list = new ArrayList<>();
        NodeList nodes = load("requests.xml").getElementsByTagNameNS("*", "request");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            list.add(new Commission(e.getAttribute("id"), e.getAttribute("artist"),
                    e.getAttribute("customer"), text(e, "description"), e.getAttribute("status")));
        }
        return list;
    }

    public Commission findRequest(String id) {
        for (Commission c : getRequests()) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null;
    }

    public String addRequest(String artistId, String customerId, String description) {
        Document doc = load("requests.xml");
        Element r = doc.createElement("req:request");
        r.setAttribute("id", "r" + System.currentTimeMillis());
        r.setAttribute("artist", artistId);
        r.setAttribute("customer", customerId);
        r.setAttribute("status", "waiting");
        Element d = doc.createElement("req:description");
        d.setTextContent(description.trim());
        r.appendChild(d);
        doc.getDocumentElement().appendChild(r);
        return save(doc, "requests.xml");
    }

    public String setStatus(String id, String status) {
        Document doc = load("requests.xml");
        NodeList nodes = doc.getElementsByTagNameNS("*", "request");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (e.getAttribute("id").equals(id)) {
                e.setAttribute("status", status);
            }
        }
        return save(doc, "requests.xml");
    }

    public String removeRequest(String id) {
        Document doc = load("requests.xml");
        NodeList nodes = doc.getElementsByTagNameNS("*", "request");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (e.getAttribute("id").equals(id)) {
                e.getParentNode().removeChild(e);
                break;
            }
        }
        return save(doc, "requests.xml");
    }

    public String home() {
        TransformerFactory tf = TransformerFactory.newInstance();
        return transform(tf, new StreamSource(new File(dir, "home.xsl")), null);
    }

    public String overview(String mode) {
        try {
            TransformerFactory tf = TransformerFactory.newInstance();
            Source xsl = tf.getAssociatedStylesheet(
                    new StreamSource(new File(dir, "artists.xml")), null, null, null);
            return transform(tf, xsl, mode);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String transform(TransformerFactory tf, Source xsl, String mode) {
        try {
            Transformer t = tf.newTransformer(xsl);
            if (mode != null) {
                t.setParameter("mode", mode);
            }
            StringWriter out = new StringWriter();
            t.transform(new StreamSource(new File(dir, "artists.xml")), new StreamResult(out));
            return out.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}