# Unit 1: Generics and Collections API (Java 8)

**Author:** sandeeprsuthar

43 Java programs, all in this one folder and all compatible with **Java 8**, from basic to advanced, covering Generics, the Collection and
Collections API, List, Set, Queue, Map, Iterator and Enumeration, and the
Iterator design pattern, plus 12 real-world applications that combine them.

## Important notes

- **Works on Java 8 and every newer version.** No Java 9+ features are used
  (`List.of`, `Map.of`, `Set.of`, `String.repeat`, `Enumeration.asIterator`, `var`).
  Every file was compiled with `javac --release 8` to confirm this.
- **All programs are in one folder.** The first letter of each file name tells you the topic:

  | Prefix | Topic |
  |---|---|
  | `G` | Generics |
  | `C` | Collection interface and Collections class |
  | `L` | List |
  | `S` | Set |
  | `Q` | Queue |
  | `M` | Map |
  | `I` | Iterator and Enumeration |
  | `D` | Iterator design pattern |
  | `R` | Real-world scenarios |

- **No database or external jar is needed.** Every program runs on plain Java.
- Each program is **self-contained**: one file, one `main` method.
- `L04` (timings), `M04` and `Q04` (threads) can show slightly different output on each run.
- The real-world programs (`R01` to `R12`) use built-in sample data, so they run without any input.

## Programs

### 1. Generics
| Program | Topic | Level |
|---|---|---|
| `G01_WithoutGenerics` | Why generics: raw types and `ClassCastException` | Basic |
| `G02_GenericClass` | Generic classes `Box<T>` and `Pair<K, V>` | Basic |
| `G03_GenericMethod` | Generic methods `<T> void printArray(T[])`, swap, count | Basic |
| `G04_BoundedTypes` | `<T extends Number>`, `<T extends Comparable<T>>`, multiple bounds | Intermediate |
| `G05_Wildcards` | `?`, `? extends`, `? super`, the PECS rule | Advanced |
| `G06_GenericInterface` | Generic interface `Repository<T, ID>`, generic lambdas | Intermediate |
| `G07_TypeErasure` | Type erasure and the restrictions of generics | Advanced |

### 2. Collection and Collections
| Program | Topic | Level |
|---|---|---|
| `C01_CollectionInterface` | Collection hierarchy and common methods | Basic |
| `C02_CollectionsUtility` | `Collections` class: sort, search, shuffle, wrappers | Intermediate |
| `C03_ComparableComparator` | `Comparable` vs `Comparator`, chained sorting | Advanced |

### 3. List
| Program | Topic | Level |
|---|---|---|
| `L01_ArrayListDemo` | ArrayList operations and four ways to loop | Basic |
| `L02_LinkedListDemo` | LinkedList as a list, stack and queue | Basic |
| `L03_VectorAndStack` | Vector, Stack, balanced-bracket checker | Intermediate |
| `L04_ArrayListVsLinkedList` | Performance comparison, fixed-size and immutable lists | Advanced |

### 4. Set
| Program | Topic | Level |
|---|---|---|
| `S01_HashSetDemo` | HashSet, removing duplicates, `equals()` and `hashCode()` | Basic |
| `S02_LinkedHashSetTreeSet` | Ordering compared, NavigableSet methods, custom comparators | Intermediate |
| `S03_SetOperations` | Union, intersection, difference, subset, EnumSet | Advanced |

### 5. Queue
| Program | Topic | Level |
|---|---|---|
| `Q01_QueueDemo` | FIFO, `offer/poll/peek` vs `add/remove/element`, round-robin scheduling | Basic |
| `Q02_PriorityQueueDemo` | Min-heap, max-heap, custom priority, top-k | Intermediate |
| `Q03_ArrayDequeDemo` | Deque as stack and queue, browser history, palindrome | Intermediate |
| `Q04_BlockingQueueProducerConsumer` | Producer-consumer with `BlockingQueue` | Advanced |

### 6. Map
| Program | Topic | Level |
|---|---|---|
| `M01_HashMapDemo` | HashMap operations, iteration, Java 8 `merge` and `compute` | Basic |
| `M02_LinkedHashMapTreeMap` | Ordering compared, NavigableMap, grade lookup | Intermediate |
| `M03_MapApplications` | Word frequency, grouping, LRU cache | Advanced |
| `M04_HashtableAndConcurrentMap` | HashMap vs Hashtable vs ConcurrentHashMap | Advanced |

### 7. Iterator and Enumeration
| Program | Topic | Level |
|---|---|---|
| `I01_IteratorDemo` | Iterator, safe removal, fail-fast vs fail-safe | Basic |
| `I02_ListIteratorDemo` | ListIterator: both directions, `set()`, `add()` | Intermediate |
| `I03_EnumerationDemo` | Enumeration vs Iterator, converting between them | Intermediate |

### 8. Iterator Design Pattern
| Program | Topic | Level |
|---|---|---|
| `D01_IteratorPattern` | GoF Iterator pattern built from scratch | Intermediate |
| `D02_CustomIterable` | `Iterable` for for-each: Range and a generic linked list | Advanced |
| `D03_TreeIterator` | Several iterators over a generic binary search tree | Advanced |

### 9. Real-world scenarios
| Program | Scenario | Collections used |
|---|---|---|
| `R01_LibraryManagement` | Issue and return books, borrowing limit, waiting list | `LinkedHashMap`, `Map<String, List<Book>>`, `Queue`, `TreeMap` |
| `R02_ShoppingCart` | Cart with quantities, stock check, coupons, GST bill | `LinkedHashMap<Product, Integer>`, `equals`/`hashCode`, `Comparator` |
| `R03_StudentResultSystem` | Merit list, grades, branch toppers, subject analysis | `List`, `TreeMap<String, List<Student>>`, chained `Comparator` |
| `R04_BankTransactions` | Deposits, withdrawals, transfers, undo, statement | `Deque` as an undo stack, `EnumMap`, `HashMap` |
| `R05_TaskScheduler` | To-do list ordered by priority and due date | `PriorityQueue`, `EnumMap`, `LocalDate` |
| `R06_PhoneDirectory` | Contacts, search as you type, caller ID, recent calls | `TreeMap.subMap` (prefix search), `LinkedHashSet` |
| `R07_EmployeeManagement` | HR reports: by department, salary stats, increments | `groupingBy`, a generic `filter<T>(Predicate)` |
| `R08_InventoryManagement` | Sales, reorder alerts, stock value, expiry | `HashMap`, `PriorityQueue`, `EnumMap`, `TreeSet` |
| `R09_SeatBooking` | IRCTC-style booking, cancellation, waiting list | `TreeSet` (lowest free seat), `Queue` |
| `R10_ElectionVoting` | Vote counting, double-vote check, booth-wise results | `HashSet`, nested `Map<String, Map<String, Integer>>` |
| `R11_SocialNetwork` | Mutual friends, friend suggestions, degrees of connection | `Map<String, Set<String>>` graph, BFS with a `Queue` |
| `R12_LogAnalyzer` | Server log report: levels, top IPs, slow URLs, alerts | `EnumMap`, `TreeMap`, generic `topK` with a `PriorityQueue` |

## Compile and run

Open a terminal in this folder and compile everything at once:

```
javac *.java
```

Then run any program by its class name:

```
java G01_WithoutGenerics
java R01_LibraryManagement
```

To compile and run a single program:

```
javac G01_WithoutGenerics.java
java G01_WithoutGenerics
```

**Eclipse / IntelliJ:** create a Java project with JDK 8 (or newer), copy the files into `src`,
and run any file with a `main` method.
