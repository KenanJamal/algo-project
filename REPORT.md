# Algorithms 1 — Practical Assignment 1 (2026–2027)

Damascus University — Faculty of Informatics Engineering
Department of Information Systems & Software Engineering

**Group members:** _(4 names, same category)_

---

## How to run

```
run.bat           (demo: every part of the assignment on a sample map)
run.bat bench     (timing of every algorithm on growing inputs)
```

Or by hand:

```
javac --release 8 -d out src/*.java
java -cp out Main
java -cp out Main bench
```

## Files

| File | What it contains |
|---|---|
| `Area.java`, `Center.java`, `Request.java`, `Resource.java`, `Plan.java` | The data structures |
| `CenterPlacement.java` | Problem 1, Part 1: Brute Force and Divide & Conquer |
| `RoutePlanner.java` | Problem 1, Part 2: shortest tour (Brute Force and Dynamic Programming) |
| `ResourceAllocator.java` | Problem 1, Part 3: Brute Force, Greedy, Backtracking, Dynamic Programming |
| `CrossCenterHelp.java` | Problem 1, Part 4: borrowing from other centers (Greedy) |
| `Trie.java`, `TextCorrector.java` | Problem 2: text repair (Backtracking) |
| `SampleData.java` | The demo map, requests, stocks and dictionary |
| `Main.java` | Runs the demo |
| `Benchmark.java` | Measures running times |

---

# Problem 1 — Disaster relief

## Data structures

| Class | Fields | Why |
|---|---|---|
| `Area` | name, `x`, `y`, list of requests | The map is a plane, so a city or village is a point. An area with no requests is not affected. |
| `Request` | area, resource type, amount, priority (1–5), beneficiaries | Exactly what the assignment says a request contains. |
| `Center` | location (an area), `int[4] stock`, `int[4] remaining`, list of served areas | The array index is the resource type (`Resource.ordinal()`), so reading or updating stock is O(1). |
| `Plan` | list of chosen requests | The output of every distribution algorithm. |

**Assumptions:**

1. Distance is the straight-line (Euclidean) distance, since drones fly straight.
2. A request is either fully served or not served at all.
3. Each request asks for one resource type. An area that needs two types sends two requests.
4. The **value** of a request is `priority × beneficiaries`, so both importance and the number of people count.

---

## Part 1 — Placing the centers

**Goal:** choose `k` areas to host the centers so that service is fast for everyone. We judge a placement by its **worst** area:

> cost = the largest distance from any area to its nearest center

A smaller cost means even the farthest village gets help quickly. After placing the centers, every area is served by its **nearest** center.

### Technique 1: Brute Force

Try **every** group of `k` areas out of `n` and keep the group with the smallest cost.

```
bruteForce(areas, k):
    best = none
    for every group G of k areas:        // C(n,k) groups, built recursively
        if cost(G) < cost(best): best = G
    return best
```

Scoring one group costs `n·k` (each area checks each center).

- **Time function:** `T(n,k) = C(n,k) · n · k`
- **Worst case:** `k = n/2`, where `C(n, n/2) ≈ 2ⁿ/√n`, so `T(n) ≈ 2ⁿ · n^1.5`. This is **O(2ⁿ · n²)**, exponential.
- **Always optimal.**

### Technique 2: Divide & Conquer

- **Divide:** cut the map in two along its longer side (sort by `x` or by `y`, then cut). Half of the centers go to each half. If `k` is odd, the extra center goes to one half, and that half gets proportionally more areas.
- **Conquer:** when a piece needs only **one** center, pick the area of that piece whose farthest neighbor is as close as possible. That takes `m²` work for `m` areas.
- **Combine:** the answer is the list of all the pieces' centers.

```
divide(piece, k):
    if k == 1: return [best single center of piece]          // m²
    sort piece by x (or by y, whichever side is longer)      // m log m
    kL = k/2, kR = k - kL, cut = |piece| · kL / k
    return divide(left part, kL) + divide(right part, kR)
```

- **Time function:** `T(n,k) = 2·T(n/2, k/2) + n log n`, with `T(m,1) = m²`
- There are `log₂k` levels. Each level sorts `n` areas in total, costing `n log n`. At the bottom there are `k` pieces of size `n/k`, costing `k·(n/k)² = n²/k`.
- **Complexity:** **O(n log n · log k + n²/k)**. The worst case is `k = 1`, which gives O(n²). This is polynomial.
- **Not always optimal:** a cut can separate two nearby towns.

### Comparison

| | Brute Force | Divide & Conquer |
|---|---|---|
| Time function | `C(n,k)·n·k` | `2T(n/2,k/2) + n log n`, `T(m,1)=m²` |
| Worst-case complexity | O(2ⁿ · n²), exponential | O(n²), polynomial |
| Optimal? | Yes | No (approximate) |
| Usable for | small maps (tens of areas) | thousands of areas |

**Measured** (random maps, k = 3; time in ms; "worst km" = the cost):

| n | Brute Force | D&C | BF worst km | D&C worst km |
|---|---|---|---|---|
| 10 | 0.201 | 0.026 | 387.7 | 624.5 |
| 20 | 1.270 | 0.039 | 333.1 | 413.3 |
| 40 | 6.685 | 0.046 | 345.6 | 474.1 |
| 60 | 34.548 | 0.034 | 363.5 | 413.0 |
| 80 | 109.277 | 0.095 | 363.5 | 437.9 |
| 4000 | — | 13.987 | — | — |

Brute force grows like `n⁴` here, because `C(n,3)·n·3` is about `n⁴/2`. D&C stays near zero, but its answer is 10–60% worse. On the demo map Brute Force gives 12.81 km and D&C gives 15.23 km.

---

## Part 2 — Shortest tour from a center to all its affected areas

The drone leaves the center, visits every affected area **once**, and returns. This is the **Travelling Salesman Problem (TSP)**, which is NP-hard: no polynomial algorithm is known. We give two exact algorithms. (The center's own town is served on the spot, so it is not a stop.)

### Brute Force: try every order

```
for every permutation P of the m stops:      // m! permutations (generated by swapping)
    len = d(center,P1) + d(P1,P2) + ... + d(Pm,center)
    keep the shortest
```

- **Time function:** `T(m) = m! · m`, so the complexity is **O(m!·m)**.

### Dynamic Programming (Held–Karp)

**Key idea:** how to finish the tour depends only on **which** stops are already visited (not their order) and **where** we are now.

```
best[S][j] = shortest path that starts at the center, visits exactly the set S, and ends at j

best[{j}][j]      = d(center, j)
best[S ∪ {x}][x]  = min over j in S of  best[S][j] + d(j, x)
answer            = min over j of  best[all][j] + d(j, center)
```

The set `S` is stored as a bitmask: bit `j` is 1 if stop `j` is visited.

- There are `2^m · m` cells, and each tries `m` next stops.
- **Time function:** `T(m) = 2^m · m²`, so the complexity is **O(2^m · m²)**. Memory is O(2^m · m).

**Measured (ms):**

| m | 6 | 8 | 9 | 10 | 12 | 15 |
|---|---|---|---|---|---|---|
| Brute Force | 0.050 | 0.840 | 4.027 | 45.914 | — | — |
| DP | 0.048 | 0.263 | 0.498 | 0.544 | 1.847 | 17.373 |

Both always return the same length. Brute force becomes ×10 slower for each extra stop (that's `m!`), while DP only about doubles (that's `2^m`).

---

## Part 3 — Distributing a center's stock to its own areas

This is the **0/1 Knapsack** problem:
- each request is an item
- its `amount` is the weight
- `priority × beneficiaries` is the value
- the center's stock is the capacity

`m` = number of requests, `S` = stock size.

### 1. Brute Force: try every subset

Each request is in or out, which gives `2^m` plans. Plan number `mask` serves request `i` if bit `i` is 1. Each plan is checked against the stock and the best valid one is kept.

- `T(m) = 2^m · m`, so the complexity is **O(2^m · m)**. Optimal.

### 2. Greedy: most important first

Sort by priority (highest first), and break ties by beneficiaries (most first). Serve each request if it still fits. Never undo a choice.

- `T(m) = m log m + m`, so the complexity is **O(m log m)**.
- **Not always optimal.** Counter-example (also printed by the program): stock = 10 food.
  - Request A: 10 food, priority 5, 50 people
  - Requests B and C: 5 food each, priority 4, 100 people each
  - Greedy takes A and serves 50 people. The best plan is B + C, which serves 200 people.

### 3. Backtracking: search with pruning

Decide request by request: **take** it or **skip** it. This forms a binary tree, but we cut a branch when:

- **(a)** taking the request would exceed the stock (the constraint is violated), or
- **(b)** value so far + value of all remaining requests ≤ the best plan already found (this branch can't win).

Requests are sorted by value first, so a good plan is found early and rule (b) cuts more.

- **Worst case O(2^m)**, but in practice it is far smaller. On the demo it visited 17 of 127 nodes. Optimal.

### 4. Dynamic Programming: knapsack table

Every request uses **one** resource type, so food requests compete only for food, and so on. The problem therefore splits into **4 independent knapsacks**, one per type. For each one:

```
best[i][c] = max value using the first i requests with c units
best[i][c] = max( best[i-1][c],                          // skip request i
                  best[i-1][c - amount_i] + value_i )    // take it (if amount_i ≤ c)
```

Then walk back through the table: if `best[i][c] ≠ best[i-1][c]`, request `i` was taken.

- `T(m,S) = Σ (requests of a type × stock of that type) ≤ m · S`, so the complexity is **O(m · S)**. This is pseudo-polynomial. Optimal.

### Comparison

| Algorithm | Complexity | Optimal? |
|---|---|---|
| Brute Force | O(2^m · m) | Yes |
| Greedy | O(m log m) | No |
| Backtracking | O(2^m) worst, usually much less | Yes |
| Dynamic Programming | O(m · S) | Yes |

**Measured** (stock 25 per type; ms):

| m | Brute Force | Greedy | Backtracking | DP | greedy / best value |
|---|---|---|---|---|---|
| 8 | 0.158 | 0.003 | 0.004 | 0.015 | 3080 / 3080 |
| 16 | 5.388 | 0.003 | 0.006 | 0.006 | 5869 / 5869 |
| 20 | 56.741 | 0.002 | 0.002 | 0.006 | 6943 / 7138 |
| 22 | 249.791 | 0.001 | 0.004 | 0.002 | 8813 / 8832 |
| 5000 (stock 500) | — | 1.292 | — | 3.184 | 464450 / 754039 |

Brute force doubles with each extra request. Greedy is the fastest but can lose a lot: at m = 5000 it reached only 62% of the best value. **DP is optimal and still fast, so the program uses the DP plan.**

---

## Part 4 — Borrowing from far centers

After Part 3, some requests are unserved because the local center ran out. Other centers may have **spare** stock, since their own areas are already served.

**Greedy strategy:**
1. Handle the **most important** request first (largest `priority × people`).
2. For that request, take stock from the **nearest** center first, then the next nearest, and so on. A shorter flight means faster help.
3. Serve the request only if all centers together have enough for **all** of it.

```
sort unserved requests by value, descending                    // u log u
for each request r:
    if total spare of r.type < r.amount: mark unservable; continue
    sort centers by distance to r.area                          // k log k
    take from nearest centers until r.amount is covered
```

- `T(u,k) = u log u + u · k log k`, so the complexity is **O(u log u + u·k log k)**.
- On the demo, all 4 unserved requests were covered by combining stock from nearby centers.

---

# Problem 2 — Repairing damaged text

**Input:** a text with no spaces in which `?` stands for one unknown letter, for example `THE?ESEARCHER`.
**Output:** the text split into dictionary words, with each `?` filled in, for example `THE RESEARCHER`.

## Data structures

- **Text:** a `String`.
- **Dictionary: a Trie (prefix tree).** Each node has 26 children (A–Z) and an end-of-word flag.
  - To find **all** words that start at position `i`, we walk down a single path of the tree, collecting every end-of-word node we pass.
  - At a `?` we go down **all** children instead of one.
  - Inserting or looking up a word of length `L` costs O(L), regardless of dictionary size.

## Algorithm: Backtracking, longest word first

```
solve(i):
    if i == end of text: return true
    if deadEnd[i]: return false                       // already failed here before
    for each word w matching at i, LONGEST FIRST:     // longest = highest confidence
        add w to the answer
        if solve(i + |w|): return true
        remove w                                      // backtrack, try a shorter word
    deadEnd[i] = true
    return false
```

The assignment's example, as printed by the program:

```
[0] try "THERE"
  [5] try "SEARCH"
    [11] no dictionary word starts with "ER"
  [5] "SEARCH" leads nowhere -> backtrack
[0] "THERE" leads nowhere -> backtrack
[0] try "THE"
  [3] try "RESEARCHER"
Output: THE RESEARCHER
```

**Memoisation (`deadEnd`):** whether the rest of the text from position `i` can be split depends only on `i`, not on how we got there. So once position `i` fails, it will always fail, and we never retry it.

**Complexity** (`n` = text length, `L` = longest word):
- Without `deadEnd`: exponential, O(2ⁿ) in the worst case. For example, `AAAA…AB` with dictionary `{A, AA, AAA}` tries every split before failing.
- With `deadEnd`: each position is expanded at most once and tries at most `L` lengths. That is **O(n · L)** trie steps, times up to 26 branches at each `?`.

**Special cases handled:**
- `?` at the start or end of the text.
- One-letter words (A, I).
- A text that cannot be repaired: the program prints "no valid correction exists".

**Measured:** a 2,624-character text took 0.40 ms. The worst case `AAA…AB` took 1.3 ms at 2,001 characters, which is linear thanks to `deadEnd`.

---

# Use of AI

_(Required by the assignment's general notes. Fill this in honestly before submitting.)_
