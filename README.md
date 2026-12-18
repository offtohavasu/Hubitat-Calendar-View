# Calendar View 2.0 for Hubitat

A Hubitat virtual device driver that combines up to 15 Google Calendars into a single embedded calendar for your Hubitat dashboards.

Each calendar gets its own color, and the combined view is published as an iframe in the `myFrame` attribute so you can drop it on any dashboard with an Attribute tile.

## Features

- Up to 15 Google Calendars in one view
- Per-calendar color (10 choices)
- Adjustable width and height
- Time zone setting (defaults to the hub's time zone)
- First day of week: Sunday, Monday or Saturday
- Optional Google title, print button and time zone display
- Switch and Refresh capabilities, so you can rebuild the view from rules

## Installation

### Option 1: Hubitat Package Manager

1. In Hubitat Package Manager, choose **Install** > **From a URL**.
2. Paste:
   `https://raw.githubusercontent.com/curtman3/Hubitat-Calendar-View/main/packageManifest.json`

### Option 2: Manual

1. In Hubitat, go to **Drivers Code** > **New Driver**.
2. Click **Import**, paste the URL below, then click **Save**:
   `https://raw.githubusercontent.com/curtman3/Hubitat-Calendar-View/main/drivers/Calendar_View.groovy`

## Setup

1. Go to **Devices** > **Add Device** > **Virtual**, and choose **Calendar View 2.0** as the type.
2. Open the new device and enter one or more Google Calendar IDs in Preferences.
3. Pick a color for each calendar, set the display options, and click **Save Preferences**.
4. On your dashboard, add a tile for this device with the **Attribute** template and choose `myFrame`.

### Finding a Google Calendar ID

In Google Calendar on the web, open **Settings**, click the calendar under **Settings for my calendars**, and scroll to **Integrate calendar**. Copy the **Calendar ID**.

Examples:
- Your main calendar: your Gmail address
- Shared or secondary calendars: `something@group.calendar.google.com`
- US Holidays: `en.usa#holiday@group.v.calendar.google.com` (the default for slot 1)

## Calendar visibility

The embed is loaded by the browser showing your dashboard, not by the hub. A calendar shows up only if it is **public**, or if that browser is signed in to a Google account that can see it. A wall tablet that isn't signed in to Google will show only public calendars.

To make a calendar public: **Settings** > [calendar] > **Access permissions for events** > **Make available to public**. Choose "See only free/busy" if you don't want event details exposed.

## Known limitation

Hubitat dashboards may not display attribute values longer than 1,024 characters. Every calendar ID adds to the length of the iframe code, so with many calendars, or very long IDs, the tile may go blank. The driver logs a warning when the code passes 1,024 characters. If you hit this, use fewer calendars per device or split them across two devices.

## Commands

| Command | What it does |
|---|---|
| On | Rebuilds the calendar view and sets the switch on |
| Off | Sets the switch off (the view stops updating when preferences change) |
| Refresh | Rebuilds the calendar view |

## License

MIT. See [LICENSE](LICENSE).
