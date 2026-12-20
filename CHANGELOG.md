# Changelog

All notable changes to the 3CX PBX Binding are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

## [1.1.2] - 2026-12-20

### Fixed
- **The wrong caller on an inbound trunk call.** For every trunk call the binding asked `CallHistoryView` for the
  newest call on that trunk and preferred its number over the one in `ActiveCalls`. While a call is still ringing,
  that newest history entry can be the PREVIOUS call, so `callerNumber` (and the rules that act on it) got the last
  caller's number (seen 2026-12-10 and 2026-12-15). `ActiveCalls` carries the caller in the trunk string's
  parentheses (`10002 Provider Trunk (12345678)`), and that number is now used. `CallHistoryView` is asked only when
  there is no number in the parentheses. This also stops one history query per active trunk call on every poll.
- **`systemStatus` stuck on an old value.** It was sent once, at connect, and again only on a change. An item that
  was not there at that moment (openHAB starting, an items reload) kept the value restored from before - `ERROR`
  for a bridge that had been ONLINE for hours. The channel now answers a REFRESH (sent when it is linked), and a
  successful poll repeats `ONLINE` every 5 minutes.

### Added
- `Pbx3cxCallerNumberTest` (fails on 1.1.1: the number in `ActiveCalls` wins and the history is not asked) and
  `Pbx3cxSystemStatusTest` (fails on 1.1.1: REFRESH on `systemStatus` answers `ONLINE` / `ERROR`).

## [1.1.1] - 2026-11-26

### Removed
- **The CRM/CFD webhook servlet, which never ran.** `Pbx3cxWebhookServlet` was never registered with openHAB's HTTP
  service and nothing opened `webhookPort`, so no webhook ever reached the binding; the README described a feature
  that did not exist. It was the only code that needed `javax.servlet`, and with it the 1.1.0 JAR does not start on
  openHAB 5.3 (Jetty 12 / Jakarta EE 10: `Unresolved requirement: Import-Package: javax.servlet`). Removed together
  with the handler's `handleWebhookEvent`. The `webhookPort` parameter stays (marked "not used") so existing
  configurations stay valid.

### Added
- `Pbx3cxNoServletApiTest`: no class of the binding may use the servlet API or Jetty, so one JAR serves openHAB 5.2
  and 5.3. It fails on 1.1.0 (`Pbx3cxWebhookServlet.class -> javax/servlet`).

## [1.1.0] - 2026-11-04

### Fixed
- **No more 15-minute outages after a network interruption.** A firewall restart could leave a reply whose body
  never arrived. The request timeout only covers the response headers, so two polls waited for about 15 minutes
  (until the kernel gave the dead connection up), and every other poll failed with `HTTP connect timed out` on
  the same client. The bridge stayed OFFLINE for 16 minutes, although the network was back after two.
- Every exchange now has a 15 s deadline covering connect, headers and body. When it passes, the exchange is
  cancelled and the HTTP client is replaced (at most every 10 s). The old client is shut down, which also frees
  the polling threads.
- The HTTP client is shut down when the bridge is disposed.

### Changed
- While polls keep failing, a warning every 150 polls (5 min at the default interval), instead of one at the
  4th failure and then silence.
- `alarmCall` plays `{alertType}_alert.wav` from `sipAudioPath`, so a new alert type needs only a new WAV file.
  If that file is missing, it falls back to `towing_alert.wav`.

### Added
- First JUnit test, `Pbx3cxApiClientTimeoutTest`: a TLS server that logs in and then stalls a reply after its
  headers. On 1.0.0 the call hangs past 40 s. On 1.1.0 it gives up within the deadline, and the next call is
  answered.

## [1.0.0] - 2026-03-03

First release: call monitoring, extension presence, ring groups and queues, missed and total call counters,
call history, caller ID resolution via `CallHistoryView`, live HTML dashboard, SIP alarm calls via baresip,
trunk monitoring, webhook receiver.
