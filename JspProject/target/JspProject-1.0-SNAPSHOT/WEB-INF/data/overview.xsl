<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:art="http://commissionhub.example/artists"
                xmlns:req="http://commissionhub.example/requests"
                xmlns:rev="http://commissionhub.example/reviews"
                exclude-result-prefixes="art req rev">
    <xsl:output method="html"/>

    <!-- "all" or "open", the servlet sets this -->
    <xsl:param name="mode" select="'all'"/>

    <xsl:variable name="requests" select="document('requests.xml')/req:requests/req:request"/>
    <xsl:variable name="reviews" select="document('reviews.xml')/rev:reviews/rev:review"/>

    <xsl:template match="/art:artists">
        <div class="scroll">
            <table>
                <tr>
                    <th>Artist</th>
                    <th>Price range</th>
                    <th>Finished</th>
                    <th>Open requests</th>
                    <th>Average rating</th>
                </tr>
                <xsl:for-each select="art:artist">
                    <xsl:sort select="sum($reviews[@artist = current()/@id]/@rating) div count($reviews[@artist = current()/@id])"
                              data-type="number" order="descending"/>

                    <xsl:variable name="id" select="@id"/>
                    <xsl:variable name="myReviews" select="$reviews[@artist = $id]"/>
                    <xsl:variable name="open" select="count($requests[@artist = $id and @status != 'finished'])"/>

                    <xsl:if test="$mode = 'all' or $open &gt; 0">
                        <tr>
                            <td><a href="artist?id={$id}"><xsl:value-of select="art:name"/></a></td>
                            <td>
                                $<xsl:value-of select="format-number(art:minPrice, '0.00')"/> -
                                $<xsl:value-of select="format-number(art:maxPrice, '0.00')"/>
                            </td>
                            <td><xsl:value-of select="count($requests[@artist = $id and @status = 'finished'])"/></td>
                            <td><xsl:value-of select="$open"/></td>
                            <td>
                                <xsl:choose>
                                    <xsl:when test="count($myReviews) &gt; 0">
                                        <xsl:value-of select="format-number(sum($myReviews/@rating) div count($myReviews), '0.0')"/>
                                    </xsl:when>
                                    <xsl:otherwise>none yet</xsl:otherwise>
                                </xsl:choose>
                            </td>
                        </tr>
                    </xsl:if>
                </xsl:for-each>
            </table>
        </div>
    </xsl:template>
</xsl:stylesheet>