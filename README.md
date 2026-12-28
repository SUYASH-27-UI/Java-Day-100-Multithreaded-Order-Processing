# Java-Day-100-Multithreaded-Order-Processing
# Java Day 100 – Multithreaded Order Processing System

## Description
A Java application that processes multiple customer orders concurrently using a fixed thread pool.

## Features
- Processes multiple orders using worker threads.
- Checks product availability.
- Updates inventory automatically.
- Prevents overselling through atomic stock updates.
- Reports successful and failed orders.
- Displays remaining inventory.

## Technologies
- Java
- OOP
- Runnable
- ExecutorService
- Thread Pool
- ConcurrentHashMap
- AtomicBoolean

## Default Inventory
- Laptop: 10 units
- Phone: 4 units
- Mouse: 10 units

## How to Compile
```bash
javac Main.java
```

## How to Run
```bash
java Main
```

## Learning Outcomes
- Multithreading
- Concurrent programming
- Thread pools
- Atomic operations
- Race condition prevention

## Limitation
This is an in-memory order processing simulation. It does not use a database, payment gateway, or real customer accounts.
