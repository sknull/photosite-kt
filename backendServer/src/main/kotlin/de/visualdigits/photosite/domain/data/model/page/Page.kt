package de.visualdigits.photosite.domain.data.model.page

import de.visualdigits.photosite.domain.data.model.common.Language
import de.visualdigits.photosite.domain.data.model.common.Translation
import de.visualdigits.photosite.domain.data.model.page.content.Content
import de.visualdigits.photosite.domain.data.model.photosite.NavigationEntry
import org.apache.commons.text.StringEscapeUtils
import java.io.File
import java.time.OffsetDateTime
import java.util.UUID

data class Page(
    val id: UUID? = null,
    var icon: String? = null,
    val content: Content = Content(),
    val translations: List<Translation> = listOf(),
    var level: Int = 0,
    var directory: File? = null,
    var name: String = "",
    var path: String = "/",
    var ariaName: String = "",
    var parentPath: String = "",
    var parent: Page? = null,
    var children: MutableList<Page> = mutableListOf(),
    var lastModified: OffsetDateTime? = null
) {
    val translationsMap: Map<Language, Translation> = translations.associateBy { t -> t.lang }

    companion object {

        fun mainNaviHtml(
            page: Page,
            navigationEntry: NavigationEntry,
            locale: Language,
            currentPage: Page,
            theme: String
        ): String {
            val name = navigationEntry.translationsMap[locale]?.name
            val html = StringBuilder()
            val childAriaName = if (page.children.isNotEmpty()) " aria-activedescendant=\"${page.children.firstOrNull()?.ariaName}-item\"" else ""

            html
                .append("                        <span class=\"sidebar-title\">$name</span>\n")
                .append("                        <ul id=\"main-navigation-box\" role=\"navigation\" itemscope itemtype=\"https://schema.org/BreadcrumbList\" class=\"toplevel\"$childAriaName>\n")

            appendChildPages(
                theme = theme,
                currentPage = currentPage,
                page = page,
                locale = locale,
                indent = "                            ",
                html = html
            )

            html.append("                        </ul>\n")

            return html.toString()
        }

        fun subNaviHtml(
            page: Page,
            locale: Language,
            currentPage: Page,
            theme: String,
            level: Int? = null,
            rolePrefix: String
        ): String {
            val name = page.translationsMap[locale]?.name
            val html = StringBuilder()

            html
                .append("\n          <div id=\"$rolePrefix-wrapper\"> <!-- $name - start -->\n")
                .append("              <span class=\"sidebar-title\">$name</span>\n")
                .append("              <ul id=\"$rolePrefix-box\" role=\"navigation\" itemscope itemtype=\"https://schema.org/BreadcrumbList\" class=\"toplevel\" aria-activedescendant=\"$rolePrefix-1-item\">\n")

            val numberOfPages = page.children.size
            page.children.forEachIndexed { index, page ->
                val clazz = determineStyleClass(page, currentPage)
                val html1 = StringBuilder()
                    .append("                  <li id=\"$rolePrefix-${index + 1}-item\" class=\"$clazz\" itemprop=\"itemListElement\" itemscope itemtype=\"https://schema.org/ListItem\" aria-posinset=\"${index + 1}\" aria-setsize=\"$numberOfPages\">\n")
                    .append(pageLink(
                        naviName = "subnavi",
                        page = page,
                        theme = theme,
                        locale = locale,
                        indent = "                      ",
                        level = level,
                        mainNavi = false
                    ))
                    .append("                      <meta itemprop=\"position\" content=\"${index + 1}\"/>")
                    .append("                  </li>\n")
                html.append(html1)
            }

            html
                .append("              </ul>\n")
                .append("          </div> <!-- $name - end -->\n      ")
            return html.toString()
        }

        private fun appendChildPages(
            theme: String,
            currentPage: Page,
            page: Page,
            locale: Language,
            indent: String,
            html: StringBuilder,
            children: List<Page> = page.children
        ) {
            val numberOfChildren = children.size
            children.forEachIndexed { index, child ->
                val clazz = determineStyleClass(child, currentPage)
                val childAriaName1 = if (child.children.isNotEmpty()) " aria-activedescendant=\"${child.ariaName}-box\"" else ""
                val html1 = StringBuilder("$indent<li id=\"${child.ariaName}-item\" class=\"$clazz\" itemprop=\"itemListElement\" itemscope itemtype=\"https://schema.org/ListItem\" aria-posinset=\"${index + 1}\" aria-setsize=\"$numberOfChildren\"$childAriaName1>\n")
                    .append(pageLink(
                        naviName = "mainnavi",
                        page = child,
                        theme = theme,
                        locale = locale,
                        indent = "$indent    ",
                        mainNavi = true
                    ))

                if (child.children.isNotEmpty()) {
                    val subFolders = child.children.filter { c -> c.children.isNotEmpty() }
                    val subPages = child.children.filter { c -> c.children.isEmpty() }
                    val childAriaName2 = if (subFolders.isNotEmpty()) {
                        " aria-activedescendant=\"${subFolders.first().ariaName}-item\""
                    } else if (subPages.isNotEmpty()) {
                        " aria-activedescendant=\"${subPages.first().ariaName}-item\""
                    } else {
                        ""
                    }
                    html1.append("$indent    <ul id=\"${child.ariaName}-box\" itemscope itemprop=\"folder\" role=\"navigation\"$childAriaName2>\n")
                    appendChildPages(theme, currentPage, child, locale, "$indent        ", html1, subFolders)
                    appendChildPages(theme, currentPage, child, locale, "$indent        ", html1, subPages)
                    html1.append("$indent    </ul>\n")
                }
                html1.append("$indent    <meta itemprop=\"position\" content=\"${index + 1}\"/>\n")
                html1.append("$indent</li>\n")
                html.append(html1)
            }
        }

        private fun pageLink(
            naviName: String,
            page: Page,
            theme: String,
            locale: Language,
            indent: String? = "",
            level: Int? = null,
            mainNavi: Boolean
        ): String {
            val html = StringBuilder()
            val href = StringEscapeUtils.escapeHtml4("/pagetree/${page.path}")
            val id = "$naviName${href.replace("/", "-")}"
            html.append("$indent<a itemscope itemtype=\"https://schema.org/WebPage\" itemprop=\"item\" id=\"$id\" itemid=\"$id\" href=\"$href?lang=$locale&\" style=\"padding-left: ${10 + (level?:page.level) * 10}px;\">")
                .append("<div class=\"nav-item\">")
            if (page.icon != null) {
                html.append("<div class=\"nav-icon\" itemprop=\"image\"><img src=\"/resources/themes/$theme/images/icons/${page.icon}.svg\" alt=\"\"/></div>")
            } else if (mainNavi) {
                html.append("<div class=\"nav-icon\" itemprop=\"image\"><img src=\"/resources/themes/$theme/images/icons/page.svg\" alt=\"\"/></div>")
            }
            html.append("<div class=\"nav-text\" itemprop=\"name\">${page.translationsMap[locale]?.name?:page.name}</div>")
                .append("</div>")
                .append("</a>\n")

            return html.toString()
        }

        private fun determineStyleClass(page: Page, currentPage: Page): String {
            val pagePath: String = page.path
            val currentPagePath = currentPage.path
            val isFolder: Boolean = page.children.isNotEmpty()
            val isCurrent = pagePath == currentPagePath
            val inCurrentPath = currentPagePath.contains(pagePath)
            var clazz = if (isFolder) "folder" else "page"
            if (isCurrent) {
                clazz += " current"
            } else if (inCurrentPath) {
                clazz += " parent"
                if (page.parent == null) {
                    clazz += " ancestor"
                }
            }
            return clazz
        }
    }

    override fun toString(): String {
        return "${"  ".repeat(level)}$ariaName:$name [${path}]\n${children.joinToString("") { it.toString() }}"
    }

    fun path(locale: Language? = null): String = rootLine().drop(1).joinToString("/") { p ->
        locale?.let { l -> p.translationsMap[l]?.name }?:p.name
    }

    fun rootPage(): Page? {
        val rootLine = rootLine()
        return rootLine.firstOrNull()
    }

    fun rootLine(rootLine: MutableList<Page> = mutableListOf()): List<Page> {
        rootLine.addFirst(this)
        parent?.also { p -> p.rootLine(rootLine) }

        return rootLine
    }
}
