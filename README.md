# PingCheck

A simple, privacy-focused Android ping utility. No data leaves your device except ping packets and DNS lookups.

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png"
      alt="Get it on Google Play"
      width="250">](https://play.google.com/store/apps/details?id=com.caskfive.pingcheck)

<p align="center">
  <img src="screenshots/PingCheck_Ping.png" alt="Ping" width="230"/>
  <img src="screenshots/PingCheck_History.png" alt="History" width="230"/>
  <img src="screenshots/PingCheck_Settings.png" alt="Settings" width="230"/>
</p>

## Features

- **Ping** — Execute pings with configurable count, interval, packet size, and timeout
- **Latency Charts** — Visualize ping latency over time with min, avg, max, loss, jitter, and stddev stats
- **Favorites** — Save hosts with custom display names and per-host settings
- **History** — Browse and search past ping sessions
- **Managed configuration**: Organizations can push troubleshooting hosts and ping defaults through their MDM
- **IPv4 & IPv6** — Automatic protocol detection

## Managed Configuration (MDM)

Organizations can configure PingCheck through any EMM that supports Android managed configurations. The app publishes its schema, so most consoles list these keys by name.

| Key | Type | What it does |
| --- | --- | --- |
| `managed_endpoints` | Bundle array of `endpoint_name` and `endpoint_host` | Hosts shown as chips on the Ping screen, first in the row, marked with the organization icon |
| `endpoint_list` | String | The same list for EMMs that cannot edit a bundle array: entries separated by commas or new lines, each a host or `Name=host`, such as `Corporate VPN=vpn.example.com, 10.0.0.1` |
| `show_builtin_endpoints` | Boolean, default true | Shows the Google DNS and Cloudflare chips; turn off when the network blocks them |
| `default_count` | Integer, 1 to 10000 | Pings per run |
| `default_interval` | String, 0.2 to 60 | Seconds between pings, such as `0.5` |
| `default_packet_size` | Integer, 8 to 1472 | Payload size in bytes |
| `default_timeout` | Integer, 1 to 60 | Seconds to wait for each reply |
| `history_retention_days` | Integer, 0 to 3650 | Days to keep ping history; 0 keeps it forever |

Endpoints only add to the list: users can still save, star and remove their own hosts. An integer left at -1, an empty string, or a value outside its range is ignored, so the user decides that setting. A host entered as a URL, such as `https://vpn.example.com/login`, is reduced to its host name; a host that is still invalid after that is skipped.

Each setting the organization sets is locked on the Settings screen and marked "Set by your organization." On a phone with any of those settings, Settings also shows **Override organization settings**. Turning it on keeps the organization's values as the user's starting point and unlocks them; turning it off hands control back to the organization. The endpoint list stays either way. A new configuration applies right away, even while the app is open.

## Tech Stack

Kotlin, Jetpack Compose, Material 3, Hilt, Room, Coroutines, Vico (charts), MaxMind DB Reader

## Requirements

- Min SDK 24 (Android 7.0)
- Target SDK 37 (Android 17)
- JDK 21

## Building

```sh
./gradlew assembleDebug
```

## License

This project is licensed under the [GNU General Public License v3.0](https://www.gnu.org/licenses/gpl-3.0.en.html).
