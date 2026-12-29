# YTF Express: Yong Tau Foo Ordering System

A desktop-based **Java (Swing)** ordering and kitchen queue management system built for **Object Oriented Programming** at **Universiti Teknikal Malaysia Melaka (UTeM)** using **Visual Studio Code**.

This application operates **without a database** — it manages menu items, active orders, and receipts using in-memory `ArrayList` collections and local `.csv` / `.txt` file handling.

---

## Project Information

| Detail          | Information                                                    |
| :-------------- | :------------------------------------------------------------- |
| **Course**      | Object Oriented Programming (DFDS 2553)                        |
| **Lecturer**    | Rosmiza Wahida binti Abdullah                                  |
| **Institution** | Universiti Teknikal Malaysia Melaka (UTeM)                     |
| **Section**     | S2G2                                                           |
| **Tech Stack**  | Java (Swing & AWT GUI), Visual Studio Code, CSV / TXT File I/O |
| **Status**      | Final Build (v1.0)                                             |

---

## Group Members & Task Division

| Matric No      | Name                                  | Branch            | Role                                      | Assigned Files                                                                                   | Key Contributions                                                                                                                                                                                                                                                                                                                                                 |
| :------------- | :------------------------------------ | :---------------- | :---------------------------------------- | :----------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **D032510204** | Izz Syaddad Razin bin Abd Semat       | `izz-models`      | Group Leader & Core OOP Model             | `YTFItem.java`, `NoodleBase.java`, `VegetableItem.java`, `StuffedItem.java`, `FishBallItem.java` | Abstract parent/child inheritance hierarchy, encapsulation, and polymorphic `calculateItemPrice()`, `getCookingTimeSec()`, `getCategory()`, and `toString()` (`super.toString()`).                                                                                                                                                                                |
| **D032510320** | Ilman Danial bin Erhan                | `ilman-order`     | Order Logic & Validation                  | `BowlItem.java`, `YTFBowl.java`, `Customer.java`                                                 | Composition (`ArrayList<BowlItem>`), customer association, `final` constants, `static` queue ticket counter, constructor/method overloading (`addBowlItem`), min 5-piece rule, bundle discounts, broth/takeaway fees, and total bill calculation.                                                                                                                 |
| **D032510582** | Lingeshevaran a/l Vejanthern          | `linges-file`     | File Handling, Icons & Exception Handling | `FileHandler.java`, `IconManager.java`, `data/menu.csv`                                          | Local `.csv` menu loading, reusable `formatReceiptText()`, `.txt` receipt export, `.csv` order logging, explicit `try`–multiple `catch`–`finally` handling, and `ImageIcon` loading with custom-drawn fallback icons for all 15 menu items, app logo, and toolbar icons.                                                                                          |
| **D032510829** | Muhammad Fariz Zafran bin Mohd Fadzil | `fariz-gui`       | Customer Ordering GUI & Events            | `MainOrderingFrame.java`, `Main.java`                                                            | Main Swing interface (`JMenuBar`, 2 `JToolBar`s, `CardLayout`, `JList`, `JComboBox`, `JRadioButton`, `JCheckBox`, `JTextArea`), brand header banner, food `ImageIcon` cards with hover glow & tooltips, `ActionListener`/`ItemListener`/`KeyListener`/`MouseListener`, all 4 `JOptionPane` dialogs, Receipt Preview dialog, and cross-platform Look & Feel setup. |
| **D032510428** | Muhammad Mukhriz bin Hasanul Isyraf   | `mukhriz-kitchen` | Kitchen Display GUI & Documentation       | `KitchenDisplayFrame.java`, `README.md`, Slides & UML                                            | Secondary Kitchen Display form (`JList`, `JTextArea`, 3rd `JToolBar`), live status counters (_Waiting_, _Boiling_, _Ready_), status transitions with beep/dialog alerts, `ActionListener`/`MouseListener`, and final documentation/slides.                                                                                                                        |

---

## Key Features

- **Interactive Ingredient Selection (`MainOrderingFrame`):** Browse YTF items using a **Category Toolbar** and **`CardLayout`** (_All Items_, _Stuffed_, _Fish Balls_, _Vegetables_, _Noodles_) featuring **15 custom `ImageIcon` food cards**, color-coded pastels, live stock indicators (_Low_ / _OUT OF STOCK_), mouse hover border glow, and tooltips showing polymorphic cooking times.
- **Custom or Built-In Food Icons (`IconManager`):** Automatically loads optional `.png`/`.jpg` photos from `images/` (named after the item ID, e.g., `ST01.png`, `logo.png`), or draws clean built-in `ImageIcon` illustrations so no broken images ever appear.
- **Quick Search & Shortcuts:** Filter ingredients in real time with `KeyListener` (`Esc` clears search) and use `Ctrl+N` to start/clear a bowl order.
- **Bowl Customization & Controls:**
  - `JComboBox` for broth/sauce (_Clear Soup_, _Curry Laksa +RM1.50_, _Tomyam +RM1.50_, _Dry Sweet & Chili Sauce_).
  - `JRadioButton` group for spice level (_Mild_, _Med_, _Spicy_).
  - `JCheckBox` for Takeaway Box (+RM0.50).
  - `JTextArea` for customer remarks and `JList` for picked ingredients.
- **Automated Pricing, Discounts & Control Dialogs (`JOptionPane`):**
  - Enforces a **minimum of 5 pieces per bowl** via `try-catch` exception handling.
  - Supports **Edit Qty** (`showInputDialog`), order confirmation (`showConfirmDialog`), validation alerts (`showMessageDialog`), and post-order Receipt Preview (`showOptionDialog`).
  - Applies bundle discounts automatically (**RM 0.80 off** for 8–9 pieces, **RM 1.50 off** for 10+ pieces) and plays an audio beep on checkout.
- **Local Receipt & Order Logging (`FileHandler`):**
  - Automatically loads menu items from `data/menu.csv` (and generates a default menu if missing).
  - Reuses `formatReceiptText()` for both the on-screen Receipt Preview and exported `receipts/Receipt_Q-xxx.txt` files.
  - Appends completed orders to `data/orders_log.csv`.
- **Kitchen Queue Display (`KitchenDisplayFrame`):** Secondary Swing form showing active tickets (`JList`), live status counter badges (_Waiting_, _Boiling_, _Ready_), ticket ingredient details (`JTextArea`), estimated boiling time, and audio beep/dialog alerts when ready for pickup.

---

## OOP Concepts Applied

| OOP Concept            | Where It Is Used                                                                                                                                                                    |
| :--------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Encapsulation**      | `private` fields with public getters/setters and `reduceStock()` in `YTFItem` and all model classes.                                                                                |
| **Abstraction**        | `YTFItem` is an `abstract` class defining abstract methods `calculateItemPrice()`, `getCookingTimeSec()`, and `getCategory()`.                                                      |
| **Inheritance**        | `StuffedItem`, `FishBallItem`, `VegetableItem`, and `NoodleBase` all `extends YTFItem` and reuse constructors/text via `super`.                                                     |
| **Polymorphism**       | Method **Overriding** (each subclass computes its own price & cooking time) and Method **Overloading** (multiple constructors in `YTFBowl`/`Customer`, overloaded `addBowlItem()`). |
| **Composition**        | `YTFBowl` owns an `ArrayList<BowlItem>` representing all picked ingredients inside a bowl.                                                                                          |
| **Association**        | `BowlItem` holds a `YTFItem`, and `Customer` places one or more `YTFBowl` orders.                                                                                                   |
| **`static` & `final`** | `final` rule constants (min pieces, discount tiers, fees) and `static nextQueueNo` ticket counter in `YTFBowl`.                                                                     |
| **Exception Handling** | Explicit `try`, multiple ordered `catch` (specific → general), `finally`, `throw`, and `throws` across model, file I/O, and GUI classes.                                            |

---

## Project Folder Structure

```text
YTFExpress/
├── data/
│   ├── menu.csv               # Menu inventory (auto-created if missing)
│   └── orders_log.csv         # Completed orders log (auto-generated)
├── images/                    # Optional real food photos (e.g., ST01.png, logo.png)
├── receipts/                  # Generated .txt customer receipts
├── src/
│   ├── Main.java              # Application entry point & cross-platform Look & Feel
│   ├── model/
│   │   ├── YTFItem.java       # Abstract parent class
│   │   ├── NoodleBase.java
│   │   ├── VegetableItem.java
│   │   ├── StuffedItem.java
│   │   ├── FishBallItem.java
│   │   ├── BowlItem.java
│   │   ├── YTFBowl.java
│   │   └── Customer.java
│   ├── util/
│   │   ├── FileHandler.java   # CSV reading/writing, receipt formatting & TXT export
│   │   └── IconManager.java   # ImageIcon loader & fallback custom-drawn food icons
│   └── gui/
│       ├── MainOrderingFrame.java
│       └── KitchenDisplayFrame.java
├── .gitignore
└── README.md
```

---

## Git Branching Workflow

```text
main                     <-- Final stable version (for submission & demo)
 └── develop             <-- Combined team progress branch
      ├── izz-models         (Izz Syaddad Razin)
      ├── ilman-order        (Ilman Danial)
      ├── linges-file        (Lingeshevaran)
      ├── fariz-gui          (Muhammad Fariz Zafran)
      └── mukhriz-kitchen    (Muhammad Mukhriz)
```

---

## How to Run in Visual Studio Code

1. **Prerequisites:** Install **JDK 8+** and the **Extension Pack for Java** in VS Code.
2. **Clone or Open Project:**
   ```bash
   git clone https://github.com/izzsr/ytf-express-oop.git
   ```
   Open the **`ytf-express-oop`** folder in VS Code (`File → Open Folder...`).
3. **Run the Application:**
   - Open `src/Main.java`.
   - Click the **Run** button above `main(String[] args)` (or press `F5`).
4. **Or run via Terminal:**
   ```bash
   javac -d bin src/Main.java src/model/*.java src/util/*.java src/gui/*.java
   java -cp bin Main
   ```

_(Optional)_ To display real food photos instead of the built-in drawn icons, place `.png` or `.jpg` files inside `images/` named after the item ID in `data/menu.csv` (e.g., `ST01.png`, `FB02.jpg`, `logo.png`).

---

## Development Progress

- [x] Project proposal & UML Class Diagram
- [x] Core OOP item hierarchy (abstraction, inheritance, encapsulation & polymorphism)
- [x] Bowl composition, `static`/`final` rules, overloading, discounts & min 5-piece validation
- [x] Local `.csv` menu loading, reusable receipt formatting, `.txt` export & order logging
- [x] Ingredient food icons (`ImageIcon` via `IconManager`) & optional `images/` photo loader
- [x] Customer Ordering Swing GUI (`MainOrderingFrame`) with `CardLayout`, `JMenuBar`, 2 `JToolBar`s, `JList`, `JRadioButton`, `JCheckBox`, `JTextArea`, `JOptionPane`, mouse & keyboard events
- [x] Kitchen Display Swing GUI (`KitchenDisplayFrame`) with live status badges, details panel, 3rd `JToolBar` & audio alerts
- [x] Final UI polish, brand header banner, tooltips, Receipt Preview dialog & cross-platform Look & Feel
