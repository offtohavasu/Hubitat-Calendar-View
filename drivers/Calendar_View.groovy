/*
 * Calendar View 2.0
 * Author: curtman3
 * Repo:   https://github.com/curtman3/Hubitat-Calendar-View
 * License: MIT (see LICENSE)
 *
 * Shows multiple Google Calendars in one iframe for Hubitat dashboards.
 * 15 independently configurable calendar slots.
 *
 * Setup:
 *   1. Drivers Code > New Driver > paste this file > Save.
 *   2. Devices > Add Device > Virtual > pick "Calendar View 2.0".
 *   3. In the device's Preferences, enter one or more Google Calendar IDs
 *      (Google Calendar > Settings > [calendar] > Integrate calendar > Calendar ID)
 *      and click Save Preferences.
 *   4. On a dashboard, add an Attribute tile for this device using "myFrame".
 *
 * Note: each calendar must be public (or shared so the viewing browser's
 * Google account can see it), otherwise the embed will show it as empty.
 */

import groovy.transform.Field

@Field static final Map COLOR_OPTIONS = [
    "4285f4": "Blue",
    "d50000": "Red",
    "0f9d58": "Green",
    "8e24aa": "Purple",
    "f4b400": "Yellow",
    "f4511e": "Orange",
    "009688": "Teal",
    "e91e63": "Pink",
    "607d8b": "Gray",
    "3f51b5": "Indigo"
]

@Field static final int MAX_CALENDARS = 15

metadata {
    definition(
        name: "Calendar View 2.0",
        namespace: "curtman3",
        author: "curtman3",
        importUrl: "https://raw.githubusercontent.com/curtman3/Hubitat-Calendar-View/main/drivers/Calendar_View.groovy"
    ) {
        capability "Switch"
        capability "Refresh"
        attribute "myFrame", "text"
    }
}

preferences {

    // Calendar 1 (defaults to Google's public US Holidays calendar as a working example)
    input name: "calendar1Id", type: "text", title: "Calendar 1 - Google Calendar ID",
        defaultValue: "en.usa#holiday@group.v.calendar.google.com"
    input name: "calendar1Color", type: "enum", title: "Calendar 1 - Color",
        options: COLOR_OPTIONS, defaultValue: "009688"

    input name: "calendar2Id", type: "text", title: "Calendar 2 - Google Calendar ID"
    input name: "calendar2Color", type: "enum", title: "Calendar 2 - Color",
        options: COLOR_OPTIONS, defaultValue: "d50000"

    input name: "calendar3Id", type: "text", title: "Calendar 3 - Google Calendar ID"
    input name: "calendar3Color", type: "enum", title: "Calendar 3 - Color",
        options: COLOR_OPTIONS, defaultValue: "0f9d58"

    input name: "calendar4Id", type: "text", title: "Calendar 4 - Google Calendar ID"
    input name: "calendar4Color", type: "enum", title: "Calendar 4 - Color",
        options: COLOR_OPTIONS, defaultValue: "8e24aa"

    input name: "calendar5Id", type: "text", title: "Calendar 5 - Google Calendar ID"
    input name: "calendar5Color", type: "enum", title: "Calendar 5 - Color",
        options: COLOR_OPTIONS, defaultValue: "4285f4"

    input name: "calendar6Id", type: "text", title: "Calendar 6 - Google Calendar ID"
    input name: "calendar6Color", type: "enum", title: "Calendar 6 - Color",
        options: COLOR_OPTIONS, defaultValue: "f4511e"

    input name: "calendar7Id", type: "text", title: "Calendar 7 - Google Calendar ID"
    input name: "calendar7Color", type: "enum", title: "Calendar 7 - Color",
        options: COLOR_OPTIONS, defaultValue: "f4b400"

    input name: "calendar8Id", type: "text", title: "Calendar 8 - Google Calendar ID"
    input name: "calendar8Color", type: "enum", title: "Calendar 8 - Color",
        options: COLOR_OPTIONS, defaultValue: "e91e63"

    input name: "calendar9Id", type: "text", title: "Calendar 9 - Google Calendar ID"
    input name: "calendar9Color", type: "enum", title: "Calendar 9 - Color",
        options: COLOR_OPTIONS, defaultValue: "3f51b5"

    input name: "calendar10Id", type: "text", title: "Calendar 10 - Google Calendar ID"
    input name: "calendar10Color", type: "enum", title: "Calendar 10 - Color",
        options: COLOR_OPTIONS, defaultValue: "607d8b"

    input name: "calendar11Id", type: "text", title: "Calendar 11 - Google Calendar ID"
    input name: "calendar11Color", type: "enum", title: "Calendar 11 - Color",
        options: COLOR_OPTIONS, defaultValue: "4285f4"

    input name: "calendar12Id", type: "text", title: "Calendar 12 - Google Calendar ID"
    input name: "calendar12Color", type: "enum", title: "Calendar 12 - Color",
        options: COLOR_OPTIONS, defaultValue: "4285f4"

    input name: "calendar13Id", type: "text", title: "Calendar 13 - Google Calendar ID"
    input name: "calendar13Color", type: "enum", title: "Calendar 13 - Color",
        options: COLOR_OPTIONS, defaultValue: "4285f4"

    input name: "calendar14Id", type: "text", title: "Calendar 14 - Google Calendar ID"
    input name: "calendar14Color", type: "enum", title: "Calendar 14 - Color",
        options: COLOR_OPTIONS, defaultValue: "4285f4"

    input name: "calendar15Id", type: "text", title: "Calendar 15 - Google Calendar ID"
    input name: "calendar15Color", type: "enum", title: "Calendar 15 - Color",
        options: COLOR_OPTIONS, defaultValue: "4285f4"

    // Display settings
    input name: "calendarWidth", type: "number", title: "Calendar Width (px)",
        defaultValue: 1250
    input name: "calendarHeight", type: "number", title: "Calendar Height (px)",
        defaultValue: 600
    input name: "timeZone", type: "text",
        title: "Time Zone (IANA name, e.g. America/New_York). Leave blank to use the hub's time zone."
    input name: "weekStart", type: "enum", title: "First Day of Week",
        options: ["1": "Sunday", "2": "Monday", "7": "Saturday"], defaultValue: "1"
    input name: "showTitle", type: "bool", title: "Show Google Calendar Title",
        defaultValue: false
    input name: "showPrint", type: "bool", title: "Show Print Button",
        defaultValue: false
    input name: "showTimeZone", type: "bool", title: "Show Time Zone",
        defaultValue: false
    input name: "logEnable", type: "bool", title: "Enable info logging",
        defaultValue: true
}

// ---------- Helpers ----------

private void logInfo(String msg) {
    if (logEnable != false) log.info "Calendar View 2.0: ${msg}"
}

private String encodeValue(value) {
    return java.net.URLEncoder.encode(value.toString(), "UTF-8").replace("+", "%20")
}

private String resolveTimeZone() {
    String tz = settings.timeZone?.toString()?.trim()
    if (tz) return tz
    return location?.timeZone?.ID ?: "UTC"
}

// Build combined Google Calendar URL
private String buildCalendarUrl() {
    def url = new StringBuilder("https://calendar.google.com/calendar/embed?")
    int count = 0

    for (int i = 1; i <= MAX_CALENDARS; i++) {
        String calendarId = settings["calendar${i}Id"]?.toString()?.trim()
        if (!calendarId) continue

        String color = settings["calendar${i}Color"] ?: "4285f4"
        if (!COLOR_OPTIONS.containsKey(color)) color = "4285f4"

        if (count > 0) url.append("&")
        url.append("src=${encodeValue(calendarId)}")
        url.append("&color=%23${color}")
        count++
    }

    if (count == 0) {
        log.warn "Calendar View 2.0: No Google Calendar IDs configured."
        return null
    }

    def displaySettings = [
        "height=${settings.calendarHeight ?: 600}",
        "wkst=${settings.weekStart ?: 1}",
        "ctz=${encodeValue(resolveTimeZone())}",
        "showPrint=${settings.showPrint ? 1 : 0}",
        "showTz=${settings.showTimeZone ? 1 : 0}",
        "showTitle=${settings.showTitle ? 1 : 0}"
    ]
    displaySettings.each { url.append("&${it}") }

    logInfo "Combined ${count} calendar(s)."
    return url.toString()
}

// Generate iframe and publish it to the myFrame attribute
private void buildCalendarFrame() {
    String calendarUrl = buildCalendarUrl()
    if (!calendarUrl) return

    def width = settings.calendarWidth ?: 1250
    def height = settings.calendarHeight ?: 600

    String iframe = "<iframe src='${calendarUrl}' style='border:solid 1px #777' " +
        "width='${width}' height='${height}' frameborder='0' scrolling='no'></iframe>"

    if (iframe.length() > 1024) {
        log.warn "Calendar View 2.0: iframe is ${iframe.length()} characters; " +
            "Hubitat dashboards may not display attributes longer than 1024 characters."
    }

    sendEvent(name: "myFrame", value: iframe, isStateChange: true)
    logInfo "iframe updated."
}

// ---------- Commands ----------

def on() {
    refresh()
}

def off() {
    sendEvent(name: "switch", value: "off")
    logInfo "switched off."
}

def refresh() {
    buildCalendarFrame()
    if (device.currentValue("switch") != "on") {
        sendEvent(name: "switch", value: "on")
    }
}

// ---------- Lifecycle ----------

def installed() {
    logInfo "installed."
    refresh()
}

def updated() {
    logInfo "settings updated."
    if (device.currentValue("switch") != "off") {
        refresh()
    }
}
