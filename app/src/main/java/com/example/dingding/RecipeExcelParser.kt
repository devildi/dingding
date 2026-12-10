package com.example.dingding

import android.content.Context
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.time.LocalDate
import java.util.zip.ZipFile

data class RecipeCategoryGroup(
    val category: String,
    val items: List<String>
)

data class DailyRecipe(
    val breakfast: List<RecipeCategoryGroup> = emptyList(),
    val lunch: List<RecipeCategoryGroup> = emptyList()
) {
    fun isEmpty(): Boolean = breakfast.isEmpty() && lunch.isEmpty()
}

object RecipeExcelParser {

    private enum class MealType {
        BREAKFAST,
        LUNCH,
        DINNER
    }

    private data class SheetInfo(
        val name: String,
        val entryPath: String
    )

    fun parse(context: Context, uri: Uri, fallbackYear: Int): Map<LocalDate, DailyRecipe>? {
        val tempFile = File(context.cacheDir, "temp_recipe_${System.currentTimeMillis()}.xlsx")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            return parseXlsxFile(tempFile, fallbackYear)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private fun parseXlsxFile(file: File, fallbackYear: Int): Map<LocalDate, DailyRecipe>? {
        return runCatching {
            val zipFile = ZipFile(file)
            try {
                val sharedStrings = readSharedStrings(zipFile)
                val sheets = resolveSheets(zipFile)
                if (sheets.isEmpty()) return null

                // date -> category -> LinkedHashSet<dish>
                val breakfastAcc = linkedMapOf<LocalDate, LinkedHashMap<String, LinkedHashSet<String>>>()
                val lunchAcc = linkedMapOf<LocalDate, LinkedHashMap<String, LinkedHashSet<String>>>()

                for (sheet in sheets) {
                    val sheetEntry = zipFile.getEntry(sheet.entryPath) ?: continue
                    val rows = readSheetRowsWithMerges(zipFile, sheetEntry, sharedStrings)
                    if (rows.isEmpty()) continue

                    parseSingleSheet(
                        sheetName = sheet.name,
                        rows = rows,
                        fallbackYear = fallbackYear,
                        breakfastAcc = breakfastAcc,
                        lunchAcc = lunchAcc
                    )
                }

                val allDates = (breakfastAcc.keys + lunchAcc.keys).toSortedSet()
                if (allDates.isEmpty()) return null

                val result = linkedMapOf<LocalDate, DailyRecipe>()
                for (date in allDates) {
                    val breakfastGroups = sortCategoryGroups(
                        groups = breakfastAcc[date]?.mapNotNull { (cat, dishes) ->
                            val list = dishes.toList()
                            if (list.isEmpty()) null else RecipeCategoryGroup(cat, list)
                        } ?: emptyList(),
                        priorityOrder = listOf("中式面食", "面食", "汤粥类", "汤粥", "特色", "凉菜")
                    )

                    val lunchGroups = sortCategoryGroups(
                        groups = lunchAcc[date]?.mapNotNull { (cat, dishes) ->
                            val list = dishes.toList()
                            if (list.isEmpty()) null else RecipeCategoryGroup(cat, list)
                        } ?: emptyList(),
                        priorityOrder = listOf("荤菜", "炖菜", "素菜", "凉菜", "特色", "汤羹", "汤类")
                    )

                    val daily = DailyRecipe(breakfast = breakfastGroups, lunch = lunchGroups)
                    if (!daily.isEmpty()) {
                        result[date] = daily
                    }
                }

                result.takeIf { it.isNotEmpty() }
            } finally {
                zipFile.close()
            }
        }.getOrNull()
    }

    private fun parseSingleSheet(
        sheetName: String,
        rows: List<Map<String, String>>,
        fallbackYear: Int,
        breakfastAcc: MutableMap<LocalDate, LinkedHashMap<String, LinkedHashSet<String>>>,
        lunchAcc: MutableMap<LocalDate, LinkedHashMap<String, LinkedHashSet<String>>>
    ) {
        var baseYear = fallbackYear
        var baseMonth: Int? = null

        // 先扫描前几行标题提取年份与起始月份，例如“职工食堂2026.12.7-12.13早餐菜谱”
        for (row in rows.take(5)) {
            val joined = row.values.joinToString(" ")
            val ym = extractBannerYearMonth(joined)
            if (ym != null) {
                baseYear = ym.first
                baseMonth = ym.second
                break
            }
        }

        var currentSectionMeal: MealType? = when {
            sheetName.contains("早") && !sheetName.contains("午") -> MealType.BREAKFAST
            sheetName.contains("午") -> MealType.LUNCH
            sheetName.contains("晚") && !sheetName.contains("午") -> MealType.DINNER
            else -> null
        }

        var activeDateColumns: Map<String, LocalDate> = emptyMap()
        var minDateColIndex = Int.MAX_VALUE

        for (row in rows) {
            // 1. 检测该行是否为日期表头行（至少包含 2 个有效日期单元格，例如“星期一（12.7）”..“星期日（12.13）”）
            val parsedDatesInRow = linkedMapOf<String, LocalDate>()
            for ((col, cellVal) in row) {
                val d = parseHeaderDate(cellVal, baseYear, baseMonth)
                if (d != null) {
                    parsedDatesInRow[col] = d
                }
            }
            if (parsedDatesInRow.size >= 2) {
                activeDateColumns = parsedDatesInRow
                minDateColIndex = parsedDatesInRow.keys.minOfOrNull { colToIndex(it) } ?: 1
                continue
            }

            // 2. 检测该行是否为分栏大标题行（如“职工食堂2026.12.7-12.13早餐菜谱”、“...午餐菜谱”、“...晚餐菜谱”）
            val nonBlankEntries = row.entries.filter { it.value.isNotBlank() }
            if (nonBlankEntries.isEmpty()) continue
            val bannerCandidate = nonBlankEntries.joinToString(" ") { it.value.trim() }
            if (nonBlankEntries.size <= 2 && (bannerCandidate.contains("菜谱") || bannerCandidate.contains("早餐") && bannerCandidate.length > 6 || bannerCandidate.contains("午餐") && bannerCandidate.length > 6 || bannerCandidate.contains("晚餐") && bannerCandidate.length > 6)) {
                extractBannerYearMonth(bannerCandidate)?.let { (y, m) ->
                    baseYear = y
                    baseMonth = m
                }
                when {
                    bannerCandidate.contains("早餐") -> {
                        currentSectionMeal = MealType.BREAKFAST
                        continue
                    }
                    bannerCandidate.contains("晚餐") && !bannerCandidate.contains("午餐") -> {
                        currentSectionMeal = MealType.DINNER
                        continue
                    }
                    bannerCandidate.contains("午餐") -> {
                        currentSectionMeal = MealType.LUNCH
                        continue
                    }
                }
            }

            if (activeDateColumns.isEmpty()) continue

            // 3. 解析左侧标签列（品类列 / 餐次列，位于日期列左侧的所有列）
            val labelTexts = row.entries
                .filter { colToIndex(it.key) < minDateColIndex && it.value.isNotBlank() }
                .sortedBy { colToIndex(it.key) }
                .map { normalizeLabel(it.value) }
                .filter { it.isNotEmpty() }

            if (labelTexts.any { it.contains("品类") && it.contains("日期") }) continue

            // 去掉盒饭部分：只要左侧任一标签包含“盒饭”，整行跳过
            if (labelTexts.any { it.contains("盒饭") }) continue

            // 判断本行归属餐次（兼容早餐表末尾附带“午餐 | 凉菜”行的情况）
            val rowMeal: MealType? = when {
                labelTexts.any { it == "晚餐" || it.startsWith("晚餐") } -> MealType.DINNER
                labelTexts.any { it == "午餐" || it.startsWith("午餐") } -> MealType.LUNCH
                labelTexts.any { it == "早餐" || it.startsWith("早餐") } -> MealType.BREAKFAST
                else -> currentSectionMeal
            }

            // 只保留早餐和午餐，晚餐跳过
            if (rowMeal != MealType.BREAKFAST && rowMeal != MealType.LUNCH) continue

            val category = labelTexts.lastOrNull { it != "早餐" && it != "午餐" && it != "晚餐" } ?: "其他"

            val targetAcc = if (rowMeal == MealType.BREAKFAST) breakfastAcc else lunchAcc

            // 4. 提取各日期列中的菜名
            for ((col, date) in activeDateColumns) {
                val rawDish = row[col] ?: continue
                val dish = normalizeDishText(rawDish)
                if (dish.isEmpty() || dish == "/" || dish == "-" || dish == "—" || dish == "无") continue

                val catMap = targetAcc.getOrPut(date) { linkedMapOf() }
                val dishSet = catMap.getOrPut(category) { linkedSetOf() }
                dishSet.add(dish)
            }
        }
    }

    private fun sortCategoryGroups(
        groups: List<RecipeCategoryGroup>,
        priorityOrder: List<String>
    ): List<RecipeCategoryGroup> {
        return groups.sortedWith(
            compareBy { group ->
                val idx = priorityOrder.indexOfFirst { group.category.contains(it) || it.contains(group.category) }
                if (idx >= 0) idx else Int.MAX_VALUE
            }
        )
    }

    private fun normalizeLabel(raw: String): String {
        return raw.replace(Regex("[\\s\\u00A0\\u3000\\u200B\\uFEFF]+"), "").trim()
    }

    private fun normalizeDishText(raw: String): String {
        return raw
            .replace(Regex("[\\r\\n\\t\\u00A0\\u3000]+"), " ")
            .replace(Regex(" {2,}"), " ")
            .replace(Regex(" +([（(])"), "$1")
            .trim()
    }

    private fun extractBannerYearMonth(text: String): Pair<Int, Int?>? {
        val ymMatch = Regex("(20\\d{2})\\s*[年./-]\\s*(\\d{1,2})").find(text)
        if (ymMatch != null) {
            val year = ymMatch.groupValues[1].toIntOrNull()
            val month = ymMatch.groupValues[2].toIntOrNull()
            if (year != null) {
                return year to month?.takeIf { it in 1..12 }
            }
        }
        val yMatch = Regex("(20\\d{2})").find(text)
        if (yMatch != null) {
            val year = yMatch.groupValues[1].toIntOrNull()
            if (year != null) return year to null
        }
        return null
    }

    private fun parseHeaderDate(cellValue: String, baseYear: Int, baseMonth: Int?): LocalDate? {
        val trimmed = cellValue.trim()
        if (trimmed.isEmpty()) return null
        // 避免将整行范围标题（如“2026.12.7-12.13早餐菜谱”）误识别为单个日期列
        if (trimmed.contains("菜谱")) return null

        // 1. Excel 日期序列号
        val serial = trimmed.toLongOrNull() ?: trimmed.toDoubleOrNull()?.toLong()
        if (serial != null && serial in 30000..80000) {
            return runCatching { LocalDate.of(1899, 12, 30).plusDays(serial) }.getOrNull()
        }

        // 2. 含完整年份的日期，如 2026.12.7 / 2026-12-07 / 2026年12月7日
        val fullMatch = Regex("(20\\d{2})\\s*[年./-]\\s*(\\d{1,2})\\s*[月./-]\\s*(\\d{1,2})\\s*日?").find(trimmed)
        if (fullMatch != null) {
            val y = fullMatch.groupValues[1].toIntOrNull()
            val m = fullMatch.groupValues[2].toIntOrNull()
            val d = fullMatch.groupValues[3].toIntOrNull()
            if (y != null && m != null && d != null) {
                return runCatching { LocalDate.of(y, m, d) }.getOrNull()
            }
        }

        // 3. 月.日 / 月-日 / 月/日 / X月X日（例如“星期一（12.7）”）
        val mdMatch = Regex("(?<!\\d)(\\d{1,2})\\s*[月./-]\\s*(\\d{1,2})\\s*日?(?!\\d)").find(trimmed)
        if (mdMatch != null) {
            val m = mdMatch.groupValues[1].toIntOrNull() ?: return null
            val d = mdMatch.groupValues[2].toIntOrNull() ?: return null
            if (m in 1..12 && d in 1..31) {
                val resolvedYear = when {
                    baseMonth == 12 && m == 1 -> baseYear + 1
                    baseMonth == 1 && m == 12 -> baseYear - 1
                    else -> baseYear
                }
                return runCatching { LocalDate.of(resolvedYear, m, d) }.getOrNull()
            }
        }

        return null
    }

    private fun readSharedStrings(zipFile: ZipFile): List<String> {
        val sharedStrings = mutableListOf<String>()
        val sstEntry = zipFile.getEntry("xl/sharedStrings.xml") ?: return sharedStrings
        zipFile.getInputStream(sstEntry).use { input ->
            val parser = Xml.newPullParser()
            parser.setInput(input, "UTF-8")
            var event = parser.eventType
            var inSi = false
            var inT = false
            var inRPh = false
            val curStr = StringBuilder()
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "si" -> {
                                inSi = true
                                curStr.clear()
                            }
                            "rPh" -> inRPh = true
                            "t" -> if (!inRPh) inT = true
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inSi && inT && !inRPh) {
                            curStr.append(parser.text)
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        when (parser.name) {
                            "t" -> inT = false
                            "rPh" -> inRPh = false
                            "si" -> {
                                inSi = false
                                sharedStrings.add(curStr.toString())
                            }
                        }
                    }
                }
                event = parser.next()
            }
        }
        return sharedStrings
    }

    private fun resolveSheets(zipFile: ZipFile): List<SheetInfo> {
        val relMap = mutableMapOf<String, String>()
        val relsEntry = zipFile.getEntry("xl/_rels/workbook.xml.rels")
        if (relsEntry != null) {
            zipFile.getInputStream(relsEntry).use { input ->
                val parser = Xml.newPullParser()
                parser.setInput(input, "UTF-8")
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "Relationship") {
                        val id = parser.getAttributeValue(null, "Id") ?: ""
                        val target = parser.getAttributeValue(null, "Target") ?: ""
                        if (id.isNotEmpty() && target.isNotEmpty()) {
                            val normalized = when {
                                target.startsWith("/xl/") -> target.removePrefix("/")
                                target.startsWith("xl/") -> target
                                else -> "xl/${target.removePrefix("/")}"
                            }
                            relMap[id] = normalized
                        }
                    }
                    event = parser.next()
                }
            }
        }

        val sheets = mutableListOf<SheetInfo>()
        val workbookEntry = zipFile.getEntry("xl/workbook.xml")
        if (workbookEntry != null) {
            zipFile.getInputStream(workbookEntry).use { input ->
                val parser = Xml.newPullParser()
                parser.setInput(input, "UTF-8")
                var event = parser.eventType
                var sheetIndex = 0
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "sheet") {
                        sheetIndex++
                        val name = parser.getAttributeValue(null, "name") ?: "Sheet$sheetIndex"
                        var rId: String? = null
                        for (i in 0 until parser.attributeCount) {
                            val attrName = parser.getAttributeName(i)
                            if (attrName == "id" || attrName.endsWith(":id")) {
                                rId = parser.getAttributeValue(i)
                                break
                            }
                        }
                        val path = (rId?.let { relMap[it] }) ?: "xl/worksheets/sheet$sheetIndex.xml"
                        if (zipFile.getEntry(path) != null) {
                            sheets.add(SheetInfo(name, path))
                        }
                    }
                    event = parser.next()
                }
            }
        }

        if (sheets.isNotEmpty()) return sheets

        // Fallback
        return zipFile.entries().asSequence()
            .filter { it.name.startsWith("xl/worksheets/") && it.name.endsWith(".xml") }
            .sortedBy { it.name }
            .mapIndexed { idx, entry -> SheetInfo("Sheet${idx + 1}", entry.name) }
            .toList()
    }

    private fun readSheetRowsWithMerges(
        zipFile: ZipFile,
        sheetEntry: java.util.zip.ZipEntry,
        sharedStrings: List<String>
    ): List<Map<String, String>> {
        val rowsByNum = linkedMapOf<Int, MutableMap<String, String>>()
        val mergeRanges = mutableListOf<String>()
        var autoRowCounter = 0

        zipFile.getInputStream(sheetEntry).use { input ->
            val parser = Xml.newPullParser()
            parser.setInput(input, "UTF-8")
            var event = parser.eventType
            var currentRowNum = 0
            var currentRef = ""
            var currentType = ""
            val currentVal = StringBuilder()
            var inV = false
            var inT = false
            var inRPh = false
            var currentRow = mutableMapOf<String, String>()

            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "row" -> {
                                autoRowCounter++
                                currentRowNum = parser.getAttributeValue(null, "r")?.toIntOrNull() ?: autoRowCounter
                                currentRow = mutableMapOf()
                            }
                            "c" -> {
                                currentRef = parser.getAttributeValue(null, "r") ?: ""
                                currentType = parser.getAttributeValue(null, "t") ?: ""
                                currentVal.clear()
                            }
                            "rPh" -> inRPh = true
                            "v" -> inV = true
                            "t" -> if (!inRPh) inT = true
                            "mergeCell" -> {
                                val ref = parser.getAttributeValue(null, "ref")
                                if (!ref.isNullOrBlank()) {
                                    mergeRanges.add(ref)
                                }
                            }
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if ((inV || inT) && !inRPh) {
                            currentVal.append(parser.text)
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        when (parser.name) {
                            "v" -> inV = false
                            "t" -> inT = false
                            "rPh" -> inRPh = false
                            "c" -> {
                                val col = currentRef.filter { it.isLetter() }
                                val rawText = currentVal.toString()
                                val resolved = if (currentType == "s") {
                                    val idx = rawText.toIntOrNull()
                                    if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else rawText
                                } else {
                                    rawText
                                }
                                if (col.isNotEmpty() && resolved.isNotEmpty()) {
                                    currentRow[col] = resolved
                                }
                            }
                            "row" -> {
                                rowsByNum[currentRowNum] = currentRow
                            }
                        }
                    }
                }
                event = parser.next()
            }
        }

        // 填充纵向合并单元格（例如 A3:A15="早餐"、B3:B8="中式面食"、A15:A18="盒饭"）
        for (range in mergeRanges) {
            val parts = range.split(":")
            if (parts.size != 2) continue
            val startCol = parts[0].filter { it.isLetter() }
            val endCol = parts[1].filter { it.isLetter() }
            val startRow = parts[0].filter { it.isDigit() }.toIntOrNull() ?: continue
            val endRow = parts[1].filter { it.isDigit() }.toIntOrNull() ?: continue

            val topVal = rowsByNum[startRow]?.get(startCol)
            if (topVal.isNullOrBlank()) continue

            if (startCol == endCol && endRow > startRow) {
                for (rNum in (startRow + 1)..endRow) {
                    val targetRow = rowsByNum.getOrPut(rNum) { mutableMapOf() }
                    if (targetRow[startCol].isNullOrBlank()) {
                        targetRow[startCol] = topVal
                    }
                }
            } else if (startRow == endRow && startCol != "A" && colToIndex(endCol) > colToIndex(startCol)) {
                for (cIdx in (colToIndex(startCol) + 1)..colToIndex(endCol)) {
                    val cName = indexToCol(cIdx)
                    val targetRow = rowsByNum.getOrPut(startRow) { mutableMapOf() }
                    if (targetRow[cName].isNullOrBlank()) {
                        targetRow[cName] = topVal
                    }
                }
            }
        }

        return rowsByNum.entries.sortedBy { it.key }.map { it.value }
    }

    private fun colToIndex(col: String): Int {
        var index = 0
        for (ch in col.uppercase()) {
            if (ch in 'A'..'Z') {
                index = index * 26 + (ch - 'A' + 1)
            }
        }
        return index - 1
    }

    private fun indexToCol(index: Int): String {
        var n = index + 1
        val sb = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            sb.append(('A'.code + rem).toChar())
            n = (n - 1) / 26
        }
        return sb.reverse().toString()
    }
}
