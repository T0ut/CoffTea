# CoffTea / Mobile

Java Swing cafe ordering and management prototype (HCI individual project).
Original warm brown and gold palette, rounded cards and classic cup icons drawn in Java2D,
light/dark modes, Arabic/English UI and subtle screen transitions. Category tabs, illustrated product cards, rounded fields, icon navigation and a linked order tracker refine the original design. The window is a phone-sized 420 × 820 desktop frame. Demo credentials are documented here only, not on the sign-in screen.

## Run

Requires Java 17 or newer. Double-click `run.bat` on Windows, or run
`./run.sh` on Linux/macOS. You can also run:

    java -jar CoffTea.jar

The runnable JAR is included. To modify the code, use a JDK 17+ and run
`build.bat` or `./build.sh`. No external dependencies.

## Demo accounts

| Role | Login | Password |
|---|---|---|
| Customer | 0770000000 | 1234 |
| Manager | admin | admin123 |

## Demonstration

1. Sign in as customer, search/filter menu, favorite a drink, rate it and customize size, milk, sugar, temperature, flavor and extra shots.
2. Add to cart, adjust quantities, continue to Checkout, choose dine in or takeaway and select Cash or Card. Card checkout validates the entered name, test number (Luhn), expiration and CVV format locally. No actual transaction is processed.
3. Open Orders (receipt details are expandable): demo fulfillment automatically progresses Received (2 seconds), Preparing (4 seconds), Ready. The tracker refreshes automatically.
4. To demonstrate manual fulfillment, sign in as manager BEFORE ordering and turn off Automatic demo preparation in Manage orders. After an order is placed, sign in as manager, Start preparing, then Mark ready. Manage menu allows adding, editing and removing products.
5. Sign out and return to the customer account. View Orders to see the updated stage. Profile tracks loyalty points (10 per dollar when Ready); 300 points can be redeemed for a complimentary medium Espresso when available.
6. Switch theme and interface language using the header buttons.

## Architecture

- App: window, guarded navigation, theme/language switching and fade transitions
- Store: in-memory accounts, products, carts, favorites, ratings, orders and loyalty; separate customer and manager operations
- Theme / Widgets: shared visual system, translations, reusable controls and classic cup illustrations
- AuthPanel / HomePanel / DetailsPanel / CartPanel / OrdersPanel / ProfilePanel / AdminPanel: individual screens
- tests/SmokeTest.java: headless smoke test including rendered screen captures

## Testing

The source was compiled using OpenJDK 21 targeting Java 17.
The headless smoke test verifies login/registration, price calculation, quantity limit,
favorites, rating, checkout, order ownership, manager access, status transitions,
menu creation/removal, loyalty redemption and screen rendering.

To run tests using a JDK:
    mkdir out
    javac -encoding UTF-8 --release 17 -d out src/*.java tests/*.java
    mkdir screenshots
    java -cp out SmokeTest

## Limitations

This is a local single-process academic prototype. Data resets on exit; passwords
are plaintext demo strings. No database, password hashing, network service,
payments, discount codes or repeat-order function. Customer and manager share
the same running process; sign out and switch accounts to demonstrate manual tracking. Automatic fulfillment is a local demonstration, not real cafe preparation.
Original menu and interface labels have Arabic translations; custom product descriptions
and stored customization summaries retain their entered language. Screenshots
were rendered headlessly, not collected from an interactive desktop session.

The additional TimerTest verifies actual Swing timer progression in a headless application, including the one-time loyalty award. Run with java -cp out TimerTest after compiling tests.

Profile shows a customer identity card, order and favorites shortcuts, a loyalty progress bar, and separate profile/password settings. Payment method is saved in the order receipt. Cash is due at the cafe; card format is checked offline, without authorization or a charge. No payment gateway is integrated.

## Test card
Use name Test User, number 4242 4242 4242 4242, an unexpired MM/YY date and CVV 123. Only supported public test numbers are accepted; real card information must not be entered. Neither the card number nor CVV is retained in the order.
