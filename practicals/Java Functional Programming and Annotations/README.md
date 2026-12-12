# Java Functional Programming and Annotations (Java 8)

**Author:** sandeeprsuthar

45 Java programs, from basic to advanced, covering functional programming, lambda
expressions, default methods, Predicate, the Strategy pattern, Stream processing with the
Collection framework (List, Set, Map, intermediate and terminal operations, Collectors)
and Java annotations, plus 12 real-world problems that combine them.

## Important notes

- **Works on Java 8 and every newer version.** No Java 9+ features are used
  (`List.of`, `Map.of`, `takeWhile`, `Optional.isEmpty`, `Predicate.not`, `var` ...).
  Every file was compiled with `javac --release 8` to confirm this.
- **All programs are in this one folder.** The prefix of each file name tells you the topic:

  | Prefix | Topic |
  |---|---|
  | `F` | Functional programming concepts |
  | `L` | Lambda expressions |
  | `D` | Default and static methods in interfaces |
  | `P` | Predicate |
  | `ST` | Strategy pattern |
  | `S` | Stream processing |
  | `A` | Annotations |
  | `R` | Real-world problems |

- **No database or external jar is needed.** Every program runs on plain Java with built-in sample data.
- Each program is **self-contained**: one file, one `main` method.
- `S08` and `S10` print timings and `S10` uses parallel streams, so a few numbers change from run to run.
- Money, tax, tariff and share-price figures in the real-world programs are **made-up sample values** for practice.

## Programs

### 1. Functional programming
| Program | Topic | Level |
|---|---|---|
| `F01_ImperativeVsFunctional` | Imperative vs functional style, passing behaviour as data | Basic |
| `F02_FunctionalInterfaces` | `@FunctionalInterface`, Predicate, Function, Consumer, Supplier, operators, primitive variants | Basic |
| `F03_PureFunctionsAndHigherOrder` | Pure vs impure functions, immutability, higher-order functions, lazy `Supplier` | Intermediate |
| `F04_FunctionComposition` | `andThen`, `compose`, `identity`, pipelines, currying, memoisation | Advanced |
| `F05_OptionalDemo` | `Optional`: create, `orElse`, `map`, `flatMap`, safe chaining | Intermediate |

### 2. Lambda expressions
| Program | Topic | Level |
|---|---|---|
| `L01_LambdaSyntax` | Every form of lambda syntax | Basic |
| `L02_LambdaVsAnonymousClass` | Lambda vs anonymous class, meaning of `this` | Intermediate |
| `L03_MethodReferences` | Static, bound, unbound and constructor references | Intermediate |
| `L04_LambdaWithCollections` | `forEach`, `removeIf`, `replaceAll`, `sort`, `Map.merge` / `compute` | Intermediate |
| `L05_ClosuresAndScope` | Effectively final variables, closures, capturing state | Advanced |

### 3. Default methods
| Program | Topic | Level |
|---|---|---|
| `D01_DefaultMethods` | Default and static interface methods | Basic |
| `D02_DiamondProblem` | Conflicting defaults and `Interface.super.method()` | Intermediate |
| `D03_DefaultMethodsRealWorld` | Evolving a payment-gateway API without breaking old classes | Advanced |

### 4. Predicate
| Program | Topic | Level |
|---|---|---|
| `P01_PredicateBasics` | `test`, `and`, `or`, `negate`, `isEqual`, BiPredicate, IntPredicate | Basic |
| `P02_DynamicPredicateFilters` | Building shopping-site filters at run time | Advanced |

### 5. Strategy pattern
| Program | Topic | Level |
|---|---|---|
| `ST01_StrategyPattern` | Classic Strategy classes vs lambda strategies (shipping cost) | Intermediate |
| `ST02_StrategyWithFunctionalAPI` | Strategies in a `Map`: calculator, tax regimes, "Sort by", password rules | Advanced |

### 6. Stream processing
| Program | Topic | Level |
|---|---|---|
| `S01_StreamIntroduction` | What a stream is; every way to create one | Basic |
| `S02_IntermediateOperations` | `filter`, `map`, `flatMap`, `distinct`, `sorted`, `peek`, `limit`, `skip` | Basic |
| `S03_TerminalOperations` | `forEach`, `collect`, `reduce`, `count`, `min`/`max`, `anyMatch`, `findFirst` | Basic |
| `S04_StreamWithList` | Streams on a `List` of objects: sort, top-N, second highest, batches | Intermediate |
| `S05_StreamWithSet` | Streams with `Set`: duplicates, union, intersection, difference | Intermediate |
| `S06_StreamWithMap` | Streams with `Map`: filter, sort by value, `toMap`, invert, merge | Intermediate |
| `S07_Collectors` | `groupingBy`, `partitioningBy`, `mapping`, `summarizing`, `collectingAndThen` | Advanced |
| `S08_PrimitiveStreams` | `IntStream`, `LongStream`, statistics, number problems, boxing cost | Intermediate |
| `S09_FlatMapAndReduce` | Nested data (customers, orders, items) with `flatMap` and `reduce` | Advanced |
| `S10_LazyEvaluationAndParallel` | Laziness, short-circuiting, parallel streams, pitfalls | Advanced |

### 7. Annotations
| Program | Topic | Level |
|---|---|---|
| `A01_BuiltInAnnotations` | `@Override`, `@Deprecated`, `@SuppressWarnings`, `@FunctionalInterface`, `@SafeVarargs` | Basic |
| `A02_CustomAnnotations` | Creating annotations; generating SQL from them with reflection | Intermediate |
| `A03_MetaAnnotations` | `@Retention`, `@Target`, `@Inherited`, `@Documented`, `@Repeatable` | Intermediate |
| `A04_ValidationFramework` | Mini Bean Validation: `@NotBlank`, `@Size`, `@Range`, `@Email` | Advanced |
| `A05_MiniTestFramework` | Mini JUnit: `@Test`, `@BeforeEach`, `@Disabled`, `@DisplayName` | Advanced |
| `A06_RequestMappingRouter` | Mini Spring MVC: `@Controller`, `@GetMapping`, `@Secured` | Advanced |

### 8. Real-world problems
| Program | Problem | Concepts used |
|---|---|---|
| `R01_ECommerceOrderAnalytics` | Revenue per month, best sellers, cancel rate, repeat customers | `groupingBy`, `LocalDate`, Predicate |
| `R02_BankFraudDetection` | Rule engine that flags suspicious transactions | Map of Predicates, `reduce(Predicate::or)` |
| `R03_PlacementPortal` | Company eligibility, shortlists, best offer per student | Composed Predicates, `noneMatch` |
| `R04_MovieRecommendation` | Personal recommendations, trending, top per genre | Function as scoring strategy, Optional |
| `R05_FoodDeliveryApp` | Filters, "Sort by", delivery fee, bill | Predicate, Comparator strategies, BiFunction |
| `R06_CricketStatistics` | Batting table, averages, strike rate, centuries | `groupingBy`, `collectingAndThen` |
| `R07_DiscountEngine` | Find and apply the best coupon automatically | Strategy + Predicate |
| `R08_DataCleaningPipeline` | Clean messy CSV rows, validate, remove duplicates | UnaryOperator chain, Optional, `partitioningBy` |
| `R09_StockMarketAnalysis` | Daily change, moving average, best trade, portfolio | `IntStream`, `Arrays.stream` ranges |
| `R10_EventNotificationSystem` | Publish/subscribe notifications with an audit log | `Consumer.andThen`, Observer pattern |
| `R11_TextAnalyzer` | Keywords, histogram, reading time, text similarity | `flatMap`, `groupingBy`, set operations |
| `R12_ElectricityBillGenerator` | Slab-based bills, subsidy, area-wise report | Function per tariff, `andThen`, Predicate |

## Compile and run

Open a terminal in this folder and compile everything at once:

```
javac *.java
```

Then run any program by its class name:

```
java F01_ImperativeVsFunctional
java R01_ECommerceOrderAnalytics
```

To compile and run a single program:

```
javac S01_StreamIntroduction.java
java S01_StreamIntroduction
```

**Eclipse / IntelliJ:** create a Java project with JDK 8 (or newer), copy the files into `src`,
and run any file with a `main` method.
