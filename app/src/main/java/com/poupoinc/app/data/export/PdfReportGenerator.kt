package com.poupoinc.app.data.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CurrencyFormatter
import java.io.OutputStream
import java.time.Instant
import java.time.ZoneId

class PdfReportGenerator {

    fun generateStatementPdf(
        piggyBank: PiggyBank,
        transactions: List<PiggyTransaction>,
        outputStream: OutputStream,
    ) {
        val document = PdfDocument()
        try {
            val zoneId = ZoneId.systemDefault()
            val generatedAtMillis = System.currentTimeMillis()
            val generatedDateText = CurrencyFormatter.formatDate(
                Instant.ofEpochMilli(generatedAtMillis).atZone(zoneId).toLocalDate(),
            ) + " às " + CurrencyFormatter.formatTime(generatedAtMillis, zoneId)

            val totalDepositedCents = transactions
                .filter { it.type == TransactionType.DEPOSIT }
                .sumOf { it.amountCents }
            val totalWithdrawnCents = transactions
                .filter { it.type == TransactionType.WITHDRAW }
                .sumOf { it.amountCents }

            val pages = paginateTransactions(transactions)
            val totalPages = pages.size

            pages.forEachIndexed { pageIndex, pageTransactions ->
                val pageNumber = pageIndex + 1
                val pageInfo = PdfDocument.PageInfo.Builder(
                    PAGE_WIDTH,
                    PAGE_HEIGHT,
                    pageNumber,
                ).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                var cursorY = MARGIN_TOP
                if (pageNumber == 1) {
                    cursorY = drawFirstPageHeader(
                        canvas = canvas,
                        piggyBank = piggyBank,
                        generatedDateText = generatedDateText,
                        totalDepositedCents = totalDepositedCents,
                        totalWithdrawnCents = totalWithdrawnCents,
                        totalTransactions = transactions.size,
                    )
                } else {
                    cursorY = drawContinuationHeader(
                        canvas = canvas,
                        piggyBank = piggyBank,
                        generatedDateText = generatedDateText,
                    )
                }

                cursorY = drawTableHeader(canvas, cursorY)

                if (transactions.isEmpty()) {
                    drawEmptyMessage(canvas, cursorY + 24f)
                } else {
                    pageTransactions.forEachIndexed { rowIndex, tx ->
                        drawTransactionRow(
                            canvas = canvas,
                            tx = tx,
                            topY = cursorY,
                            striped = rowIndex % 2 == 1,
                            zoneId = zoneId,
                        )
                        cursorY += ROW_HEIGHT
                    }
                }

                drawFooter(canvas, pageNumber, totalPages)
                document.finishPage(page)
            }

            document.writeTo(outputStream)
            outputStream.flush()
        } finally {
            document.close()
        }
    }

    private fun paginateTransactions(
        transactions: List<PiggyTransaction>,
    ): List<List<PiggyTransaction>> {
        if (transactions.isEmpty()) return listOf(emptyList())

        val result = mutableListOf<List<PiggyTransaction>>()
        var index = 0
        var isFirstPage = true
        while (index < transactions.size) {
            val capacity = if (isFirstPage) FIRST_PAGE_MAX_ROWS else NEXT_PAGE_MAX_ROWS
            val end = (index + capacity).coerceAtMost(transactions.size)
            result.add(transactions.subList(index, end))
            index = end
            isFirstPage = false
        }
        return result
    }

    private fun drawFirstPageHeader(
        canvas: Canvas,
        piggyBank: PiggyBank,
        generatedDateText: String,
        totalDepositedCents: Long,
        totalWithdrawnCents: Long,
        totalTransactions: Int,
    ): Float {
        // Brand banner
        val bannerRect = RectF(MARGIN_X, MARGIN_TOP, PAGE_WIDTH - MARGIN_X, MARGIN_TOP + 68f)
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PRIMARY
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(bannerRect, 14f, 14f, bannerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 255, 255)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val rightSubtitlePaint = Paint(subtitlePaint).apply {
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("PoupOinc", MARGIN_X + 18f, MARGIN_TOP + 30f, titlePaint)
        canvas.drawText(
            "Extrato do Cofrinho • ${piggyBank.name}",
            MARGIN_X + 18f,
            MARGIN_TOP + 50f,
            subtitlePaint,
        )
        canvas.drawText(
            "Gerado em $generatedDateText",
            PAGE_WIDTH - MARGIN_X - 18f,
            MARGIN_TOP + 50f,
            rightSubtitlePaint,
        )

        // Summary box
        val summaryTop = bannerRect.bottom + 14f
        val summaryBottom = summaryTop + 92f
        val summaryRect = RectF(MARGIN_X, summaryTop, PAGE_WIDTH - MARGIN_X, summaryBottom)
        val summaryBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_SURFACE_TINT
            style = Paint.Style.FILL
        }
        val summaryStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(summaryRect, 12f, 12f, summaryBgPaint)
        canvas.drawRoundRect(summaryRect, 12f, 12f, summaryStrokePaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_SECONDARY
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_PRIMARY
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val depositValuePaint = Paint(valuePaint).apply {
            color = COLOR_DEPOSIT
            textSize = 12f
        }
        val withdrawValuePaint = Paint(valuePaint).apply {
            color = COLOR_WITHDRAW
            textSize = 12f
        }
        val neutralValuePaint = Paint(valuePaint).apply {
            textSize = 12f
        }

        val colWidth = (CONTENT_WIDTH - 32f) / 3f
        val col1X = MARGIN_X + 16f
        val col2X = col1X + colWidth
        val col3X = col2X + colWidth

        val progressPercent = if (piggyBank.goalCents > 0L) {
            ((piggyBank.balanceCents.coerceAtLeast(0L) * 100L) / piggyBank.goalCents).coerceIn(0L, 100L)
        } else {
            0L
        }

        // Row 1: Balance, Goal, Progress
        canvas.drawText("SALDO ATUAL", col1X, summaryTop + 20f, labelPaint)
        canvas.drawText(CurrencyFormatter.format(piggyBank.balanceCents), col1X, summaryTop + 38f, valuePaint)

        canvas.drawText("META", col2X, summaryTop + 20f, labelPaint)
        canvas.drawText(CurrencyFormatter.format(piggyBank.goalCents), col2X, summaryTop + 38f, valuePaint)

        canvas.drawText("PROGRESSO", col3X, summaryTop + 20f, labelPaint)
        canvas.drawText("$progressPercent% alcançado", col3X, summaryTop + 38f, valuePaint)

        // Row 2: Total deposited, Total withdrawn, Count
        canvas.drawText("TOTAL GUARDADO", col1X, summaryTop + 62f, labelPaint)
        canvas.drawText(
            CurrencyFormatter.formatSigned(totalDepositedCents, isDeposit = true),
            col1X,
            summaryTop + 78f,
            depositValuePaint,
        )

        canvas.drawText("TOTAL RETIRADO", col2X, summaryTop + 62f, labelPaint)
        canvas.drawText(
            CurrencyFormatter.formatSigned(totalWithdrawnCents, isDeposit = false),
            col2X,
            summaryTop + 78f,
            withdrawValuePaint,
        )

        canvas.drawText("MOVIMENTAÇÕES", col3X, summaryTop + 62f, labelPaint)
        canvas.drawText(
            "$totalTransactions registro(s)",
            col3X,
            summaryTop + 78f,
            neutralValuePaint,
        )

        return summaryBottom + 18f
    }

    private fun drawContinuationHeader(
        canvas: Canvas,
        piggyBank: PiggyBank,
        generatedDateText: String,
    ): Float {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PRIMARY
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_SECONDARY
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("PoupOinc • ${piggyBank.name} (continuação)", MARGIN_X, MARGIN_TOP + 16f, titlePaint)
        canvas.drawText(generatedDateText, PAGE_WIDTH - MARGIN_X, MARGIN_TOP + 16f, metaPaint)
        return MARGIN_TOP + 30f
    }

    private fun drawTableHeader(canvas: Canvas, topY: Float): Float {
        val headerRect = RectF(MARGIN_X, topY, PAGE_WIDTH - MARGIN_X, topY + TABLE_HEADER_HEIGHT)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TABLE_HEADER_BG
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(headerRect, 6f, 6f, bgPaint)

        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_PRIMARY
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rightHeaderPaint = Paint(headerTextPaint).apply {
            textAlign = Paint.Align.RIGHT
        }

        val baselineY = topY + 17f
        canvas.drawText("DATA/HORA", COL_DATE_X, baselineY, headerTextPaint)
        canvas.drawText("TIPO", COL_TYPE_X, baselineY, headerTextPaint)
        canvas.drawText("MOTIVO", COL_REASON_X, baselineY, headerTextPaint)
        canvas.drawText("VALOR", COL_AMOUNT_RIGHT_X, baselineY, rightHeaderPaint)
        canvas.drawText("SALDO APÓS", COL_BALANCE_RIGHT_X, baselineY, rightHeaderPaint)

        return topY + TABLE_HEADER_HEIGHT + 4f
    }

    private fun drawTransactionRow(
        canvas: Canvas,
        tx: PiggyTransaction,
        topY: Float,
        striped: Boolean,
        zoneId: ZoneId,
    ) {
        if (striped) {
            val stripePaint = Paint().apply {
                color = COLOR_ROW_STRIPE
                style = Paint.Style.FILL
            }
            canvas.drawRect(MARGIN_X, topY, PAGE_WIDTH - MARGIN_X, topY + ROW_HEIGHT, stripePaint)
        }

        val dividerPaint = Paint().apply {
            color = COLOR_BORDER
            strokeWidth = 0.6f
        }
        canvas.drawLine(
            MARGIN_X,
            topY + ROW_HEIGHT,
            PAGE_WIDTH - MARGIN_X,
            topY + ROW_HEIGHT,
            dividerPaint,
        )

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_PRIMARY
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val secondaryPaint = Paint(textPaint).apply {
            color = COLOR_TEXT_SECONDARY
        }
        val isDeposit = tx.type == TransactionType.DEPOSIT
        val amountPaint = Paint(textPaint).apply {
            color = if (isDeposit) COLOR_DEPOSIT else COLOR_WITHDRAW
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val balancePaint = Paint(textPaint).apply {
            textAlign = Paint.Align.RIGHT
        }

        val baselineY = topY + 15.5f
        val dateText = CurrencyFormatter.formatDateTime(tx.timestampMillis, zoneId)
        val typeText = if (isDeposit) "Depósito" else "Retirada"
        val reasonText = ellipsize(tx.reason, textPaint, COL_REASON_MAX_WIDTH)
        val amountText = CurrencyFormatter.formatSigned(tx.amountCents, isDeposit)
        val balanceText = CurrencyFormatter.format(tx.balanceAfterCents)

        canvas.drawText(dateText, COL_DATE_X, baselineY, secondaryPaint)
        canvas.drawText(typeText, COL_TYPE_X, baselineY, textPaint)
        canvas.drawText(reasonText, COL_REASON_X, baselineY, textPaint)
        canvas.drawText(amountText, COL_AMOUNT_RIGHT_X, baselineY, amountPaint)
        canvas.drawText(balanceText, COL_BALANCE_RIGHT_X, baselineY, balancePaint)
    }

    private fun drawEmptyMessage(canvas: Canvas, baselineY: Float) {
        val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_SECONDARY
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Nenhuma movimentação registrada neste cofrinho.",
            PAGE_WIDTH / 2f,
            baselineY,
            emptyPaint,
        )
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int, totalPages: Int) {
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_SECONDARY
            textSize = 8.5f
        }
        val rightFooterPaint = Paint(footerPaint).apply {
            textAlign = Paint.Align.RIGHT
        }
        val y = PAGE_HEIGHT - 24f
        canvas.drawText("PoupOinc • Seu cofrinho digital", MARGIN_X, y, footerPaint)
        canvas.drawText("Página $pageNumber de $totalPages", PAGE_WIDTH - MARGIN_X, y, rightFooterPaint)
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        val singleLine = text.replace('\n', ' ').replace('\r', ' ').trim()
        if (paint.measureText(singleLine) <= maxWidth) return singleLine
        val ellipsis = "…"
        val ellipsisWidth = paint.measureText(ellipsis)
        val count = paint.breakText(singleLine, true, (maxWidth - ellipsisWidth).coerceAtLeast(0f), null)
        return singleLine.take(count).trimEnd() + ellipsis
    }

    private companion object {
        // A4 dimensions at 72 dpi
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN_X = 36f
        const val MARGIN_TOP = 36f
        const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)

        const val TABLE_HEADER_HEIGHT = 24f
        const val ROW_HEIGHT = 22f
        const val FIRST_PAGE_MAX_ROWS = 24
        const val NEXT_PAGE_MAX_ROWS = 31

        const val COL_DATE_X = MARGIN_X + 8f
        const val COL_TYPE_X = MARGIN_X + 106f
        const val COL_REASON_X = MARGIN_X + 168f
        const val COL_REASON_MAX_WIDTH = 174f
        const val COL_AMOUNT_RIGHT_X = PAGE_WIDTH - MARGIN_X - 96f
        const val COL_BALANCE_RIGHT_X = PAGE_WIDTH - MARGIN_X - 8f

        val COLOR_PRIMARY = Color.rgb(216, 27, 96)
        val COLOR_DEPOSIT = Color.rgb(5, 150, 105)
        val COLOR_WITHDRAW = Color.rgb(225, 29, 72)
        val COLOR_TEXT_PRIMARY = Color.rgb(31, 41, 55)
        val COLOR_TEXT_SECONDARY = Color.rgb(107, 114, 128)
        val COLOR_SURFACE_TINT = Color.rgb(253, 242, 248)
        val COLOR_TABLE_HEADER_BG = Color.rgb(243, 244, 246)
        val COLOR_ROW_STRIPE = Color.rgb(249, 250, 251)
        val COLOR_BORDER = Color.rgb(229, 231, 235)
    }
}
