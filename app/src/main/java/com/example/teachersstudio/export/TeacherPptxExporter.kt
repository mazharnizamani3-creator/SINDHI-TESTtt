package com.example.teachersstudio.export

import android.content.Context
import com.example.teachersstudio.data.SlideDeck
import com.example.teachersstudio.data.StudioLanguage
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Pure-Kotlin OOXML (.pptx) exporter — zero third-party dependencies.
 * Generates valid PowerPoint presentations with Emerald & Gold headers, bullets,
 * diagram suggestions, and real speaker notes slides.
 */
object TeacherPptxExporter {
    const val MIME_PPTX = "application/vnd.openxmlformats-officedocument.presentationml.presentation"

    private fun xmlEscape(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    fun exportSlideDeckPptx(context: Context, deck: SlideDeck): Result<File> {
        return try {
            val isRtl = StudioLanguage.fromCode(deck.languageCode).isRtl
            val dir = File(context.cacheDir, "teacher_exports").apply { mkdirs() }
            val cleanName = deck.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(40)
                .ifBlank { "presentation" }
            val outFile = File(dir, "${cleanName}_${System.currentTimeMillis()}.pptx")

            val totalSlides = 1 + deck.slides.size
            ZipOutputStream(FileOutputStream(outFile)).use { zip ->
                fun put(path: String, xml: String) {
                    zip.putNextEntry(ZipEntry(path))
                    zip.write(xml.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }

                put("[Content_Types].xml", contentTypesXml(totalSlides))
                put("_rels/.rels", rootRelsXml())
                put("ppt/presentation.xml", presentationXml(totalSlides))
                put("ppt/_rels/presentation.xml.rels", presentationRelsXml(totalSlides))
                put("ppt/theme/theme1.xml", themeXml())
                put("ppt/slideMasters/slideMaster1.xml", slideMasterXml())
                put("ppt/slideMasters/_rels/slideMaster1.xml.rels", slideMasterRelsXml())
                put("ppt/slideLayouts/slideLayout1.xml", slideLayoutXml())
                put("ppt/slideLayouts/_rels/slideLayout1.xml.rels", slideLayoutRelsXml())

                // Slide 1: Cover
                put("ppt/slides/slide1.xml", coverSlideXml(deck.title, deck.subtitle, isRtl))
                put("ppt/slides/_rels/slide1.xml.rels", slideRelsXml(notesIndex = null))

                // Content slides
                deck.slides.forEachIndexed { idx, slide ->
                    val sNum = idx + 2
                    put(
                        "ppt/slides/slide$sNum.xml",
                        contentSlideXml(
                            index = idx + 1,
                            title = slide.title,
                            bullets = slide.bullets,
                            diagram = slide.diagramSuggestion,
                            isRtl = isRtl
                        )
                    )
                    put("ppt/slides/_rels/slide$sNum.xml.rels", slideRelsXml(notesIndex = sNum))
                    put(
                        "ppt/notesSlides/notesSlide$sNum.xml",
                        notesSlideXml(slide.speakerNotes.ifBlank { slide.diagramSuggestion }, isRtl)
                    )
                    put(
                        "ppt/notesSlides/_rels/notesSlide$sNum.xml.rels",
                        notesSlideRelsXml(sNum)
                    )
                }
            }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun contentTypesXml(totalSlides: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        append("""<Default Extension="xml" ContentType="application/xml"/>""")
        append("""<Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>""")
        append("""<Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>""")
        append("""<Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>""")
        append("""<Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>""")
        for (i in 1..totalSlides) {
            append("""<Override PartName="/ppt/slides/slide$i.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>""")
            if (i >= 2) {
                append("""<Override PartName="/ppt/notesSlides/notesSlide$i.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.notesSlide+xml"/>""")
            }
        }
        append("""</Types>""")
    }

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
</Relationships>"""

    private fun presentationXml(totalSlides: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">""")
        append("""<p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId1"/></p:sldMasterIdLst>""")
        append("""<p:sldIdLst>""")
        for (i in 1..totalSlides) {
            append("""<p:sldId id="${255 + i}" r:id="rId${i + 2}"/>""")
        }
        append("""</p:sldIdLst>""")
        append("""<p:sldSz cx="12192000" cy="6858000"/>""")
        append("""<p:notesSz cx="6858000" cy="9144000"/>""")
        append("""</p:presentation>""")
    }

    private fun presentationRelsXml(totalSlides: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        append("""<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>""")
        append("""<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="theme/theme1.xml"/>""")
        for (i in 1..totalSlides) {
            append("""<Relationship Id="rId${i + 2}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide$i.xml"/>""")
        }
        append("""</Relationships>""")
    }

    private fun themeXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="SmartSindh">
  <a:themeElements>
    <a:clrScheme name="SmartSindh">
      <a:dk1><a:srgbClr val="202B27"/></a:dk1>
      <a:lt1><a:srgbClr val="F7F3E9"/></a:lt1>
      <a:dk2><a:srgbClr val="0B4F3A"/></a:dk2>
      <a:lt2><a:srgbClr val="EDE6D6"/></a:lt2>
      <a:accent1><a:srgbClr val="0B4F3A"/></a:accent1>
      <a:accent2><a:srgbClr val="D4AF37"/></a:accent2>
      <a:accent3><a:srgbClr val="A94339"/></a:accent3>
      <a:accent4><a:srgbClr val="12664C"/></a:accent4>
      <a:accent5><a:srgbClr val="1E56A0"/></a:accent5>
      <a:accent6><a:srgbClr val="53635D"/></a:accent6>
      <a:hlink><a:srgbClr val="0B4F3A"/></a:hlink>
      <a:folHlink><a:srgbClr val="A94339"/></a:folHlink>
    </a:clrScheme>
    <a:fontScheme name="SmartSindh"><a:majorFont><a:latin typeface="Calibri"/></a:majorFont><a:minorFont><a:latin typeface="Calibri"/></a:minorFont></a:fontScheme>
    <a:fmtScheme name="SmartSindh"><a:fillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:fillStyleLst><a:lnStyleLst><a:ln><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln></a:lnStyleLst><a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst><a:bgFillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:bgFillStyleLst></a:fmtScheme>
  </a:themeElements>
</a:theme>"""

    private fun slideMasterXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld>
  <p:clrMap bg1="lt1" tx1="dk1" bg2="lt2" tx2="dk2" accent1="accent1" accent2="accent2" accent3="accent3" accent4="accent4" accent5="accent5" accent6="accent6" hlink="hlink" folHlink="folHlink"/>
  <p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst>
</p:sldMaster>"""

    private fun slideMasterRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/>
</Relationships>"""

    private fun slideLayoutXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="blank">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld>
</p:sldLayout>"""

    private fun slideLayoutRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/>
</Relationships>"""

    private fun slideRelsXml(notesIndex: Int?): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        append("""<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>""")
        if (notesIndex != null) {
            append("""<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/notesSlide" Target="../notesSlides/notesSlide$notesIndex.xml"/>""")
        }
        append("""</Relationships>""")
    }

    private fun rectShape(id: Int, name: String, x: Long, y: Long, cx: Long, cy: Long, hex: String): String =
        """<p:sp><p:nvSpPr><p:cNvPr id="$id" name="$name"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="$x" y="$y"/><a:ext cx="$cx" cy="$cy"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val="$hex"/></a:solidFill><a:ln><a:noFill/></a:ln></p:spPr></p:sp>"""

    private fun textBox(
        id: Int,
        name: String,
        x: Long,
        y: Long,
        cx: Long,
        cy: Long,
        paragraphs: List<String>,
        sizeHundredths: Int,
        hex: String,
        bold: Boolean = false,
        align: String = "l",
        isRtl: Boolean = false
    ): String = buildString {
        val rtlAttr = if (isRtl) """ rtl="1"""" else ""
        append("""<p:sp><p:nvSpPr><p:cNvPr id="$id" name="$name"/><p:cNvSpPr txBox="1"/><p:nvPr/></p:nvSpPr>""")
        append("""<p:spPr><a:xfrm><a:off x="$x" y="$y"/><a:ext cx="$cx" cy="$cy"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></p:spPr>""")
        append("""<p:txBody><a:bodyPr wrap="square"/><a:lstStyle/>""")
        paragraphs.forEach { p ->
            append("""<a:p><a:pPr algn="$align"$rtlAttr/><a:r><a:rPr lang="en-US" sz="$sizeHundredths"${if (bold) """ b="1"""" else ""}><a:solidFill><a:srgbClr val="$hex"/></a:solidFill></a:rPr><a:t>${xmlEscape(p)}</a:t></a:r></a:p>""")
        }
        append("""</p:txBody></p:sp>""")
    }

    private fun coverSlideXml(title: String, subtitle: String, isRtl: Boolean): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:bg><p:bgPr><a:solidFill><a:srgbClr val="0B4F3A"/></a:solidFill></p:bgPr></p:bg>
    <p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/>
      ${rectShape(2, "GoldBarBottom", 0, 6550000, 12192000, 308000, "D4AF37")}
      ${textBox(3, "Title", 760000, 1950000, 10672000, 1700000, listOf(title), 4000, "FFFFFF", bold = true, align = "ctr", isRtl = isRtl)}
      ${textBox(4, "Subtitle", 1100000, 3650000, 9992000, 1100000, listOf(subtitle), 2200, "EBD06B", bold = false, align = "ctr", isRtl = isRtl)}
      ${textBox(5, "Footer", 760000, 5950000, 10672000, 420000, listOf("Smart Sindh • AI Teachers Studio"), 1400, "D6EDE4", bold = false, align = "ctr")}
    </p:spTree>
  </p:cSld>
</p:sld>"""

    private fun contentSlideXml(
        index: Int,
        title: String,
        bullets: List<String>,
        diagram: String,
        isRtl: Boolean
    ): String {
        val align = if (isRtl) "r" else "l"
        val bulletLines = bullets.map { "• $it" }
        val diagBox = if (diagram.isNotBlank()) {
            textBox(5, "DiagramNote", 685800, 5600000, 10820400, 860000, listOf("Visual / Diagram: $diagram"), 1500, "A94339", bold = true, align = align, isRtl = isRtl)
        } else ""
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:bg><p:bgPr><a:solidFill><a:srgbClr val="F7F3E9"/></a:solidFill></p:bgPr></p:bg>
    <p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/>
      ${rectShape(2, "TopBar", 0, 0, 12192000, 1143000, "0B4F3A")}
      ${rectShape(3, "GoldAccent", 0, 1143000, 12192000, 76200, "D4AF37")}
      ${textBox(4, "SlideTitle", 685800, 260000, 10820400, 680000, listOf("$index. $title"), 2600, "FFFFFF", bold = true, align = align, isRtl = isRtl)}
      ${textBox(6, "Bullets", 685800, 1520000, 10820400, 3900000, bulletLines, 2000, "202B27", bold = false, align = align, isRtl = isRtl)}
      $diagBox
    </p:spTree>
  </p:cSld>
</p:sld>"""
    }

    private fun notesSlideXml(notes: String, isRtl: Boolean): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:notes xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/>
    ${textBox(2, "Notes", 457200, 457200, 5943600, 8229600, listOf(notes), 1400, "202B27", align = if (isRtl) "r" else "l", isRtl = isRtl)}
  </p:spTree></p:cSld>
</p:notes>"""

    private fun notesSlideRelsXml(slideNum: Int): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="../slides/slide$slideNum.xml"/>
</Relationships>"""
}
