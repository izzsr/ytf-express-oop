# YTF Express: Yong Tau Foo Ordering System

A desktop-based **Java (Swing)** ordering and kitchen queue management system built for **Object Oriented Programming** at **Universiti Teknikal Malaysia Melaka (UTeM)** using **Visual Studio Code**.

This application operates **without a database** — it manages menu items, active orders, and receipts using in-memory `ArrayList` collections and local `.csv` / `.txt` file handling.

---

## Project Information

| Detail          | Information                                              |
| :-------------- | :------------------------------------------------------- |
| **Course**      | Object Oriented Programming (DITP 3113)                  |
| **Lecturer**    | Rosmiza Wahida binti Abdullah                            |
| **Institution** | Universiti Teknikal Malaysia Melaka (UTeM)               |
| **Section**     | S2G2                                                     |
| **Tech Stack**  | Java (Swing GUI), Visual Studio Code, CSV / TXT File I/O |
| **Status**      | Lab Progress Prototype (v0.5)                            |

---

## Group Members & Task Division

| Matric No      | Name                                  | Role                                | Assigned Files                                                                                   | Key Contributions                                                                                                                                     |
| :------------- | :------------------------------------ | :---------------------------------- | :----------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------- |
| **D032510204** | Izz Syaddad Razin bin Abd Semat       | Group Leader & Core OOP Model       | `YTFItem.java`, `NoodleBase.java`, `VegetableItem.java`, `StuffedItem.java`, `FishBallItem.java` | Parent/child inheritance hierarchy, encapsulation, and polymorphic `calculateItemPrice()` & `getCookingTimeSec()` methods.                            |
| **D032510320** | Ilman Danial bin Erhan                | Order Logic & Validation            | `BowlItem.java`, `YTFBowl.java`, `Customer.java`                                                 | Composition (`ArrayList<BowlItem>`), customer association, min 5-piece rule, bundle discount, and total bill calculation.                             |
| **D032510582** | Lingeshevaran a/l Vejanthern          | File Handling & Exception Handling  | `FileHandler.java`, `data/menu.csv`                                                              | Local `.csv` menu loading, `.txt` receipt export, `.csv` order logging, and file I/O `try-catch` error handling.                                      |
| **D032510829** | Muhammad Fariz Zafran bin Mohd Fadzil | Customer Ordering GUI & Events      | `MainOrderingFrame.java`, `Main.java`                                                            | Main Swing interface (`JMenuBar`, `JToolBar`, `JTabbedPane`), mouse hover/click events, keyboard live search, and `JOptionPane` dialogs.              |
| **D032510428** | Muhammad Mukhriz bin Hasanul Isyraf   | Kitchen Display GUI & Documentation | `KitchenDisplayFrame.java`, Slides & UML                                                         | Secondary Kitchen Display form (`JTable`), status tracking (`Waiting → Boiling/Blanching → Ready for Pickup`), audio alerts, and presentation slides. |

---

## Key Features

- **Interactive Ingredient Selection (`MainOrderingFrame`):** Browse YTF items by category tabs (_All Items_, _Stuffed_, _Fish Balls_, _Vegetables_, _Noodles_) with color-coded buttons, live stock counts, and mouse hover effects.
- **Quick Search & Shortcuts:** Filter ingredients in real time using keyboard input (`KeyAdapter`) and `Ctrl+N` to start a new bowl order.
- **Broth & Spice Customization:** Choose serving styles (_Clear Soup_, _Curry Laksa +RM1.50_, _Tomyam +RM1.50_, _Dry Sweet & Chili Sauce_) and spice levels (_Mild_, _Medium_, _Extra Spicy_).
- **Automated Pricing & Validation:**
  - Enforces a **minimum of 5 pieces per bowl** via exception handling and `JOptionPane` alerts.
  - Prevents ordering out-of-stock items and restores stock when items are removed or reset.
  - Applies bundle discounts automatically (**RM 0.80 off** for 8–9 pieces, **RM 1.50 off** for 10+ pieces).
- **Local Receipt & Order Logging (`FileHandler`):**
  - Automatically loads menu items from `data/menu.csv` (and generates a default menu if missing).
  - Exports itemized receipts to `receipts/Receipt_Q-xxx.txt`.
  - Appends completed orders to `data/orders_log.csv`.
- **Kitchen Queue Display (`KitchenDisplayFrame`):** Tracks active orders with estimated cooking time (calculated polymorphically from the slowest item in the bowl), status transitions, and beep/dialog alerts when ready for pickup.

---

## OOP Concepts Applied

| OOP Concept            | Where It Is Used                                                                                             |
| :--------------------- | :----------------------------------------------------------------------------------------------------------- |
| **Encapsulation**      | `private` fields with public getters/setters and `reduceStock()` in `YTFItem` and all model classes.         |
| **Inheritance**        | `StuffedItem`, `FishBallItem`, `VegetableItem`, and `NoodleBase` all `extends YTFItem`.                      |
| **Polymorphism**       | Each subclass uses `@Override` for `calculateItemPrice()`, `getCookingTimeSec()`, and `getCategory()`.       |
| **Composition**        | `YTFBowl` owns an `ArrayList<BowlItem>` representing all picked ingredients inside a bowl.                   |
| **Association**        | `BowlItem` holds a `YTFItem`, and `Customer` places one or more `YTFBowl` orders.                            |
| **Exception Handling** | `try-catch` blocks validate stock, empty inputs, minimum 5 pieces, selected table rows, and file I/O errors. |

---

## Project Folder Structure

```text
YTFExpress/
├── data/
│   ├── menu.csv               # Menu inventory (auto-created if missing)
│   └── orders_log.csv         # Completed orders log (auto-generated)
├── receipts/                  # Generated .txt customer receipts
├── src/
│   ├── Main.java              # Application entry point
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
│   │   └── FileHandler.java   # CSV reading/writing & TXT receipt export
│   └── gui/
│       ├── MainOrderingFrame.java
│       └── KitchenDisplayFrame.java
├── .gitignore
└── README.md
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

---

## Development Progress

- [x] Project proposal & UML Class Diagram
- [x] Core OOP item hierarchy (inheritance & polymorphism)
- [x] Bowl composition, pricing, discount & min 5-piece validation
- [x] Local `.csv` menu loading, `.txt` receipt export & order logging
- [x] Customer Ordering Swing GUI (`MainOrderingFrame`) with menu bar, toolbar, mouse & keyboard events
- [x] Kitchen Display Swing GUI (`KitchenDisplayFrame`) with status updates & audio alert
- [ ] Add ingredient food icons/images (`ImageIcon`)
- [ ] Finalize UI polish & presentation slides with screenshots
