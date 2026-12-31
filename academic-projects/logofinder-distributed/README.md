# LogoFinder — Distributed Image Matching

**Final project · Programação Concorrente e Distribuída (PCD) 2019/2020**
**BSc in Computer Software Engineering · ISCTE — University Institute of Lisbon**

Solo project · Final grade: top mark

---

## About

**LogoFinder** is a distributed client–server–worker application written in Java that searches for a small image (a "logo") inside larger images. A pool of workers processes search tasks concurrently, with two matching modes:

- **Simple match** — direct pixel-by-pixel comparison.
- **Rotation match** — the subimage is rotated through multiple angles and each variant is matched against the larger image.

The project was built to demonstrate concurrent and distributed systems concepts: multi-threaded socket servers, typed worker pools, custom thread-safe queues, barriers, timeouts and object serialization over TCP.

> **Note — code preserved as submitted in 2020.** This repository holds the Eclipse workspace as originally delivered for evaluation, with no refactoring or modernization. Java 8, Eclipse project files, Swing GUI.

---

## Architecture

```
            ┌─────────────┐
            │   Client    │  (Swing GUI)
            │ (ClientGUI) │  submits bigger images + subimage
            └──────┬──────┘
                   │  TCP socket + ObjectInputStream/OutputStream
                   ▼
            ┌─────────────┐
            │   Server    │  routes tasks, manages connections,
            │  (threaded) │  tracks clients/workers, dispatches
            │             │  results back
            └──────┬──────┘
                   │  TCP socket per worker
                   ▼
            ┌─────────────┐
            │   Workers   │  typed pool (simple | rotation)
            │ (Runnable)  │  take tasks from BlockingQueue,
            │             │  run FindImage, return SearchResult
            └─────────────┘
```

Four Eclipse modules:

| Module | Role |
|---|---|
| `client78641` | Swing GUI, image selection, result rendering |
| `server78641` | Multi-threaded server, client & worker handlers, task dispatch |
| `worker78641` | Worker process, pulls tasks by search type, runs match algorithm |
| `resources78641` | Shared classes: `BlockingQueue`, `Barrier`, `Task`, `Message`, `Timer`, `FindImage`, `ImageConversion` |

The workers and the server communicate over TCP sockets, with messages passed as serialized Java objects (`ObjectOutputStream` / `ObjectInputStream`).

---

## Concurrency primitives implemented from scratch

### `BlockingQueue<T>` (typed take)

A monitor-based queue that blocks `take(searchType)` until a task of the requested type becomes available. Uses `synchronized` + `wait()` / `notifyAll()`, so workers of one type don't drain tasks meant for another type.

### `Barrier`

Custom synchronization barrier used to coordinate worker start / task delimitation across threads.

### Thread-per-connection on the server

`ClientHandler` and `WorkerHandler` run as separate threads, allowing the server to accept many simultaneous clients and workers.

### Timeouts

`Timer` enforces a time budget per task (`UNTIL_TIME_OUT = 1500 ms`) so a worker that cannot complete a task in time is skipped and the task re-dispatched.

---

## Image matching

`FindImage.searchMatchPoints(...)`:

1. Converts both the subimage and the larger image from `byte[]` to `BufferedImage`.
2. If the search type is `"rotation"`, generates rotated variants of the subimage via `AffineTransform`.
3. Scans the larger image pixel by pixel; on a first-pixel match, verifies the last-pixel match, then performs a detailed in-region check.
4. Returns one or more lists of matching `Point`s.

---

## Running the project (reference only)

- Open the four projects in Eclipse (Java 8).
- Start `Server` first.
- Start one or more `Worker` processes (per search type).
- Start `Client` and submit images through the GUI.

No build script is provided — this is the Eclipse workspace as submitted.

---

## Author

**Elsa Teixeira** — ISCTE, LEI
Project number: 78641

LinkedIn: [linkedin.com/in/elsateixeira](https://linkedin.com/in/elsateixeira)
GitHub: [github.com/ElsaPT](https://github.com/ElsaPT)
