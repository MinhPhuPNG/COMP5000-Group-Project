<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:art="http://commissionhub.example/artists"
                exclude-result-prefixes="art">
    <xsl:output method="html"/>

    <xsl:template match="/art:artists">
        <div class="grid">
            <xsl:for-each select="art:artist">
                <a class="thumb" href="artist?id={@id}">
                    <img src="images/{art:works/art:file[1]}" alt="artwork"/>
                    <h3><xsl:value-of select="art:name"/></h3>
                    <p>From $<xsl:value-of select="format-number(art:minPrice, '0.00')"/></p>
                </a>
            </xsl:for-each>
        </div>
    </xsl:template>
</xsl:stylesheet>