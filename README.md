# Java Threads — Learning Path

This folder is a small step-by-step lab for learning Java threads.
Run each class from IntelliJ (or `javac` + `java`) and read the console output.

---

## Progress map (what you built so far)

```text
  FirstClass / SecondClass
           │
           │  basic Java: main(), System.out, javac ClassName.java
           ▼
  ┌────────────────────────────────────┐
  │  Way 1: extend Thread              │
  │  World.java                        │
  │  → override run(), call start()    │
  └────────────────┬───────────────────┘
                   │
  ┌────────────────▼───────────────────┐
  │  Way 2: implement Runnable         │
  │  SecondWayToExecuteThreads.java    │
  │  → new Thread(runnable).start()    │
  └────────────────┬───────────────────┘
                   │
  ┌────────────────▼───────────────────┐
  │  Main.java                         │
  │  → run BOTH ways together          │
  │  → see main / Thread-0 / Thread-1  │
  └────────────────┬───────────────────┘
                   │
  ┌────────────────▼───────────────────┐
  │  MyThread.java  ← you are here     │
  │  → learn every Thread.State        │
  │  → getState(), sleep(), join()     │
  └────────────────────────────────────┘
```

---

## Two ways to create a thread

```text
  Way 1 — extend Thread                 Way 2 — implement Runnable
  ─────────────────────                 ───────────────────────────

      World extends Thread                   SecondWay implements Runnable
              │                                         │
              │ run()                                   │ run()
              ▼                                         ▼
         world.start()                      new Thread(secondWay).start()
              │                                         │
              └──────────── both call run() ────────────┘
                            on a NEW thread
```

| | Way 1 (`extends Thread`) | Way 2 (`implements Runnable`) |
|---|---|---|
| Class | `World` | `SecondWayToExecuteThreads` |
| How to start | `world.start()` | `new Thread(task).start()` |
| Inheritance | Uses up your one `extends` | Class can still extend something else |
| Prefer | Quick demos | Real code (more flexible) |

**Important:** call `start()`, not `run()`.

- `start()` → new thread → then `run()`
- `run()` → same thread, normal method call (no parallelism)

---

## Thread lifecycle (all states)

Java has **6** states. Check them with `thread.getState()`.

```text
                    start()
         NEW ──────────────────► RUNNABLE
                                   │
                    ┌──────────────┼──────────────┐
                    │              │              │
                    ▼              ▼              ▼
              TIMED_WAITING     WAITING       BLOCKED
              (sleep, etc.)   (join/wait)   (waiting for lock)
                    │              │              │
                    └──────────────┼──────────────┘
                                   │
                                   ▼
                              TERMINATED
                              (run finished)
```

### What each state means (easy)

| State | Plain English | How you get there in `MyThread` |
|---|---|---|
| **NEW** | Thread object exists, not started | `new MyThread()` before `start()` |
| **RUNNABLE** | Started; CPU may run it anytime | right after `start()` |
| **TIMED_WAITING** | Pausing for a limited time | inside `Thread.sleep(500)` |
| **WAITING** | Pausing until someone unblocks it | `slow.join()` with no timeout |
| **BLOCKED** | Wants a lock another thread holds | waiting to enter `synchronized (LOCK)` |
| **TERMINATED** | Work finished | after `run()` returns / after `join()` |

### Mini flow for Part 1 of `MyThread`

```text
  main thread                         t1 thread
  ───────────                         ─────────
  new MyThread()  → state = NEW
  t1.start()      → state = RUNNABLE  → run() begins
  sleep(100)                          → sleep(500)  → TIMED_WAITING
  t1.join()       waits…              → sleep ends, run() ends
                  ← join returns
  getState()      → TERMINATED
```

---

## Files in this project

| File | What it teaches |
|---|---|
| `FirstClass.java` / `SecondClass.java` | Plain `main` programs (compile with `.java`) |
| `src/src/World.java` | Way 1 — `extends Thread` |
| `src/src/SecondWayToExecuteThreads.java` | Way 2 — `implements Runnable` |
| `src/src/Main.java` | Start both ways; print thread names |
| `src/src/MyThread.java` | All 6 states with `getState()` |

---

## How to run

### IntelliJ
Open the class → green play button on `main`.

### Command line (from project root)

```bash
javac src/src/*.java
java -cp src/src Main
java -cp src/src MyThread
```

---

## Quick tips from mistakes we hit

1. Compile with the extension: `javac MyThread.java` (not `javac MyThread`).
2. Equal loop counts if you want to *see* every thread print (a huge loop hides the others).
3. `join()` means **wait until that thread dies**, not “activate it”.
4. `getState()` is a snapshot — timing can vary slightly; re-run if needed.

---

## Suggested next topics

1. `synchronized` / shared data race
2. `wait()` / `notify()`
3. `volatile` and visibility
4. `ExecutorService` (thread pools)
