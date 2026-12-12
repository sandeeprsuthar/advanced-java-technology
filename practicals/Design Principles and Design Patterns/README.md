# Design Principles and Design Patterns (Java 8)

**Author:** sandeeprsuthar

34 Java programs, from basic to advanced, covering design principles (SOLID and more),
interfaces, abstract classes, inheritance, polymorphism, object composition, an overview
of the GoF design patterns, and practicals for Factory, Abstract Factory, Prototype,
Singleton, Builder, Adapter, Decorator, Facade and Iterator. Every pattern comes with
real-world use cases, and five complete systems show several patterns working together.

## Important notes

- **Works on Java 8 and every newer version.** Every file was compiled with `javac --release 8`.
- **All programs are in this one folder.** The prefix of each file name tells you the topic:

  | Prefix | Topic |
  |---|---|
  | `DP` | Design principles (SOLID and others) |
  | `O` | Object-oriented building blocks |
  | `OV` | Overview of design patterns |
  | `C` | Creational patterns |
  | `SR` | Structural patterns |
  | `B` | Behavioral patterns |
  | `RW` | Real-world systems combining several patterns |

- **No database or external jar is needed.** Every program runs on plain Java with built-in sample data.
- Most programs show a **BAD** design first and then the **GOOD** design, so the benefit is visible.
- Vendor SDKs (Razorpay, Paytm, Stripe, Twilio, SendGrid and others) are **simplified imitations** for practice, not their real APIs.
- `C05_Singleton` starts 50 threads at once, so the count for the unsafe version can vary between runs.

## Programs

### 1. Design principles
| Program | Principle | Real-world example |
|---|---|---|
| `DP01_SingleResponsibility` | S - Single Responsibility | Invoice: tax, printing, database and email split apart |
| `DP02_OpenClosed` | O - Open/Closed | Customer discounts: add Platinum without editing old code |
| `DP03_LiskovSubstitution` | L - Liskov Substitution | Square/Rectangle and Penguin/Bird violations, and the fix |
| `DP04_InterfaceSegregation` | I - Interface Segregation | Printer, scanner and fax machines |
| `DP05_DependencyInversion` | D - Dependency Inversion | Order service with pluggable database and notifier, unit test with fakes |
| `DP06_GeneralDesignPrinciples` | Encapsulation, DRY, KISS, program to an interface, Law of Demeter, YAGNI | Bank account, pricing, wallet |

### 2. Object-oriented building blocks
| Program | Topic | Real-world example |
|---|---|---|
| `O01_Interface` | Interfaces, multiple interfaces, constants | UPI, card and cash-on-delivery payments |
| `O02_AbstractClass` | Abstract classes, constructors, template method | Payroll for permanent, contract, intern and sales staff |
| `O03_Inheritance` | Single, multilevel and hierarchical inheritance; `super`; `final` | Toll plaza for cars, EVs, bikes and trucks |
| `O04_Polymorphism` | Overloading, overriding, dynamic dispatch, up/downcasting | Bill calculator, SMS/email/push notifications |
| `O05_AbstractClassVsInterface` | When to use which | Smart-home devices and their abilities |
| `O06_ObjectComposition` | Composition, aggregation, favour composition over inheritance | Stack problem, cars with swappable engines, departments |

### 3. Overview
| Program | Topic |
|---|---|
| `OV01_DesignPatternsOverview` | All 23 GoF patterns by type (creational, structural, behavioral), with intent, everyday analogy and where Java uses each |

### 4. Creational patterns
| Program | Pattern | Real-world example |
|---|---|---|
| `C01_SimpleFactory` | Simple Factory (switch and registry versions) | Notification channel from user preferences |
| `C02_FactoryMethod` | Factory Method | Courier company: truck, ship, plane or drone |
| `C03_AbstractFactory` | Abstract Factory | App themes (light, dark, high-contrast); MySQL vs Oracle tool families |
| `C04_Prototype` | Prototype, shallow vs deep copy, prototype registry | Exam paper templates |
| `C05_Singleton` | Six singleton versions with a 50-thread safety test | App configuration |
| `C06_SingletonRealWorld` | Singleton in practice | Logger, database connection pool, LRU cache |
| `C07_Builder` | Builder with validation and immutable result | Pizza order, HTTP request, SQL query builder |

### 5. Structural patterns
| Program | Pattern | Real-world example |
|---|---|---|
| `SR01_Adapter` | Object and class adapters, adapters inside the JDK | Media player for MP3, MP4 and VLC libraries |
| `SR02_AdapterRealWorld` | Adapter | One interface for Razorpay, Paytm and Stripe; legacy XML to rows |
| `SR03_Decorator` | Decorator | Cafe drinks with add-ons |
| `SR04_DecoratorRealWorld` | Decorator | Compressed + encrypted storage; logging, caching and retry around a service; Java I/O |
| `SR05_Facade` | Facade | Home theatre: one call instead of thirty |
| `SR06_FacadeRealWorld` | Facade with rollback | Online order: inventory, pricing, payment, shipping, notifications |

### 6. Behavioral patterns
| Program | Pattern | Real-world example |
|---|---|---|
| `B01_Iterator` | Iterator, several iterators over one collection | TV channels: all, favourites, by language, reverse |
| `B02_IteratorRealWorld` | Iterator | Lazy paginated API, nested restaurant menu, merged timelines |
| `B03_OtherBehavioralPatterns` | Strategy, Observer, Template Method, Command, Chain of Responsibility | Ride fares, stock alerts, report export, undo, leave approval |

### 7. Real-world systems (several patterns together)
| Program | System | Patterns and principles used |
|---|---|---|
| `RW01_ParkingLotSystem` | Multi-floor parking with tickets and fees | Abstract class, polymorphism, Singleton, Factory, Strategy, composition |
| `RW02_FoodOrderingSystem` | Swiggy/Zomato-style ordering | Factory, Decorator, Builder, Singleton, Facade, Strategy |
| `RW03_DocumentEditor` | Resume editor with export | Prototype, Iterator, Decorator, Adapter, polymorphism |
| `RW04_BankingSystem` | Savings, current and FD accounts | Abstract class, interfaces, Factory, Singleton, Facade, Observer |
| `RW05_NotificationPlatform` | Multi-vendor SMS and email platform | Builder, Abstract Factory, Adapter, Decorator, Singleton, Facade, DIP |

## Compile and run

Open a terminal in this folder and compile everything at once:

```
javac *.java
```

Then run any program by its class name:

```
java DP01_SingleResponsibility
java RW01_ParkingLotSystem
```

**Eclipse / IntelliJ:** create a Java project with JDK 8 (or newer), copy the files into `src`,
and run any file with a `main` method.
