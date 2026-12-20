# Currency Converter (Android, Java)

A simple Android currency converter app that converts USD to GHS, EUR, or GBP using live exchange rates.

## API Used
- **ExchangeRate-API (Open Access Endpoint):** `https://open.er-api.com/v6/latest/USD`
- Provides live USD exchange rates in JSON format.
- **No private API key required** (this app uses the public open endpoint).

## How to Run the App
1. Open this project folder in **Android Studio**.
2. Ensure compatible build settings:
   - **Gradle JDK:** JDK 17 (or any JDK 17–22)  
     (`File > Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK`)
   - The project includes a Gradle wrapper (Gradle 8.9) and Android Gradle Plugin 8.7.2.
3. Click **File > Sync Project with Gradle Files**.
4. Start an Android emulator or connect a physical Android device (with USB debugging enabled).
5. Click **Run** (▶) to install and launch the app.
6. In the app:
   - Enter an amount in USD (numeric, greater than 0).
   - Select a target currency (**GHS**, **EUR**, or **GBP**).
   - Tap **Convert** to fetch the live rate and view the converted amount.
   - Tap **Clear** to reset the form.

## Notes
- Internet access is required (the app declares the `INTERNET` permission in `AndroidManifest.xml`).
- The app shows a progress indicator while fetching rates and displays clear Toast/status messages for invalid input, network issues, or API errors...
