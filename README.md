# CarpoolSplit

An Android app that helps student drivers split the cost of a carpool trip fairly. It works out fuel, vehicle wear and toll costs, divides the total between everyone in the car, and gives each person a rounded share.

Built for **ICT602 Mobile Technology and Development** (Individual Assignment, Open Theme: Travel and campus life).

**Author:** Adam Akmal bin Suhaimi

## The problem
Students who carpool to campus often argue about how much each passenger should pay. CarpoolSplit gives the driver a clear, rule-based answer in a few taps.

**Target user:** a student driver who shares rides with classmates.

## Features
- Three screens with bottom navigation: **Calculator**, **Last trip** and **About**
- Inputs: trip distance, fuel price, toll (optional), vehicle type, trip type (one-way or return) and number of people
- Specific validation messages for blank, invalid or out-of-range input
- Saves the latest valid trip and shows it again after the app is closed
- Shares a short result through the Android share sheet (no personal data included)
- Material theme, custom launcher icon, and a two-pane layout on tablets

## How the cost is calculated
1. A return trip doubles the distance.
2. Fuel cost = distance x (consumption / 100) x fuel price, where consumption is 6.5 L/100 km (Compact), 8.0 (Sedan) or 10.5 (MPV/SUV).
3. Wear-and-tear allowance = RM0.10 per km.
4. Total = fuel + wear + toll.
5. Each person's share = total / people, rounded **up** to the nearest 10 sen.
6. If the share is more than RM0.15 per km, the app suggests adding a passenger. Otherwise it says "Fair share."

### Valid input ranges
| Input | Range |
|---|---|
| Distance | 1 to 1000 km |
| Fuel price | RM0.50 to RM10.00 per litre |
| Toll | RM0 to RM200 (blank counts as 0) |
| People (including driver) | 2 to 6 |
| Vehicle type | Must be selected |

## Setup
**Requirements:** Android Studio (recent version, with the bundled JDK), and an emulator or Android phone. Android Studio version used: 2026.2.1.

1. Clone the repository:
   ```
   git clone https://github.com/AdamAKmal-dev/CarpoolSplit-for-ICT602.git
   ```
2. In Android Studio, choose **File > Open** and select the **`CarpoolSplit`** subfolder (the one that contains `app/` and `build.gradle.kts`), not the repository root.
3. Wait for the Gradle sync to finish.
4. Pick a device in the toolbar (a phone emulator, a tablet emulator or a connected phone) and press **Run**.

The repository contains no passwords, tokens or signing keys, so no extra configuration is needed.

## Running the tests
Right-click the `(test)` package in Android Studio and choose **Run 'Tests in ...'**, or run this from the `CarpoolSplit` folder:
```
gradlew.bat testDebugUnitTest
```
On macOS or Linux, use `./gradlew testDebugUnitTest`.

The unit tests cover the cost rules (`CostCalculatorTest`) and the input validation (`InputValidatorTest`): normal, boundary and invalid cases. Full results are in the test evidence file submitted with the assignment.

## Screenshots

### Phone
| Calculator result | Validation error | Share sheet |
|---|---|---|
| ![Calculator result](screenshots/calculator_result.png) | ![Validation error](screenshots/calculator_error-1.png) | ![Share sheet](screenshots/calculator_share_screen.png) |

| Another validation error | Landscape |
|---|---|
| ![Validation error 2](screenshots/calculator_error-2.png) | ![Landscape](screenshots/calculator_rotate.png) |

### Saved result
| Before any trip is saved | After a trip is saved |
|---|---|
| ![Last trip empty](screenshots/last-trip-before.png) | ![Last trip saved](screenshots/last-trip-saved.png) |

### Tablet
| Landscape | Portrait |
|---|---|
| ![Tablet calculator](screenshots/calculator-tab.png) | ![Tablet calculator landscape](screenshots/calculator-tab-rotate.png) |

### Unit tests
| First tests | All 8 tests |
|---|---|
| ![Unit tests 1](screenshots/unit-tests-1.png) | ![Unit tests 2](screenshots/unit-tests-2.png) |

## Project structure
```
CarpoolSplit/app/src/main/java/com/example/carpoolsplit/
  MainActivity.kt        bottom navigation host
  CalculatorFragment.kt  inputs, results and share
  LastTripFragment.kt    shows the saved trip
  AboutFragment.kt       student and project details
  CostCalculator.kt      the cost rules (no UI code)
  InputValidator.kt      validation and error messages
  TripStorage.kt         SharedPreferences storage
```

## Known limitations
- Fuel consumption figures are typical estimates for each vehicle type, not exact values, and fuel prices must be typed in by hand.
- Only the most recent valid trip is saved. There is no full history.
- A comma used as the decimal separator (for example `2,05`) is rejected as invalid. Use a dot.
- Switching between tabs clears the calculator inputs.
- Some on-screen text is still written directly in the layout files rather than in `strings.xml`, so the app is English only.
- The results are a guide for fair sharing between friends, not a legal or financial calculation.

## Copyright
© 2026 Adam Akmal bin Suhaimi. Developed for ICT602 Mobile Technology and Development. All rights reserved.