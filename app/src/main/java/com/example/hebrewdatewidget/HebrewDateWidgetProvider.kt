package com.example.hebrewdatewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.icu.util.HebrewCalendar
import android.widget.RemoteViews

class HebrewDateWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, HebrewDateWidgetProvider::class.java)
            )
            onUpdate(context, manager, ids)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val hebrewDateText = getFormattedHebrewDate()
            val views = RemoteViews(context.packageName, R.layout.widget_hebrew_date)
            views.setTextViewText(R.id.tv_hebrew_date, hebrewDateText)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun getFormattedHebrewDate(): String {
            val cal = HebrewCalendar()
            val day = cal.get(HebrewCalendar.DAY_OF_MONTH)
            val monthIndex = cal.get(HebrewCalendar.MONTH)
            val year = cal.get(HebrewCalendar.YEAR)
            val isLeapYear = cal.getActualMaximum(HebrewCalendar.MONTH) == 12

            val dayStr = numberToHebrewGematria(day)
            val monthStr = getHebrewMonthName(monthIndex, isLeapYear)
            val yearStr = numberToHebrewGematria(year % 1000)

            return "$dayStr ב$monthStr $yearStr"
        }

        private fun getHebrewMonthName(monthIndex: Int, isLeapYear: Boolean): String {
            return when (monthIndex) {
                HebrewCalendar.TISHRI -> "תשרי"
                HebrewCalendar.HESHVAN -> "חשוון"
                HebrewCalendar.KISLEV -> "כסלו"
                HebrewCalendar.TEVET -> "טבת"
                HebrewCalendar.SHEVAT -> "שבט"
                HebrewCalendar.ADAR_1 -> if (isLeapYear) "אדר א'" else "אדר"
                HebrewCalendar.ADAR -> if (isLeapYear) "אדר ב'" else "אדר"
                HebrewCalendar.NISAN -> "ניסן"
                HebrewCalendar.IYAR -> "אייר"
                HebrewCalendar.SIVAN -> "סיוון"
                HebrewCalendar.TAMUZ -> "תמוז"
                HebrewCalendar.AV -> "אב"
                HebrewCalendar.ELUL -> "אלול"
                else -> ""
            }
        }

        private fun numberToHebrewGematria(num: Int): String {
            var n = num
            val hundreds = arrayOf("", "ק", "ר", "ש", "ת", "תק", "תר", "תש", "תת", "תתק")
            val tens = arrayOf("", "י", "כ", "ל", "מ", "נ", "ס", "ע", "פ", "צ")
            val ones = arrayOf("", "א", "ב", "ג", "ד", "ה", "ו", "ז", "ח", "ט")

            val sb = StringBuilder()

            if (n >= 100) {
                sb.append(hundreds[n / 100])
                n %= 100
            }

            when (n) {
                15 -> sb.append("טו")
                16 -> sb.append("טז")
                else -> {
                    if (n >= 10) {
                        sb.append(tens[n / 10])
                        n %= 10
                    }
                    if (n > 0) {
                        sb.append(ones[n])
                    }
                }
            }

            val raw = sb.toString()
            return when {
                raw.length == 1 -> "$raw׳"
                raw.length > 1 -> raw.substring(0, raw.length - 1) + "״" + raw.last()
                else -> ""
            }
        }
    }
}
