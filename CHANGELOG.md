# Changelog

## [1.3](https://github.com/christianrowlands/ping-check/releases/tag/v1.3) - 2026-12-07

**NEW FEATURES**
* Managed configuration (MDM) support: organizations can add troubleshooting hosts to the Ping screen, hide the built-in hosts, and set the default ping count, interval, packet size, timeout and history retention.
* Override organization settings, so a user can trade the organization's settings for their own.

**IMPROVEMENTS**
* Support Android 17 (target API 37).
* Request the local network permission before pinging a local address, and show a clear error when it is denied instead of silent packet loss.

**BUG FIXES**
* Fix history older than 30 days being deleted at every launch, even with retention set to Forever or a longer period.
* Fix the ping settings chip disappearing when there are no host chips.
* Fix duplicate ping replies crashing the results list and inflating the received count.
* Fix the favorite star showing on built-in hosts; it now shows only on hosts the user saved.

## [1.2](https://github.com/christianrowlands/ping-check/releases/tag/v1.2) - 2026-03-31

**IMPROVEMENTS**
* Remove the ACCESS_WIFI_STATE permission.

## [1.1](https://github.com/christianrowlands/ping-check/releases/tag/v1.1) - 2026-03-19

**BUG FIXES**
* Fix settings not syncing to the Ping tab.
* Fix numeric fields not being editable in settings.
* Fix status bar icons and latency chart theming.

## [1.0](https://github.com/christianrowlands/ping-check/releases/tag/v1.0) - 2026-03-17

**NEW FEATURES**
* Ping with configurable count, interval, packet size, and timeout.
* Latency charts with min, avg, max, loss, jitter, and stddev.
* Favorites with custom display names and per-host settings.
* Ping history with search.
* IPv4 and IPv6 support.
