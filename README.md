# COMP5000-Group-Project - Commission Hub
## Project Overview
Phuong Nguyen and Courtney Lin

The application will be about
* For Clients: Allows prospective customers to view artist portfolio and works, including reviews from previous customers before requesting a commission.
* For Artists: Allows artists to showcase their works and get in touch with prospective customers, with guidelines displayed on their portfolio.

## Process Flow
1. Servlets (home, overview, artist, login, request or dashboard)

2. The servlet receives and processes requests. The servlet puts the result in request attributes and forwards to a JSP. The JSP only displays the data. Every page includes header.jsp and footer.jsp. The servlet reads or writes XML files in WEB-INF/data through ArtistIO.

3. After every save, hub.xml is checked against hub.dtd. hub.xml pulls in artists.xml, customers.xml, requests.xml and reviews.xml. If the data is not valid, the old file is put back and an error message is shown.

4. For homepage and artist page, the XML is turned into HTML with XSLT: home.xsl builds the picture thumbnails and overview.xsl builds the overview table.

5. After a change (send, accept, cancel, save profile) the servlet redirects, so refreshing the page does not repeat the action.

LOGIN

Login keeps the user in the session. "Remember me" saves the username in a cookie for 30 days. Artist pages are opened with the URL artist?id=a1.

REQUEST STATUS

waiting -> accepted -> in progress -> finished

Either side can cancel a request that is not finished.

LOGINS
Artists: tinydesk / pass1, brocolli / pass2
Customers: sam / pw1, kim / pw2

## Changes from our first Technical Design based on feedback
- XSD schema replaced by a DTD with ID/IDREF and our own namespaces.
- Servlets added between the forms and the XML (MVC).
- Request statuses added: waiting, accepted, in progress, finished.
- Artist Overview page added with XSLT.
- Session, remember me cookie and artist?id= URLs added.
- Commission requests are now sent from each artist's own page. The Request Hub is for tracking requests.
- Artists can accept, start and finish requests, in addition to customers cancelling them.
