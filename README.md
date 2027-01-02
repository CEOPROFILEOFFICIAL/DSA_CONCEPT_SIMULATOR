<div align="center">

# 🧠 DSA Concept Simulator

### *Don't just read algorithms. Watch them think.*

**An interactive Java desktop studio that brings Data Structures & Algorithms to life —**
**step-by-step visualisations, head-to-head algorithm races, graph explorers, and a built-in challenge arena.**

<br>

![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-5382A1?style=for-the-badge&logo=java&logoColor=white)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Status](https://img.shields.io/badge/Status-Active-success?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey?style=for-the-badge)

<br>

> 📚 Sorting · 🔍 Searching · 🌳 Trees · 🕸️ Graphs · #️⃣ Hashing · 📦 Stacks, Queues & Linked Lists · 🏁 Algorithm Race · 🎯 Challenge Mode

</div>


<div align="center">

### 🌐 Try the Sorting & Searching Visualiser in your browser — no install needed

**[▶ Live demo: dsa-concept-simulator.vercel.app](https://dsa-concept-simulator.vercel.app)**

Bubble · Selection · Insertion · Merge · Quick Sort, animated step by step with plain-language narration.
Source code lives in [`web-visualizer/`](web-visualizer/README.md).

</div>

---

## ✨ Why this project?

Most students memorise algorithms from a whiteboard and forget them by the exam.
**DSA Concept Simulator** takes the opposite approach: every concept is something you can
**run, pause, step through, compare, and be quizzed on** — inside one polished desktop app
with its own login system and progress-friendly design.

- 🎬 **See every step** — visualisers narrate what the algorithm is doing and why
- ⚔️ **Compare, don't guess** — side-by-side panels pit algorithms against each other
- 🏁 **Race them** — watch competing algorithms run head-to-head in real time
- 🎯 **Test yourself** — a seeded challenge/quiz mode checks what actually stuck
- 🔐 **Your own account** — sign up and log in; passwords are salted and hashed, never stored in plain text

---

## 🚀 Feature Showcase

| Module | What you can do |
|---|---|
| 📊 **Sorting Visualiser** | Bubble, Selection, Insertion, Merge & Quick Sort animated step-by-step with narration |
| 🌐 **Web Sorting & Searching Visualiser** | The five sorts plus Linear & Binary Search in your browser at [dsa-concept-simulator.vercel.app](https://dsa-concept-simulator.vercel.app) — play, pause, step, shuffle, pick a target |
| 🔍 **Searching Lab** | Linear vs. Binary Search, with a dedicated comparison panel |
| 🌳 **BST Explorer** | Insert, search and traverse a Binary Search Tree visually |
| 🕸️ **Graph Algorithms** | Dijkstra's shortest path, Prim's & Kruskal's Minimum Spanning Trees, plus an MST comparison panel |
| #️⃣ **Hashing Visualiser** | See keys land in buckets and collisions get resolved |
| 📦 **Core Data Structures** | Hand-built `MyStack`, `MyQueue` and `MyLinkedList` — implemented from scratch, not borrowed from the library |
| 🏁 **Algorithm Race** | Two algorithms, one dataset, one winner — speed made visible |
| 🎯 **Challenge Mode** | Quiz arena with seeded questions to test your understanding |
| 🔐 **Accounts & Sessions** | Sign-up / login backed by SQLite, salted password hashing (`SecureRandom` + `MessageDigest`) |
| 🎨 **Doodle Theme** | A friendly hand-drawn look with a custom home panel and theme system |

---

## 🧮 Algorithms Covered

| Category | Algorithms | Time Complexity |
|---|---|---|
| Sorting | Bubble · Selection · Insertion | O(n²) |
| Sorting | Merge · Quick | O(n log n) average |
| Searching | Linear Search | O(n) |
| Searching | Binary Search | O(log n) |
| Trees | BST insert / search / traversal | O(log n) average |
| Graphs | Dijkstra (shortest path) | O((V + E) log V) |
| Graphs | Prim's MST | O(E log V) |
| Graphs | Kruskal's MST | O(E log E) |
| Hashing | Hash table insert / lookup | O(1) average |
| Structures | Stack · Queue · Linked List operations | O(1) – O(n) |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | **Java 21+** |
| UI | **Java Swing** with a custom theme & doodle-style artwork |
| Build | **Apache Maven** |
| Database | **SQLite** (via `sqlite-jdbc`) — created automatically on first launch |
| IDE-ready | NetBeans project files included (`nb-configuration.xml`, `nbactions.xml`) |
| Codebase | 33 Java classes · ~8,900 lines · single clean package |

---

## ⚡ Quick Start

### Prerequisites
- ☕ **JDK 21 or newer**
- 📦 **Apache Maven** *(or NetBeans IDE, which bundles everything)*

### Run it

```bash
# 1. Clone the repository
git clone https://github.com/CEOPROFILEOFFICIAL/DSA_CONCEPT_SIMULATOR.git
cd DSA_CONCEPT_SIMULATOR

# 2. Compile
mvn compile

# 3. Launch the simulator
mvn exec:java
```

> 🌐 **Just want to see sorting & searching in action?** Open the [live web visualiser](https://dsa-concept-simulator.vercel.app) — nothing to install.
>
> 💡 **Using NetBeans?** Just open the project folder and press **Run** — the main class
> (`com.mycompany.dsa_concept_simulator.DSA_Concept_Simulator`) is already configured.
>
> 🗄️ No database setup needed: the SQLite database is created and seeded automatically
> the first time the app starts.

---

## 🗂️ Project Structure

```text
DSA_CONCEPT_SIMULATOR/
├── web-visualizer/                      # Browser sorting & searching visualiser (live on Vercel)
├── pom.xml                              # Maven build (Java 21, SQLite JDBC)
├── nb-configuration.xml                 # NetBeans project config
├── nbactions.xml                        # NetBeans run actions
└── src/main/
    ├── resources/
    │   └── dsa-background.png           # App background artwork
    └── java/com/mycompany/dsa_concept_simulator/
        ├── DSA_Concept_Simulator.java   # Entry point
        ├── LoginFrame.java              # Sign-up / login screen
        ├── AppNavigator.java            # Main window & navigation
        ├── HomePanel.java               # Home dashboard
        ├── Sorting.java                 # Sorting visualiser
        ├── Searching.java               # Searching lab
        ├── SearchComparisonPanel.java   # Linear vs Binary, side by side
        ├── BST.java                     # Binary Search Tree explorer
        ├── Dijkstra.java               # Shortest path
        ├── Prim.java · Kruskal.java     # Minimum Spanning Trees
        ├── MstComparisonPanel.java      # Prim vs Kruskal, side by side
        ├── Hashing.java                 # Hashing visualiser
        ├── MyStack.java · MyQueue.java · MyLinkedList.java
        ├── AlgorithmRace.java           # Head-to-head race mode
        ├── ChallengeMode.java           # Quiz arena
        ├── DatabaseInitializer.java     # Creates & seeds the database
        ├── DBConnection.java            # SQLite connection
        ├── UserDAO.java · QuestionDAO.java
        ├── PasswordUtil.java            # Salted password hashing
        ├── Theme.java · Doodles.java    # Look & feel
        └── ...                          # Session, results & support classes
```

---

## 🎓 What you'll learn by exploring this code

- How classic algorithms behave **step by step**, not just their final output
- How to build data structures **from scratch** (stack, queue, linked list, BST, hash table)
- How graph algorithms (Dijkstra, Prim, Kruskal) explore and optimise a network
- How a real desktop app is structured: UI panels, navigation, DAOs, sessions
- How to store users safely with **salted password hashing** and SQLite
- How Maven projects are organised and built

---

## 🖼️ Screenshots

> 📸 Screenshots of the login screen, sorting visualiser, graph explorer and race mode
> will be added here. Run the app and see it live in the meantime — it takes under a minute.

---

## 🤝 Contributing

Ideas, improvements and new visualisers are welcome!

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-idea`
3. Commit your changes: `git commit -m "Add amazing idea"`
4. Push and open a Pull Request

---

## 👨‍💻 Author

<div align="center">

### Chaudhary Muhammad Ahmad

*CS student building secure, efficient software from the ground up —*
*systems programming, cybersecurity, and tools that make hard concepts click.*

[![GitHub](https://img.shields.io/badge/GitHub-CEOPROFILEOFFICIAL-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/CEOPROFILEOFFICIAL)

</div>

---

## 📄 License

This project is shared for learning and educational purposes.
Feel free to explore, learn from, and build upon the code.

<div align="center">

⭐ **If this simulator helped a concept click for you, consider starring the repository!** ⭐

*Made with Java, curiosity, and a lot of whiteboard sketches turned into code.*

</div>
