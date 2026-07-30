# Java Threads — Learning Path

Small lab to learn Java threads step by step.
Run each class in IntelliJ and read the console + comments in the code.

---

## Progress map

```text
  FirstClass / SecondClass
           │  basic Java (main, println, javac File.java)
           ▼
  ┌─────────────────────────────────────┐
  │  Way 1: extends Thread              │
  │  World.java                         │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  Way 2: implements Runnable         │
  │  SecondWayToExecuteThreads.java     │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  Main.java — both ways together     │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  MyThread.java — 6 thread STATES    │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  MyThreadClass.java ← you are here  │
  │  name, priority, interrupt,         │
  │  yield, user vs daemon              │
  └─────────────────────────────────────┘
```

---

## Two ways to create a thread

```text
   Way 1: extend Thread              Way 2: implement Runnable
   ┌──────────────────┐              ┌────────────────────────┐
   │ class World      │              │ class Task             │
   │   extends Thread │              │   implements Runnable  │
   │   run() { ... }  │              │   run() { ... }        │
   └────────┬─────────┘              └───────────┬────────────┘
            │                                    │
            │ world.start()                      │ new Thread(task).start()
            ▼                                    ▼
        new thread runs run()              new thread runs run()
```

| | Way 1 | Way 2 |
|---|---|---|
| Class | `World` | `SecondWayToExecuteThreads` |
| Start | `world.start()` | `new Thread(task).start()` |
| Best for | Quick demos | Real apps (class can still extend something else) |

**Rule:** use `start()` (new thread). Calling `run()` yourself = same thread, no parallel work.

---

## Thread states (`MyThread.java`)

```text
                 start()
      NEW ──────────────────► RUNNABLE
                                 │
               ┌─────────────────┼─────────────────┐
               ▼                 ▼                 ▼
         TIMED_WAITING        WAITING           BLOCKED
         sleep / timeout    join / wait()    waiting for lock
               │                 │                 │
               └─────────────────┼─────────────────┘
                                 ▼
                            TERMINATED
```

| State | Easy meaning |
|---|---|
| NEW | Created, not started |
| RUNNABLE | Started; may run on CPU |
| TIMED_WAITING | Sleeping / waiting with a timer |
| WAITING | Waiting with no timer |
| BLOCKED | Waiting to enter `synchronized` |
| TERMINATED | `run()` finished |

---

## Priority, interrupt, yield, daemon (`MyThreadClass.java`)

### Block diagram — what the class shows

```text
                    main()
                       │
         ┌─────────────┼─────────────┐
         ▼             ▼             ▼
      PART 1        PART 2        PART 3
   priority +     yield()      user vs daemon
   interrupt
         │
         ▼
   ┌─────────┐  ┌─────────┐  ┌─────────┐
   │ cvm     │  │ rohan   │  │ sam     │
   │ MIN = 1 │  │ NORM= 5 │  │ MAX=10  │
   └────┬────┘  └────┬────┘  └────┬────┘
        │            │            │
        │ start()    │ start()    │ start()
        ▼            ▼            ▼
     sleep loop   sleep loop   sleep loop
        │
        │  main → cvm.interrupt()
        ▼
   wakes from sleep
   (InterruptedException)
```

### 1) Priority (hint, not a promise)

```text
  MIN_PRIORITY (1)   NORM_PRIORITY (5)   MAX_PRIORITY (10)
        │                   │                    │
        └──────── scheduler MAY favor higher ────┘
                  (order is NOT guaranteed)
```

In code:

```java
l.setPriority(Thread.MIN_PRIORITY);   // cvm
m.setPriority(Thread.NORM_PRIORITY);  // rohan
h.setPriority(Thread.MAX_PRIORITY);   // sam
```

Set priority **before** `start()`.

### 2) `interrupt()` — wake a sleeping thread

```text
  cvm thread                     main thread
  ──────────                     ───────────
  sleep(100)  ← waiting
                                 l.interrupt()
  sleep throws InterruptedException
  catch → print + break
```

- Does **not** force-kill the thread by itself.
- If the thread is in `sleep` / `wait` / `join`, it wakes and gets `InterruptedException`.
- Your `run()` should catch it and stop (or handle) cleanly.

### 3) `yield()` — polite “others can go”

```text
  Thread A: work → yield() → maybe pause
  Thread B: work → yield() → maybe pause

  Meaning: "I can wait; give CPU to someone else."
  Reality: JVM/OS may ignore it. Rarely used in real apps.
```

### 4) User thread vs Daemon thread

```text
  ┌──────────────────────────────────────────────┐
  │                 JVM process                  │
  │                                              │
  │   USER threads (default)                     │
  │   ┌────────┐  ┌────────┐                     │
  │   │ main   │  │ worker │  ← JVM WAITS        │
  │   └────────┘  └────────┘                     │
  │                                              │
  │   DAEMON threads (setDaemon(true))           │
  │   ┌────────────┐                             │
  │   │ helper/bg  │  ← JVM does NOT wait        │
  │   └────────────┘                             │
  │                                              │
  │   When last USER thread ends → JVM exits     │
  │   (daemon is stopped automatically)          │
  └──────────────────────────────────────────────┘
```

| | User thread | Daemon thread |
|---|---|---|
| Default? | Yes | No — call `setDaemon(true)` |
| JVM waits? | Yes | No |
| Typical use | Real work | Background helpers (GC-style idea) |
| Call before | — | **Must** `setDaemon(true)` **before** `start()` |

Easy memory tip:

- **User** = “important worker” → app stays alive for them  
- **Daemon** = “background helper” → app can close even if they are still running  

---

## Files

| File | What you learn |
|---|---|
| `FirstClass.java` / `SecondClass.java` | Basic `main` |
| `src/src/World.java` | Way 1 — `extends Thread` |
| `src/src/SecondWayToExecuteThreads.java` | Way 2 — `implements Runnable` |
| `src/src/Main.java` | Both ways + thread names |
| `src/src/MyThread.java` | All 6 states (`getState`) |
| `src/src/MyThreadClass.java` | Name, priority, interrupt, yield, daemon |

---

## How to run

**IntelliJ:** open the class → green play on `main`.

**Command line** (from project root):

```bash
javac src/src/*.java
java -cp src/src Main
java -cp src/src MyThread
java -cp src/src MyThreadClass
```

---

## Quick tips

1. Compile with `.java`: `javac MyThreadClass.java`
2. Always `start()`, not `run()`, for a real thread
3. `join()` = wait until that thread **finishes**
4. `setPriority` / `setDaemon` → **before** `start()`
5. Priority does not guarantee print order
6. `interrupt()` asks a thread to stop waiting; handle `InterruptedException` in `run()`

---

## Suggested next

1. Shared data + race conditions  
2. `synchronized`  
3. `wait()` / `notify()`  
4. `ExecutorService` (thread pools)
