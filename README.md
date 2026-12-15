# Monopoly — Multiplayer Java Game

A networked Client–Server Monopoly board game built with Java and Swing. The project demonstrates a modular architecture implementing all **23 Gang of Four (GoF) design patterns**.

## Key Features
* **Multiplayer & Bots:** Supports 2+ human players over a local network alongside automated AI bots (`Standard` and `Rich` modes).
* **Full 40-Space Board:** Properties with 8 color groups, houses/hotels (32 houses, 12 hotels bank limit), stations, utilities, Chance/Community Chest cards, taxes, and jail mechanics.
* **Trading & Economy:** Interactive player-to-player trade offers (with counter-offers), mortgages, rent calculations, and real-time asset valuation.
* **Save, Load & Undo:** Step-by-step action undo, in-memory state snapshots, and JSON file export (`gamestate.json`).

## Architecture & Design Patterns
The codebase is organized into clean packages (`server`, `client`, `board`, `economy`, `player`, `network`, `ui`, `enums`) applying all 23 GoF patterns:
* **Creational:** Singleton, Factory Method, Abstract Factory, Builder, Prototype.
* **Structural:** Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy.
* **Behavioral:** Chain of Responsibility, Command, Interpreter, Iterator, Mediator, Memento, Observer, State, Strategy, Template Method, Visitor.

## Prerequisites
* **Java JDK 17** or higher
* Any Java IDE (optional)

## How to Run

### Compile from Terminal (from project root)
```bash
javac -d out $(find . -name "*.java")
```

### 1. Start the server
```bash
java -cp out server.GameServer
```
The Monopoly - SERVER window will open, allowing you to add bots, save/load game states, undo actions, and start the game once at least 2 human players have joined.

### 2. Connect clients
```bash
java -cp out client.GameClient
```
Run this command in a separate terminal window for each additional human player. Once players are in the lobby, click Start Game in the Server window.
