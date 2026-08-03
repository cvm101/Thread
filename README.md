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
  │  MyThreadClass.java                 │
  │  name, priority, interrupt,         │
  │  yield, user vs daemon              │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  Synchronize/                       │
  │  shared data, race condition,       │
  │  synchronized method / block        │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  BankingSystem/                     │
  │  ReentrantLock, tryLock(timeout)    │
  └────────────────┬────────────────────┘
                   ▼
  ┌─────────────────────────────────────┐
  │  ReadWriteLock  ← you are here      │
  │  ReadWriteCounter + ReadWriteDemo   │
  │  many readers OR one writer         │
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

## Synchronization (`Synchronize/` package)

Two threads share **one** `Counter`. Each increments `10_000` times → expect **20_000**.

Run `Synchronize.Test` to compare unsafe vs safe.

### Why `count++` breaks without a lock

```text
  count++ is NOT atomic. It is roughly 3 steps:

      read count → add 1 → write count

  BAD race (lost update):

  t1: read 5                t2: read 5
  t1: 5 + 1 = 6             t2: 5 + 1 = 6
  t1: write 6               t2: write 6   ← one increment disappeared!

  Final looks like +1 instead of +2.
```

### Block diagram — unsafe vs safe

```text
  UNSAFE (Part 1)                         SAFE (Part 2)
  ───────────────                         ─────────────

  ┌──────────┐                            ┌──────────┐
  │ Counter  │  shared                    │ Counter  │  shared + LOCK
  │ count    │                            │ count    │
  └────┬─────┘                            └────┬─────┘
       │                                       │
   ┌───┴───┐                               ┌───┴───┐
   │       │                               │       │
   t1     t2   both touch count            t1     t2
   at the SAME time                        one waits if other holds lock
   → often < 20000                         → always 20000
```

### What `synchronized` does

```text
  Thread t1                          Thread t2
  ─────────                          ─────────
  enter incrementSafe()
  (takes lock on Counter)
                                     tries incrementSafe()
                                     → BLOCKED (waits for lock)
  count++
  leave method (release lock)
                                     enters, takes lock
                                     count++
                                     leaves
```

| Style in `Counter` | Code idea | When to use |
|---|---|---|
| Synchronized method | `public synchronized void incrementSafe()` | Whole method needs the lock |
| Synchronized block | `synchronized (this) { count++; }` | Only a small part needs the lock |

Both styles lock on the **same Counter instance** (`this`), so only one thread updates that counter at a time.

### Files in this package

| File | Role |
|---|---|
| `Counter.java` | Shared `count` + unsafe / safe increment |
| `MyThread.java` | Worker that increments many times |
| `Test.java` | Runs Part 1 (race) then Part 2 (synchronized) |

---

## Explicit locks (`BankingSystem/` package)

Same idea as `synchronized` (only one thread updates shared money), but with **more control**.

Run `BankingSystem.Main`.

### `synchronized` vs `ReentrantLock`

```text
  synchronized                          ReentrantLock
  ────────────                          ─────────────
  waits forever for the lock            can wait forever (lock.lock)
                                        OR try and give up (tryLock)
                                        OR wait with timeout

  auto unlock when method/block ends    YOU must unlock() in finally

  simple                                flexible (timeout, fairness, etc.)
```

### What this demo shows

```text
  balance starts = 1000
  thread1 + thread2 each want to withdraw 50

  thread1                         thread2
  ───────                         ───────
  tryLock(1 sec) -> OK
  sleep 3 sec (holds lock)
                                  tryLock(1 sec) -> FAILS (still busy)
                                  "bank busy, try later"
  subtract 50 -> balance 950
  unlock()

  Final balance = 950
  (only one withdrawal completed)
```

### Why check balance **inside** the lock

```text
  BAD (race):                         GOOD:
  check balance (outside)             tryLock / lock
  then lock + subtract                check balance (inside)
                                      subtract
                                      unlock
```

If both threads check balance outside the lock, both can think there is enough money.

### Lock API cheat sheet

| Call | Meaning |
|---|---|
| `lock.lock()` | Wait until lock is free (like `synchronized`) |
| `lock.tryLock()` | Take it now, or return `false` immediately |
| `lock.tryLock(1, SECONDS)` | Wait up to 1 second, then return `false` |
| `lock.unlock()` | Release lock — always in `finally` |

### Files in this package

| File | Role |
|---|---|
| `BankOperation.java` | Shared balance + `ReentrantLock` / `tryLock` |
| `Main.java` | Two threads race to withdraw |
| `ReadWriteCounter.java` | Counter using `ReadWriteLock` |
| `ReadWriteDemo.java` | Many readers + one writer demo |

---

## ReadWriteLock (simple theory)

Normal locks (`synchronized` / `ReentrantLock`): **only one thread** can enter, even if all of them only want to **read**.

`ReadWriteLock` is smarter when you have:

- many **reads**
- few **writes**

### The rule (easy)

```text
  Readers:  many at the same time  (as long as nobody is writing)
  Writer:   alone                  (no readers and no other writers)
```

```text
  OK:     R + R + R together
  OK:     W alone
  NOT OK: W + R together
  NOT OK: W + W together
```

### Block diagram

```text
                 ReadWriteLock
                       |
         +-------------+-------------+
         |                           |
     readLock()                  writeLock()
   (shared lock)              (exclusive lock)
         |                           |
    reader-1                         |
    reader-2  } can run together     writer-1  alone
    reader-3                         |
```

### Timeline example

```text
  time -->

  reader-1:  [==== READ ====]
  reader-2:    [==== READ ====]     <-- OK, overlap with reader-1
  writer-1:                     [== WRITE ==]
  reader-3:                                    [==== READ ====]

  During WRITE, readers must wait.
```

### In code (`ReadWriteCounter`)

```java
ReadWriteLock rwLock = new ReentrantReadWriteLock();
Lock readLock  = rwLock.readLock();
Lock writeLock = rwLock.writeLock();

// read
readLock.lock();
try { /* read count */ }
finally { readLock.unlock(); }

// write
writeLock.lock();
try { /* change count */ }
finally { writeLock.unlock(); }
```

### When to use it

| Situation | Prefer |
|---|---|
| Lots of reads, rare updates (cache, config) | `ReadWriteLock` |
| Reads and writes mixed equally / simple code | `synchronized` or `ReentrantLock` |
| Need timeout / tryLock for one lock | `ReentrantLock` (like bank withdraw) |

### Run it

Open `BankingSystem/ReadWriteDemo.java` and run.
Look for several `READ start` lines close together, and no `READ` in the middle of a `WRITE`.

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
| `src/src/Synchronize/*` | Race condition + `synchronized` |
| `src/src/BankingSystem/Main.java` | `ReentrantLock` + `tryLock` |
| `src/src/BankingSystem/ReadWriteDemo.java` | `ReadWriteLock` (many readers / one writer) |

---

## How to run

**IntelliJ:** open the class → green play on `main`.  
Sync: `Synchronize/Test.java`. Bank: `BankingSystem/Main.java`. ReadWrite: `BankingSystem/ReadWriteDemo.java`.

**Command line** (from project root):

```bash
javac src/src/*.java src/src/Synchronize/*.java src/src/BankingSystem/*.java
java -cp src/src Main
java -cp src/src MyThread
java -cp src/src MyThreadClass
java -cp src/src Synchronize.Test
java -cp src/src BankingSystem.Main
java -cp src/src BankingSystem.ReadWriteDemo
```

---

## Quick tips

1. Compile with `.java`: `javac MyThreadClass.java`
2. Always `start()`, not `run()`, for a real thread
3. `join()` = wait until that thread **finishes**
4. `setPriority` / `setDaemon` → **before** `start()`
5. Priority does not guarantee print order
6. `interrupt()` asks a thread to stop waiting; handle `InterruptedException` in `run()`
7. Shared mutable data between threads → protect with `synchronized` (or other locks)
8. Re-run the unsafe demo a few times — wrong totals can vary
9. With `ReentrantLock` / `ReadWriteLock`, always `unlock()` in `finally`
10. Prefer checking shared data (like balance) **inside** the lock
11. ReadWriteLock: many readers OK together; writer needs the room alone

---

## Suggested next

1. `wait()` / `notify()` / `Condition`  
2. `volatile` and visibility  
3. `ExecutorService` (thread pools)
