<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:art="http://commissionhub.example/artists"
                exclude-result-prefixes="art">
    <xsl:output method="html"/>

    <xsl:template match="/art:artists">
        <div class="grid">
            <xsl:for-each select="art:artist">
                <a class="thumb" href="artist?id={@id}">
                    <img src="artwork/{art:works/art:file[1]}" alt="{art:name}"/>
                    <p><xsl:value-of select="art:name"/></p>
                </a>
            </xsl:for-each>
        </div>
    </xsl:template>
</xsl:stylesheet>