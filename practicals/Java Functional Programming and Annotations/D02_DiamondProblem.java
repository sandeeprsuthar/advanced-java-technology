/**
 * D02 - Intermediate: Multiple inheritance of default methods (diamond problem).
 *
 * If a class implements two interfaces that both have the same default
 * method, Java forces the class to override it. Inside the override it can
 * call either version with  InterfaceName.super.method().
 *
 * Resolution rules, in order:
 *   1. A method in the class (or a superclass) always wins over a default.
 *   2. The more specific interface wins (a sub-interface beats its parent).
 *   3. Otherwise the class MUST override and choose.
 *
 * @author sandeeprsuthar
 */
public class D02_DiamondProblem {

    interface Camera {
        default String capture() { return "Photo from Camera"; }
    }

    interface Phone {
        default String capture() { return "Screenshot from Phone"; }
    }

    // Rule 3: conflict -> must override
    static class SmartPhone implements Camera, Phone {
        @Override
        public String capture() {
            return Camera.super.capture() + " + " + Phone.super.capture();
        }
    }

    // Rule 2: the more specific interface wins
    interface Animal          { default String sound() { return "Some sound"; } }
    interface Dog extends Animal { default String sound() { return "Woof"; } }
    static class Puppy implements Animal, Dog { }     // no override needed: Dog is more specific

    // Rule 1: the class wins
    static class Base       { public String sound() { return "Sound from the class"; } }
    static class Labrador extends Base implements Dog { }

    public static void main(String[] args) {
        System.out.println("Rule 3 (must override)     : " + new SmartPhone().capture());
        System.out.println("Rule 2 (specific interface): " + new Puppy().sound());
        System.out.println("Rule 1 (class wins)        : " + new Labrador().sound());
    }
}
