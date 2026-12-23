# CricArena — DSA Implementation Guide

This guide explains the custom data structures that are used by actual CricArena operations. The PHP/MySQL database is the permanent store; the custom Java structures are used to demonstrate and process the operations in the running application.

## 1. Array — `TeamArray.java`

**Purpose:** Keep the currently loaded team records in a fixed-size custom array.

- `add(Team team)`: inserts a newly registered team after checking capacity and duplicate names. Called after the PHP API confirms registration.
- `load(Team team)`: loads an existing database record into the array at application refresh/startup. It does not create a user-operation log.
- `find(String name)`: internal lookup used by other operations.
- `search(String name)`: linear search called by the Teams screen's Search button. It logs the search result.
- `get(int index)`: accesses an item by index.
- `remove(String name)`: deletes a team and shifts the following array items one position left. Called after the server confirms deletion.

| Operation | Time complexity |
|---|---:|
| Access by index | O(1) |
| Linear search | O(n) |
| Insert at end (with duplicate check) | O(n) |
| Delete and shift | O(n) |

## 2. Singly Linked List — `MatchLinkedList.java`

**Purpose:** Store all match records as linked nodes.

- `add(Match match)`: traverses to the final node and inserts the new match at the tail. Called after successful match scheduling.
- `load(Match match)`: silently rebuilds the in-memory list from database records.
- `find(int id)`: searches a match by ID.
- `search(int id)`: logged search helper.
- `remove(int id)`: deletes the selected match node. Called after the PHP API confirms deletion.
- `getHead()`: returns the first node for traversal.

| Operation | Time complexity |
|---|---:|
| Insert at tail | O(n) |
| Search by ID | O(n) |
| Delete by ID | O(n) |
| Full traversal | O(n) |

## 3. Queue — `MatchQueue.java`

**Purpose:** Manage upcoming matches in First In, First Out (FIFO) order.

- `enqueue(Match match)`: adds a newly scheduled match at the rear.
- `dequeue()`: removes the next upcoming match from the front when its result is saved.
- `peek()`: reads the next match without removing it.
- `load(Match match)`: silently reconstructs the queue from scheduled matches in MySQL.

The Results screen offers the next match from the queue. This makes the FIFO order visible and prevents a later match from being completed before the earlier scheduled match.

| Operation | Time complexity |
|---|---:|
| Enqueue | O(1) |
| Dequeue | O(1) |
| Peek | O(1) |

## 4. Stack — `MatchStack.java`

**Purpose:** Keep the current session's result operations in Last In, First Out (LIFO) order for undo demonstration.

- `push(Match match)`: called after a result is successfully saved.
- `pop()`: called after the PHP API successfully undoes the latest result.
- `peek()`: reads the latest saved result.

The PHP database also stores undo snapshots in `result_undo`, so the Undo Last Result feature can still restore the latest result after restarting the application. On startup, the PHP API returns the persisted undo-history match IDs and the Java stack is rebuilt silently using `load()`. New result saves call `push()` and undo calls `pop()`, so the stack order is demonstrated even after restarting the application.

| Operation | Time complexity |
|---|---:|
| Push | O(1) |
| Pop | O(1) |
| Peek | O(1) |

## 5. Sorting — Selection Sort in `DashboardFrame.java`

**Purpose:** Sort the points table by total points (highest first), then wins as the tie-breaker.

The standings are calculated from completed matches. Selection sort repeatedly finds the best remaining team and swaps it into the next position. The activity monitor reports the sorting event when a result changes the standings or an undo changes them back.

- Time complexity: O(n²)
- Extra space: O(1) for the sorting swaps (the standings array itself uses O(n) space).

## 6. Live DSA Activity Monitor

`DsaActivityMonitor.java` prints actual DSA events to `System.out` (NetBeans Output) and notifies the dashboard listener. The event includes timestamp, concept, class, method, operation, details and success status.

The monitor is called from the DSA methods for array insert/delete/search, linked-list insert/delete/search, queue enqueue/dequeue and stack push/pop. Database hydration uses separate `load()` methods and is intentionally silent.

## 7. Important architecture note

Java Swing → `ApiClient.java` → PHP API (`php_api/api.php`) → MySQL.

The database is authoritative for permanent user and tournament data. The custom DSA structures in Java are used for the semester project's operations and live demonstration; they are not replaced by `ArrayList` or other built-in collection classes.
