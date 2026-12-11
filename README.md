# CalcPro – All-in-One Calculator

CalcPro is a 100% free, modern, native Android calculator application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, **DataStore**, and **MVVM** architecture. Every calculator, converter, and utility is completely free with no subscriptions, paywalls, or locked features.

## Features

- **Home Dashboard**: Quick access cards for all calculators, converters, history, and settings, plus a recent calculation banner.
- **Standard Calculator**: Arithmetic (`+`, `−`, `×`, `÷`), percentage (`%`), decimals, positive/negative toggle (`±`), brackets `( )`, `AC`, `DEL`, clipboard copy, live preview, operator precedence, and safe division-by-zero / syntax error handling.
- **Scientific Calculator**: `sin`, `cos`, `tan`, `sin⁻¹`, `cos⁻¹`, `tan⁻¹`, `√`, `∛`, `xʸ`, `x²`, `x³`, `log`, `ln`, `π`, `e`, `n!`, parentheses, `Ans`, and `DEG` / `RAD` modes.
- **GST Calculator**: Add GST or Remove GST across `0%`, `5%`, `12%`, `18%`, and `28%`, showing Original (Exclusive), GST (`CGST + SGST`), and Final (Inclusive) amounts.
- **Discount Calculator**: Calculate single and stacked (multiple) discounts with total discount amount, effective discount rate, final price, and total savings.
- **Unit Converter**: Mathematically accurate conversions across 7 categories:
  - Length (`mm`, `cm`, `m`, `km`, `in`, `ft`, `yd`, `mi`)
  - Weight (`mg`, `g`, `kg`, `t`, `lb`, `oz`)
  - Temperature (`°C`, `°F`, `K`)
  - Area (`m²`, `km²`, `ft²`, `acre`, `ha`)
  - Volume (`mL`, `L`, `m³`, `gal`)
  - Time (`s`, `min`, `hr`, `day`, `week`)
  - Data (`B`, `KB`, `MB`, `GB`, `TB`)
- **Currency Converter**: Live conversion for `INR`, `USD`, `EUR`, `GBP`, `AED`, `AUD`, `CAD`, `JPY`, `CNY` via `open.er-api.com` (keyless public endpoint) with swap currencies, exchange rate display, last updated timestamp, and strict offline error handling with Retry (never displays stale or invented rates).
- **Calculation History (Room Database)**: Persistent local history with timestamps, result reuse, clipboard copy, individual delete, and clear all.
- **Themes & Languages**: Light Theme, Dark Theme, and System Default Theme + full **English** and **मराठी (Marathi)** language support persisted via DataStore.

## Build & Run

- **Application ID**: `com.aistudio.calcpro.vkwmrx`
- **Minimum SDK**: 24 | **Target / Compile SDK**: 36
- **Debug APK**: `./gradlew assembleDebug`
- **Release AAB**: `./gradlew bundleRelease`
- **Unit & Robolectric Tests**: `./gradlew :app:testDebugUnitTest`
