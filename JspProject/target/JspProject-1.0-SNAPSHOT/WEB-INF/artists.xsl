<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html"/>
    <xsl:template match="/hub">
        <div class="grid">
            <xsl:for-each select="artists/artist">
                <a class="thumb" href="hub?action=artist&amp;id={@id}">
                    <div class="pic"><xsl:value-of select="substring(name,1,1)"/></div>
                    <h3><xsl:value-of select="name"/></h3>
                    <p>From $<xsl:value-of select="price"/></p>
                    <xsl:if test="count(reviews/review) &gt; 0">
                        <p>Rating: <xsl:value-of
                                select="format-number(sum(reviews/review/@rating) div count(reviews/review), '0.0')"/> / 5</p>
                    </xsl:if>
                </a>
            </xsl:for-each>
        </div>
    </xsl:template>
</xsl:stylesheet>